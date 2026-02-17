package com.speedwalkjoe.thummim

import android.util.Log

// 1. Data structure for verse segments (e.g., 13-14)
data class VerseRange(val start: Int, val end: Int? = null)

// 2. Data structure for the final found reference
data class ScriptureReference(
    val reference: String,
    val book: String,
    val bookPath: String,
    val chapter: Int,
    val verseRanges: List<VerseRange>,
    val originalText: String = ""
)

class ScriptureDetector {

    companion object {
        private const val TAG = "ScriptureDetector"
    }

    data class BookInfo(val displayName: String, val urlPath: String)

    private fun MutableMap<String, BookInfo>.addBook(info: BookInfo, vararg keys: String) {
        keys.forEach { this[it] = info }
    }

    // 3. Comprehensive Dictionary for all Standard Works
    private val bookMappings = buildMap<String, BookInfo> {
        // --- OLD TESTAMENT ---
        addBook(BookInfo("Genesis", "ot/gen"), "genesis", "gen", "ge", "gn")
        addBook(BookInfo("Exodus", "ot/ex"), "exodus", "ex", "exo")
        addBook(BookInfo("Leviticus", "ot/lev"), "leviticus", "lev", "le", "lv")
        addBook(BookInfo("Numbers", "ot/num"), "numbers", "num", "nu", "nm")
        addBook(BookInfo("Deuteronomy", "ot/deut"), "deuteronomy", "deut", "de", "dt")
        addBook(BookInfo("Joshua", "ot/josh"), "joshua", "josh", "jos")
        addBook(BookInfo("Judges", "ot/judg"), "judges", "judg", "jdg", "jgs")
        addBook(BookInfo("Ruth", "ot/ruth"), "ruth", "rut")
        addBook(BookInfo("1 Samuel", "ot/1-sam"), "1 samuel", "1 sam", "1sa")
        addBook(BookInfo("2 Samuel", "ot/2-sam"), "2 samuel", "2 sam", "2sa")
        addBook(BookInfo("1 Kings", "ot/1-kgs"), "1 kings", "1 kgs", "1ki")
        addBook(BookInfo("2 Kings", "ot/2-kgs"), "2 kings", "2 kgs", "2ki")
        addBook(BookInfo("1 Chronicles", "ot/1-chr"), "1 chronicles", "1 chr", "1ch")
        addBook(BookInfo("2 Chronicles", "ot/2-chr"), "2 chronicles", "2 chr", "2ch")
        addBook(BookInfo("Ezra", "ot/ezra"), "ezra", "ezr")
        addBook(BookInfo("Nehemiah", "ot/neh"), "nehemiah", "neh", "ne")
        addBook(BookInfo("Esther", "ot/esth"), "esther", "esth", "est")
        addBook(BookInfo("Job", "ot/job"), "job", "jb")
        addBook(BookInfo("Psalms", "ot/ps"), "psalms", "ps", "psalm", "psa")
        addBook(BookInfo("Proverbs", "ot/prov"), "proverbs", "prov", "pro", "prv")
        addBook(BookInfo("Ecclesiastes", "ot/eccl"), "ecclesiastes", "eccl", "ecc")
        addBook(BookInfo("Song of Solomon", "ot/song"), "song of solomon", "song", "sos")
        addBook(BookInfo("Isaiah", "ot/isa"), "isaiah", "isa", "is")
        addBook(BookInfo("Jeremiah", "ot/jer"), "jeremiah", "jer", "je")
        addBook(BookInfo("Lamentations", "ot/lam"), "lamentations", "lam", "la")
        addBook(BookInfo("Ezekiel", "ot/ezek"), "ezekiel", "ezek", "eze")
        addBook(BookInfo("Daniel", "ot/dan"), "daniel", "dan", "da", "dn")
        addBook(BookInfo("Hosea", "ot/hos"), "hosea", "hos", "ho")
        addBook(BookInfo("Joel", "ot/joel"), "joel", "joe", "jl")
        addBook(BookInfo("Amos", "ot/amos"), "amos", "amo", "am")
        addBook(BookInfo("Obadiah", "ot/obad"), "obadiah", "obad", "ob")
        addBook(BookInfo("Jonah", "ot/jonah"), "jonah", "jon")
        addBook(BookInfo("Micah", "ot/mic"), "micah", "mic", "mi")
        addBook(BookInfo("Nahum", "ot/nah"), "nahum", "nah", "na")
        addBook(BookInfo("Habakkuk", "ot/hab"), "habakkuk", "hab", "hb")
        addBook(BookInfo("Zephaniah", "ot/zeph"), "zephaniah", "zeph", "zep", "zp")
        addBook(BookInfo("Haggai", "ot/hag"), "haggai", "hag", "hg")
        addBook(BookInfo("Zechariah", "ot/zech"), "zechariah", "zech", "zec", "zc")
        addBook(BookInfo("Malachi", "ot/mal"), "malachi", "mal", "ml")

        // --- NEW TESTAMENT ---
        addBook(BookInfo("Matthew", "nt/matt"), "matthew", "matt", "mt")
        addBook(BookInfo("Mark", "nt/mark"), "mark", "mk", "mrk")
        addBook(BookInfo("Luke", "nt/luke"), "luke", "luk", "lk")
        addBook(BookInfo("John", "nt/john"), "john", "jn", "jhn")
        addBook(BookInfo("Acts", "nt/acts"), "acts", "ac")
        addBook(BookInfo("Romans", "nt/rom"), "romans", "rom", "ro")
        addBook(BookInfo("1 Corinthians", "nt/1-cor"), "1 corinthians", "1 cor", "1co")
        addBook(BookInfo("2 Corinthians", "nt/2-cor"), "2 corinthians", "2 cor", "2co")
        addBook(BookInfo("Galatians", "nt/gal"), "galatians", "gal", "ga")
        addBook(BookInfo("Ephesians", "nt/eph"), "ephesians", "eph", "ep")
        addBook(BookInfo("Philippians", "nt/phil"), "philippians", "phil", "php", "phi")
        addBook(BookInfo("Colossians", "nt/col"), "colossians", "col", "cl")
        addBook(BookInfo("1 Thessalonians", "nt/1-thes"), "1 togetherness", "1 thes", "1th")
        addBook(BookInfo("2 Thessalonians", "nt/2-thes"), "2 togetherness", "2 thes", "2th")
        addBook(BookInfo("1 Timothy", "nt/1-tim"), "1 timothy", "1 tim", "1ti")
        addBook(BookInfo("2 Timothy", "nt/2-tim"), "2 timothy", "2 tim", "2ti")
        addBook(BookInfo("Titus", "nt/titus"), "titus", "tit", "ti")
        addBook(BookInfo("Philemon", "nt/philem"), "philemon", "philem", "phm")
        addBook(BookInfo("Hebrews", "nt/heb"), "hebrews", "heb", "he")
        addBook(BookInfo("James", "nt/james"), "james", "jas", "jm")
        addBook(BookInfo("1 Peter", "nt/1-pet"), "1 peter", "1 pet", "1pe")
        addBook(BookInfo("2 Peter", "nt/2-pet"), "2 peter", "2 pet", "2pe")
        addBook(BookInfo("1 John", "nt/1-jn"), "1 john", "1 jn", "1jn")
        addBook(BookInfo("2 John", "nt/2-jn"), "2 john", "2 jn", "2jn")
        addBook(BookInfo("3 John", "nt/3-jn"), "3 john", "3 jn", "3jn")
        addBook(BookInfo("Jude", "nt/jude"), "jude", "jud")
        addBook(BookInfo("Revelation", "nt/rev"), "revelation", "rev", "re")

        // --- BOOK OF MORMON ---
        addBook(BookInfo("1 Nephi", "bofm/1-ne"), "1 nephi", "1 ne", "1ne")
        addBook(BookInfo("2 Nephi", "bofm/2-ne"), "2 nephi", "2 ne", "2ne")
        addBook(BookInfo("Jacob", "bofm/jacob"), "jacob", "jac")
        addBook(BookInfo("Enos", "bofm/enos"), "enos", "en")
        addBook(BookInfo("Jarom", "bofm/jarom"), "jarom", "jar")
        addBook(BookInfo("Omni", "bofm/omni"), "omni", "om")
        addBook(BookInfo("Words of Mormon", "bofm/w-of-m"), "words of mormon", "w of m", "wofm")
        addBook(BookInfo("Mosiah", "bofm/mosiah"), "mosiah", "mos")
        addBook(BookInfo("Alma", "bofm/alma"), "alma", "al")
        addBook(BookInfo("Helaman", "bofm/hel"), "helaman", "hel")
        addBook(BookInfo("3 Nephi", "bofm/3-ne"), "3 nephi", "3 ne", "3ne")
        addBook(BookInfo("4 Nephi", "bofm/4-ne"), "4 nephi", "4 ne", "4ne")
        addBook(BookInfo("Mormon", "bofm/morm"), "mormon", "morm", "mor")
        addBook(BookInfo("Ether", "bofm/eth"), "ether", "eth", "et")
        addBook(BookInfo("Moroni", "bofm/moro"), "moroni", "moro", "mo")

        // --- DOCTRINE AND COVENANTS ---
        addBook(BookInfo("Doctrine and Covenants", "dc-testament/dc"), "doctrine and covenants", "d&c", "dc", "d and c")

        // --- PEARL OF GREAT PRICE ---
        addBook(BookInfo("Moses", "pgp/moses"), "moses", "mos")
        addBook(BookInfo("Abraham", "pgp/abr"), "abraham", "abr", "ab")
        addBook(BookInfo("Joseph Smith—Matthew", "pgp/js-m"), "joseph smith—matthew", "js-m", "jsm", "js matthew")
        addBook(BookInfo("Joseph Smith—History", "pgp/js-h"), "joseph smith—history", "js-h", "jsh", "js history")
        addBook(BookInfo("Articles of Faith", "pgp/a-of-f"), "articles of faith", "a of f", "aof")
    }

