package com.chikachi.hasunosora.pilgrimage.util

import com.chikachi.hasunosora.pilgrimage.model.RegionConfig
import com.chikachi.hasunosora.pilgrimage.model.Spot
import java.text.Normalizer
import kotlin.math.roundToInt

object SpotSearchMatcher {

    private val kanjiFoldMap: Map<Char, String> = mapOf(
        '沢' to "泽", '澤' to "泽",
        '駅' to "站", '驛' to "站",
        '園' to "园", '館' to "馆", '場' to "场", '橋' to "桥",
        '東' to "东", '廣' to "广", '広' to "广", '縣' to "县", '県' to "县",
        '櫻' to "樱", '桜' to "樱", '濱' to "滨", '浜' to "滨",
        '島' to "岛", '嶋' to "岛", '鳥' to "鸟", '烏' to "乌",
        '學' to "学", '藝' to "艺", '芸' to "艺", '術' to "术",
        '圖' to "图", '図' to "图", '書' to "书", '樂' to "乐", '楽' to "乐",
        '國' to "国", '會' to "会", '鐵' to "铁", '鉄' to "铁",
        '線' to "线", '車' to "车", '門' to "门", '間' to "间", '開' to "开",
        '關' to "关", '関' to "关", '區' to "区", '邊' to "边", '辺' to "边",
        '萬' to "万", '與' to "与", '為' to "为", '實' to "实", '実' to "实",
        '寫' to "写", '絵' to "绘", '繪' to "绘", '畫' to "画", '聲' to "声",
        '優' to "优", '連' to "连", '聯' to "联", '動' to "动", '記' to "记", '錄' to "录", '録' to "录",
        '準' to "准", '備' to "备", '蓮' to "莲", '華' to "华", '葉' to "叶",
        '龍' to "龙", '竜' to "龙", '寶' to "宝", '壽' to "寿", '湯' to "汤",
        '溫' to "温", '黒' to "黑", '來' to "来", '號' to "号", '點' to "点",
        '臺' to "台", '灣' to "湾", '樓' to "楼", '層' to "层",
        '買' to "买", '賣' to "卖", '売' to "卖", '飯' to "饭", '麵' to "面", '麺' to "面",
        '蔵' to "藏",
        // Full dataset Shinjitai & Traditional coverage:
        '幹' to "干", '焼' to "烧", '燒' to "烧", '歴' to "历", '歷' to "历",
        '産' to "产", '產' to "产", '鮮' to "鲜", '観' to "观", '觀' to "观",
        '賀' to "贺", '長' to "长", '鶴' to "鹤", '軫' to "轸", '籠' to "笼",
        '見' to "见", '噴' to "喷", '紺' to "绀", '賓' to "宾",
        '伝' to "传", '傳' to "传", '統' to "统", '業' to "业",
        '庁' to "厅", '廳' to "厅", '舗' to "铺", '鋪' to "铺", '竪' to "竖", '豎' to "竖",
        '繍' to "绣", '繡' to "绣", '納' to "纳", '緑' to "绿", '綠' to "绿",
        '陸' to "陆", '風' to "风", '遊' to "游", '計' to "计",
        '鶏' to "鸡", '雞' to "鸡", '懐' to "怀", '懷' to "怀", '験' to "验", '驗' to "验",
        '魚' to "鱼", '陽' to "阳", '薬' to "药", '藥' to "药", '簡' to "简",
        '醤' to "酱", '醬' to "酱", '護' to "护", '灘' to "滩", '徳' to "德",
        '飴' to "饴", '細' to "细", '戸' to "户", '戶' to "户", '両' to "两", '兩' to "两",
        '錦' to "锦", '糸' to "丝", '絲' to "丝", '綴' to "缀", '労' to "劳", '勞' to "劳",
        '種' to "种", '総' to "总", '總' to "总", '張' to "张", '際' to "际",
        '電' to "电", '愛' to "爱", '劇' to "剧", '覧' to "览", '覽' to "览",
        '體' to "体", '舊' to "旧", '處' to "处", '処' to "处", '條' to "条",
        '岡' to "冈", '擊' to "击", '撃' to "击", '廚' to "厨", '參' to "参", '員' to "员",
        '團' to "团", '団' to "团", '圓' to "圆", '円' to "圆", '聖' to "圣", '壺' to "壶",
        '頭' to "头", '娛' to "娱", '娯' to "娱", '寧' to "宁", '對' to "对", '対' to "对",
        '庫' to "库", '戲' to "戏", '戯' to "戏", '機' to "机", '槍' to "枪", '檔' to "档",
        '橫' to "横", '畢' to "毕", '淺' to "浅", '濃' to "浓", '澀' to "涩", '渋' to "涩",
        '燈' to "灯", '環' to "环", '碼' to "码", '禪' to "禅", '競' to "竞", '籤' to "签",
        '紀' to "纪", '綜' to "综", '營' to "营", '営' to "营", '議' to "议", '貼' to "贴",
        '輪' to "轮", '運' to "运", '郵' to "邮", '釣' to "钓", '頂' to "顶", '飾' to "饰",
        '餅' to "饼", '馬' to "马", '鯛' to "鲷", '後' to "后", '別' to "别", '製' to "制",
        '奧' to "奥", '舎' to "舍", '歩' to "步", '湊' to "凑",
        'ヶ' to "", 'ケ' to "", 'ノ' to "", 'の' to "", '之' to ""
    )

