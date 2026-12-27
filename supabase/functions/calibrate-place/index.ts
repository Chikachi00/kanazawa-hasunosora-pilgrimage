import "jsr:@supabase/functions-js/edge-runtime.d.ts";
import { createClient } from "jsr:@supabase/supabase-js@2";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};

const DAY_PATTERNS: Array<{ code: string; regex: RegExp }> = [
  { code: "Mon", regex: /^(月曜日|Monday)/i },
  { code: "Tue", regex: /^(火曜日|Tuesday)/i },
  { code: "Wed", regex: /^(水曜日|Wednesday)/i },
  { code: "Thu", regex: /^(木曜日|Thursday)/i },
  { code: "Fri", regex: /^(金曜日|Friday)/i },
  { code: "Sat", regex: /^(土曜日|Saturday)/i },
  { code: "Sun", regex: /^(日曜日|Sunday)/i },
];

function parsePlace(place: any) {
  const weekdayDesc: string[] | undefined = place?.regularOpeningHours?.weekdayDescriptions;
  const closedDays: string[] = [];
  let hours = "";

  if (Array.isArray(weekdayDesc) && weekdayDesc.length > 0) {
    for (const line of weekdayDesc) {
      const trimmed = String(line || "").trim();
      const val = trimmed.replace(/^[^:：]+[:：]\s*/, "");
      if (/定休日|休業|Closed/i.test(val)) {
        const matched = DAY_PATTERNS.find((d) => d.regex.test(trimmed));
        if (matched) closedDays.push(matched.code);
      } else if (!hours && val) {
        hours = val;
      }
    }
    if (!hours) {
      hours = String(weekdayDesc[0] || "").replace(/^[^:：]+[:：]\s*/, "");
    }
  }

  return {
    lat: Number(place.location.latitude),
    lng: Number(place.location.longitude),
    displayName: place.displayName?.text || "",
    formattedAddress: place.formattedAddress || "",
    hours,
    closedDays,
  };
}

Deno.serve(async (req: Request) => {
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  try {
    const authHeader = req.headers.get("Authorization") || "";
    const supabaseUrl = Deno.env.get("SUPABASE_URL")!;
    const supabaseAnonKey = Deno.env.get("SUPABASE_ANON_KEY")!;

    const sb = createClient(supabaseUrl, supabaseAnonKey, {
      global: { headers: { Authorization: authHeader } },
    });

    const { data: userData, error: userErr } = await sb.auth.getUser();
    if (userErr || !userData?.user?.email) {
      return new Response(JSON.stringify({ error: "未登录或登录态已过期" }), {
        status: 401,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    const { data: adminRow } = await sb
      .from("app_admins")
      .select("role")
      .ilike("email", userData.user.email)
      .maybeSingle();

    if (!adminRow) {
      return new Response(JSON.stringify({ error: "仅开发者或协作者可使用 Google API 校准" }), {
        status: 403,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    const body = await req.json().catch(() => ({}));
    const query = typeof body.query === "string" ? body.query.trim() : "";
    const regionHint = typeof body.regionHint === "string" ? body.regionHint.trim() : "金沢";
    const maxResults = Math.max(1, Math.min(5, Number(body.maxResults) || 5));
    const apiKey =
      Deno.env.get("GOOGLE_PLACES_API_KEY") ||
      (typeof body.apiKey === "string" ? body.apiKey.trim() : "");

    if (!query) {
      return new Response(JSON.stringify({ error: "请提供需要校准的地点名称" }), {
        status: 400,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    if (!apiKey) {
      return new Response(JSON.stringify({ error: "服务端尚未配置 GOOGLE_PLACES_API_KEY" }), {
        status: 500,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    const textQuery =
      regionHint && !query.includes(regionHint) && !query.includes("金沢") && !query.includes("金泽")
        ? `${query} ${regionHint}`
        : query;

    const gRes = await fetch("https://places.googleapis.com/v1/places:searchText", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "X-Goog-Api-Key": apiKey,
        "X-Goog-FieldMask":
          "places.displayName,places.location,places.formattedAddress,places.regularOpeningHours",
      },
      body: JSON.stringify({
        textQuery,
        languageCode: "ja",
        maxResultCount: maxResults,
      }),
    });

    if (!gRes.ok) {
      const errText = await gRes.text();
      return new Response(
        JSON.stringify({ error: `Google Places API (${gRes.status}): ${errText.slice(0, 160)}` }),
        {
          status: 502,
          headers: { ...corsHeaders, "Content-Type": "application/json" },
        }
      );
    }

    const gData = await gRes.json();
    const rawPlaces: any[] = Array.isArray(gData?.places) ? gData.places : [];
    const candidates = rawPlaces
      .filter((p) => p?.location && Number.isFinite(Number(p.location.latitude)))
      .map(parsePlace);

    if (candidates.length === 0) {
      return new Response(
        JSON.stringify({ error: "未在 Google 地图找到匹配地点，请补充更完整的日语名称" }),
        {
          status: 404,
          headers: { ...corsHeaders, "Content-Type": "application/json" },
        }
      );
    }

    const top = candidates[0];
    return new Response(
      JSON.stringify({
        ...top,
        candidates,
      }),
      {
        status: 200,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      }
    );
  } catch (err) {
    return new Response(
      JSON.stringify({ error: err instanceof Error ? err.message : "校准服务异常" }),
      {
        status: 500,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      }
    );
  }
});