    /**
     * The core engine that finds scriptures within paragraphs.
     */
    fun detectScriptures(text: String, customAbbreviations: List<CustomAbbreviation> = emptyList()): List<ScriptureReference> {
        val references = mutableListOf<ScriptureReference>()

        // Pattern: [Book] [Chapter]:[Verse][Optional Range]
        val pattern = """\b([1-4]?\s*[A-Za-z&]+(?:\s+[A-Za-z&]+)*)\s+(\d+):(\d+)(?:[-—](\d+))?\b""".toRegex(RegexOption.IGNORE_CASE)

        pattern.findAll(text).forEach { match ->
            val bookPart = match.groups[1]?.value ?: ""
            val chapter = match.groups[2]?.value?.toIntOrNull() ?: 0

            val words = bookPart.trim().split(Regex("\\s+"))
            var foundBook: BookInfo? = null
            var actualBookInText = ""

            // Peeling Strategy: Handles "In 1 Nephi", "Read Alma", etc.
            for (i in words.indices) {
                val candidate = words.drop(i).joinToString(" ").lowercase().trim('.')

                foundBook = bookMappings[candidate] ?: customAbbreviations
                    .find { it.abbreviation.lowercase() == candidate }
                    ?.let { BookInfo(it.bookName, it.bookPath) }

                if (foundBook != null) {
                    actualBookInText = words.drop(i).joinToString(" ")
                    break
                }
            }

            if (foundBook != null) {
                val ranges = mutableListOf<VerseRange>()

                // 1. Add the primary verse/range from the regex match
                ranges.add(VerseRange(
                    match.groups[3]!!.value.toInt(),
                    match.groups[4]?.value?.toIntOrNull()
                ))

                // 2. Verse List "Gobbling": Look for trailing commas and verses (e.g., ", 17, 19-22")
                var currentPos = match.range.last + 1
                val listPattern = """^\s*,\s*(\d+)(?:[-—](\d+))?""".toRegex()
                var fullReferenceString = "$actualBookInText $chapter:${match.groups[3]!!.value}${if (match.groups[4] != null) "-${match.groups[4]!!.value}" else ""}"

                while (currentPos < text.length) {
                    val remainingText = text.substring(currentPos)
                    val listMatch = listPattern.find(remainingText) ?: break

                    val nextStart = listMatch.groups[1]!!.value.toInt()
                    val nextEnd = listMatch.groups[2]?.value?.toIntOrNull()

                    ranges.add(VerseRange(nextStart, nextEnd))
                    fullReferenceString += listMatch.value

                    currentPos += listMatch.range.last + 1
                }

                val finalRef = ScriptureReference(
                    reference = fullReferenceString,
                    book = foundBook.displayName,
                    bookPath = foundBook.urlPath,
                    chapter = chapter,
                    verseRanges = ranges,
                    originalText = text
                )
                references.add(finalRef)
                Log.d(TAG, "✓ Found Reference: ${finalRef.reference}")
            }
        }
        return references
    }
}