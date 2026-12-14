package com.chikachi.hasunosora.pilgrimage.util

import com.chikachi.hasunosora.pilgrimage.model.RegionConfig
import com.chikachi.hasunosora.pilgrimage.model.Spot
import java.text.Normalizer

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
        '實' to "实", '実' to "实", '寫' to "写", '絵' to "绘", '繪' to "绘",
        '畫' to "画", '聲' to "声", '優' to "优", '連' to "连", '聯' to "联",
        '動' to "动", '記' to "记", '錄' to "录", '録' to "录",
        '準' to "准", '備' to "备", '蓮' to "莲", '華' to "华", '葉' to "叶",
        '龍' to "龙", '竜' to "龙", '寶' to "宝", '壽' to "寿",
        '湯' to "汤", '溫' to "温", '黒' to "黑", '來' to "来",
        '號' to "号", '點' to "点", '臺' to "台", '灣' to "湾", '樓' to "楼",
        '買' to "买", '賣' to "卖", '売' to "卖", '飯' to "饭", '麵' to "面", '麺' to "面",
        '蔵' to "藏", 'ヶ' to "", 'ケ' to "", 'ノ' to "", 'の' to "", '之' to ""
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
        "金泽城" to "kanazawa castle かなざわじょう",
        "フォーラス" to "forus ふぉーらす",
        "クロスゲート" to "crossgate くろすげーと",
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
                    isSubsequence(tc, titleCompact) -> score += 18
                    else -> return@mapNotNull null
                }
            }
            spot to score
        }.sortedByDescending { it.second }.map { it.first }
    }
}