    private val landmarkAliases: List<Pair<String, String>> = listOf(
        "金泽" to "kanazawa かなざわ",
        "鼓门" to "tsuzumimon つづみもん 金泽站 かなざわえき",
        "兼六园" to "kenrokuen けんろくえん",
        "近江町" to "omicho おうみちょう 市场",
        "东茶屋" to "higashi chaya ひがしちゃや 茶屋街",
        "西茶屋" to "nishi chaya にしちゃや",
        "尾山神社" to "oyama jinja おやまじんじゃ",
        "香林坊" to "korinbo こうりんぼう",
        "片町" to "katamachi かたまち",
        "犀川" to "saigawa さいがわ",
        "浅野川" to "asanogawa あさのがわ",
        "卯辰山" to "utatsuyama うたつやま 见晴台",
        "图书馆" to "toshokan としょかん 县立图书馆",
        "美术馆" to "bijutsukan びじゅつかん 21世纪 21st",
        "工艺馆" to "kogeikan こうげいかん 传统产业工艺馆 dento sangyo",
        "金泽城" to "kanazawa castle かなざわじょう",
        "フォーラス" to "forus ふぉーらす",
        "クロスゲート" to "crossgate くろすげーと",
        "ゲーマーズ" to "gamers げーまーず",
        "イオンシネマ" to "aeon cinema いおんしねま 永旺影院",
        "スターバックス" to "starbucks すたーばっくす 星巴克",
        "コロッケ" to "korokke ころっけ 可乐饼",
        "エムザ" to "mza m'za えむざ",
        "タテマチ" to "tatemachi たてまち 竖町",
        "ミュージアム" to "museum みゅーじあむ 博物馆",
        "カフェ" to "cafe かふぇ 咖啡",
        "ギャラリー" to "gallery ぎゃらりー 画廊",
        "オーツカ" to "otsuka おーつか 大冢 ハントンライス",
        "もてなしドーム" to "motenashi dome 款待穹顶",
        "パンケーキ" to "pancake ぱんけーき 松饼",
        "レモネード" to "lemonade れもねーど 柠檬水",
        "能登" to "noto のと",
        "小松" to "komatsu こまつ",
        "加贺" to "kaga かが",
        "福井" to "fukui ふくい",
        "东京" to "tokyo とうきょう",
        "准备莲" to "sehasu せーはす 莲生放送",
        "花帆" to "kaho かほ",
        "梢" to "kozue こずえ",
        "吟子" to "ginko ぎんこ",
        "瑠璃乃" to "rurino るりの",
        "慈" to "megumi めぐみ",
        "姬芽" to "hime ひめ",
        "沙耶香" to "sayaka さやか",
        "缀理" to "tsuzuri つづり",
        "小铃" to "kosuzu こすず"
    )

