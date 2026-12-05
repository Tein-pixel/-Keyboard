package com.tein.keyboard

import java.util.Locale

/**
 * Small offline seed lexicon for the first V2 iteration.
 * It intentionally avoids broad fuzzy auto-correction: only explicit, high-confidence
 * typo pairs are automatically replaced. Prefix matches are suggestions only.
 */
object SuggestionEngine {
    private val indonesianWords = listOf(
        "akan", "aku", "anda", "apa", "apakah", "atau", "bagaimana", "baik", "banyak",
        "baru", "belajar", "belum", "benar", "bisa", "buat", "dan", "dapat", "dari",
        "dengan", "dia", "di", "dimana", "dunia", "halo", "hari", "harus", "hasil",
        "ini", "itu", "jadi", "jangan", "juga", "kalau", "kami", "kamu", "karena",
        "kata", "ke", "kita", "lagi", "lebih", "maaf", "makan", "mari", "masih",
        "mau", "memang", "menjadi", "mereka", "mungkin", "nama", "nanti", "negara",
        "orang", "pada", "pakai", "paling", "pergi", "perlu", "pernah", "pesan",
        "rumah", "saat", "saja", "sama", "sangat", "saya", "sebagai", "sekarang",
        "selalu", "semua", "sendiri", "setelah", "sudah", "tahu", "tak", "tanpa",
        "tapi", "telah", "teman", "tentang", "terima", "terus", "tidak", "tinggal",
        "untuk", "usaha", "waktu", "yang"
    )

    private val englishWords = listOf(
        "about", "after", "again", "all", "also", "always", "and", "answer", "any",
        "are", "around", "back", "because", "before", "being", "best", "better",
        "between", "book", "but", "can", "change", "come", "could", "day", "different",
        "do", "does", "down", "each", "even", "every", "example", "feel", "first",
        "for", "from", "fun", "get", "give", "good", "great", "had", "has", "have",
        "hello", "help", "here", "how", "if", "important", "into", "is", "it",
        "just", "know", "learn", "like", "little", "look", "make", "many", "more",
        "most", "much", "need", "never", "new", "not", "now", "of", "one", "only",
        "other", "our", "out", "people", "please", "right", "same", "see", "should",
        "some", "something", "still", "take", "thank", "that", "the", "their",
        "them", "then", "there", "these", "they", "think", "this", "time", "to",
        "today", "two", "use", "very", "want", "way", "we", "well", "what", "when",
        "where", "which", "will", "with", "work", "would", "you", "your"
    )

    private val indonesianCorrections = mapOf(
        "apkah" to "apakah",
        "dri" to "dari",
        "mngkin" to "mungkin",
        "seklah" to "sekolah",
        "skrg" to "sekarang",
        "temen" to "teman",
        "trima" to "terima",
        "terimakasih" to "terima kasih",
        "aktifitas" to "aktivitas",
        "resiko" to "risiko",
        "ijin" to "izin",
        "kwalitas" to "kualitas"
    )

    private val englishCorrections = mapOf(
        "adn" to "and",
        "agian" to "again",
        "becuase" to "because",
        "definately" to "definitely",
        "freind" to "friend",
        " teh" to " the",
        "thier" to "their",
        "todya" to "today",
        "wich" to "which",
        "woudl" to "would",
        "youre" to "you're"
    )

    fun suggestions(word: String, languageTag: String): List<String> {
        val token = word.trim()
        if (token.length < 2 || token.any { !it.isLetter() }) return emptyList()

        val lower = token.lowercase(Locale.ROOT)
        val dictionary = dictionaryFor(languageTag)
        val correction = correctionsFor(languageTag)[lower]
        val results = linkedSetOf<String>()

        if (correction != null && correction != lower) results.add(matchCase(token, correction))
        if (lower in dictionary) return results.take(3)

        dictionary.asSequence()
            .filter { it.startsWith(lower) && it != lower }
            .take(3 - results.size)
            .forEach { results.add(matchCase(token, it)) }

        return results.take(3)
    }

    fun correction(word: String, languageTag: String): String? {
        val token = word.trim()
        if (token.isEmpty() || token.any { !it.isLetter() }) return null
        val lower = token.lowercase(Locale.ROOT)
        val corrected = correctionsFor(languageTag)[lower] ?: return null
        return matchCase(token, corrected)
    }

    private fun dictionaryFor(languageTag: String): List<String> =
        if (languageTag.startsWith("id", ignoreCase = true)) indonesianWords else englishWords

    private fun correctionsFor(languageTag: String): Map<String, String> =
        if (languageTag.startsWith("id", ignoreCase = true)) indonesianCorrections else englishCorrections

    private fun matchCase(source: String, replacement: String): String = when {
        source.all { !it.isLetter() || it.isUpperCase() } -> replacement.uppercase(Locale.ROOT)
        source.firstOrNull()?.isUpperCase() == true ->
            replacement.replaceFirstChar { it.titlecase(Locale.ROOT) }
        else -> replacement
    }
}
