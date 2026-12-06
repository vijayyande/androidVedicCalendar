package app.vedic.panchang.core

import java.util.Locale

enum class Lang(val code: String, val label: String, val native: String) {
    EN("en", "EN", "English"),
    HI("hi", "हिं", "हिन्दी"),
    MR("mr", "मरा", "मराठी"),
    GU("gu", "ગુ", "ગુજરાતી"),
    BN("bn", "বাং", "বাংলা"),
    TA("ta", "தமி", "தமிழ்"),
    TE("te", "తెలు", "తెలుగు"),
    KN("kn", "ಕನ್ನ", "ಕನ್ನಡ"),
    ML("ml", "മല", "മലയാളം"),
    PA("pa", "ਪੰ", "ਪੰਜਾਬੀ");

    val locale: Locale get() = Locale.forLanguageTag(code)

    companion object {
        fun byCode(c: String?) = entries.firstOrNull { it.code == c } ?: EN
    }
}

/**
 * Converts Devanagari text to other Indic scripts. Used for Sanskrit-derived panchang terms
 * and festival names, which are written the same way (phonetically) across Indian languages.
 */
object Translit {
    fun to(s: String, lang: Lang): String = when (lang) {
        Lang.EN, Lang.HI, Lang.MR -> s
        Lang.TA -> tamil(norm(s))
        Lang.BN -> offset(norm(s), 0x80)
        Lang.PA -> offset(norm(s), 0x100)
        Lang.GU -> offset(norm(s), 0x180)
        Lang.TE -> offset(norm(s), 0x300)
        Lang.KN -> offset(norm(s), 0x380)
        Lang.ML -> offset(norm(s), 0x400)
    }

    private val NUKTA = mapOf(
        'क़' to 'क', 'ख़' to 'ख', 'ग़' to 'ग', 'ज़' to 'ज',
        'ड़' to 'ड', 'ढ़' to 'ढ', 'फ़' to 'फ', 'य़' to 'य',
    )

    private fun norm(s: String) = buildString {
        for (c in s) {
            val r = NUKTA[c]
            when {
                r != null -> append(r)
                c == '़' -> {}
                else -> append(c)
            }
        }
    }

    private fun offset(s: String, off: Int) = buildString {
        for (c in s) {
            val code = c.code
            when {
                off == 0x80 && code == 0x0935 -> append('ব') // Bengali has no 'va'
                code in 0x0900..0x0963 -> append((code + off).toChar())
                else -> append(c)
            }
        }
    }

    private val TA_MAP: Map<Char, String> = HashMap<Char, String>().apply {
        val v = "अअ आஆ इஇ ईஈ उஉ ऊஊ एஏ ऐஐ ओஓ औஔ ऑஆ"
        v.split(" ").forEach { put(it[0], it.substring(1)) }
        val m = "ाா िி ीீ ुு ूூ ेே ैை ोோ ौௌ ृரு"
        m.split(" ").forEach { put(it[0], it.substring(1)) }
        val c = "कக खக गக घக ङங चச छச जஜ झஜ ञஞ टட ठட डட ढட णண तத थத दத धத नந पப फப बப भப मம यய रர लல ळள वவ शஶ षஷ सஸ हஹ"
        c.split(" ").forEach { put(it[0], it.substring(1)) }
        put('ं', "ம்"); put('ँ', "ம்"); put('ः', "ஃ"); put('्', "்")
    }

    private fun tamil(s: String) = buildString {
        for (c in s) append(TA_MAP[c] ?: c.toString())
    }
}