    private val stripRegex = Regex("[・･\\-_/\\\\|()（）「」『』【】\\[\\].,、。:：!！?？~～]")
    private val multiSpaceRegex = Regex("\\s+")

    fun normalize(input: String): String {
        if (input.isBlank()) return ""
        val nfkc = Normalizer.normalize(input, Normalizer.Form.NFKC).lowercase()
        val sb = StringBuilder(nfkc.length)
        for (ch in nfkc) {
            val folded = if (ch.code in 0x30A1..0x30F6) (ch.code - 0x60).toChar() else ch
            val mapped = kanjiFoldMap[folded]
            if (mapped != null) sb.append(mapped) else sb.append(folded)
        }
        return sb.toString()
            .replace(stripRegex, " ")
            .replace(multiSpaceRegex, " ")
            .trim()
    }

    private fun isSubsequence(needle: String, haystack: String): Boolean {
        if (needle.length < 2) return false
        var j = 0
        for (ch in haystack) {
            if (ch == needle[j]) {
                j++
                if (j == needle.length) return true
            }
        }
        return false
    }

    private fun fuzzyOverlapScore(needle: String, haystack: String): Int {
        if (needle.length < 3 || haystack.length < 2) return 0
        val haySet = haystack.toSet()
        var charHits = 0
        for (ch in needle) {
            if (ch in haySet) charHits++
        }
        val recall = charHits.toDouble() / needle.length
        if (recall < 0.65) return 0
        var bigramHits = 0
        val totalBigrams = (needle.length - 1).coerceAtLeast(1)
        for (i in 0 until needle.length - 1) {
            if (haystack.contains(needle.substring(i, i + 2))) bigramHits++
        }
        val bigramRatio = bigramHits.toDouble() / totalBigrams
        return (12.0 + recall * 18.0 + bigramRatio * 14.0).roundToInt()
    }

    private fun aliasesFor(normTitle: String): String {
        val sb = StringBuilder()
        for ((k, v) in landmarkAliases) {
            if (normTitle.contains(normalize(k))) {
                sb.append(' ').append(normalize(v))
            }
        }
        return sb.toString()
    }

    fun search(spots: List<Spot>, rawQuery: String, regions: List<RegionConfig>): List<Spot> {
        val normQuery = normalize(rawQuery)
        if (normQuery.isEmpty()) return spots
        val tokens = normQuery.split(" ").filter { it.isNotBlank() }
        if (tokens.isEmpty()) return spots
        val regMap = regions.associate { it.id to normalize("${it.name} ${it.group}") }

        return spots.mapNotNull { spot ->
            val titleZh = normalize(spot.nameZh)
            val titleJa = normalize(spot.nameJa)
            val titleCompact = (titleZh + titleJa).replace(" ", "")
            val aliases = aliasesFor("$titleZh $titleJa")
            val regText = regMap[spot.regionId] ?: normalize(spot.regionId)
            val descText = normalize("${spot.description} ${spot.hours ?: ""}")
            val fullCompact = "$titleZh$titleJa$aliases$regText$descText".replace(" ", "")

            var score = 0
            for (token in tokens) {
                val tc = token.replace(" ", "")
                when {
                    titleZh == token || titleJa == token -> score += 100
                    titleZh.startsWith(token) || titleJa.startsWith(token) -> score += 80
                    titleZh.contains(token) || titleJa.contains(token) || titleCompact.contains(tc) -> score += 65
                    aliases.contains(token) || aliases.replace(" ", "").contains(tc) -> score += 55
                    regText.contains(token) -> score += 40
                    descText.contains(token) || fullCompact.contains(tc) -> score += 25
                    isSubsequence(tc, titleCompact) -> score += 20
                    else -> {
                        val overlap = fuzzyOverlapScore(tc, titleCompact)
                        if (overlap > 0) score += overlap else return@mapNotNull null
                    }
                }
            }
            spot to score
        }.sortedByDescending { it.second }.map { it.first }
    }
}
