package com.speedwalkjoe.thummim

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var bookSpinner: AutoCompleteTextView
    private lateinit var abbreviationInput: TextInputEditText
    private lateinit var addButton: MaterialButton
    private lateinit var customAbbreviationsRecyclerView: RecyclerView
    private lateinit var noCustomAbbreviationsText: TextView
    private lateinit var testInput: TextInputEditText
    private lateinit var testButton: MaterialButton
    private lateinit var testResults: TextView

    private lateinit var adapter: CustomAbbreviationAdapter

    private val scriptureDetector by lazy { ScriptureDetector() }
    private val customAbbreviations = mutableListOf<CustomAbbreviation>()

    // Updated paths to match ScriptureDetector.kt exactly
    private val availableBooks = listOf(
        BookOption("Genesis", "ot/gen"),
        BookOption("Exodus", "ot/ex"),
        BookOption("Leviticus", "ot/lev"),
        BookOption("Numbers", "ot/num"),
        BookOption("Deuteronomy", "ot/deut"),
        BookOption("Joshua", "ot/josh"),
        BookOption("Judges", "ot/judg"),
        BookOption("Ruth", "ot/ruth"),
        BookOption("1 Samuel", "ot/1-sam"),
        BookOption("2 Samuel", "ot/2-sam"),
        BookOption("1 Kings", "ot/1-kgs"),
        BookOption("2 Kings", "ot/2-kgs"),
        BookOption("1 Chronicles", "ot/1-chr"),
        BookOption("2 Chronicles", "ot/2-chr"),
        BookOption("Ezra", "ot/ezra"),
        BookOption("Nehemiah", "ot/neh"),
        BookOption("Esther", "ot/esth"),
        BookOption("Job", "ot/job"),
        BookOption("Psalms", "ot/ps"),
        BookOption("Proverbs", "ot/prov"),
        BookOption("Ecclesiastes", "ot/eccl"),
        BookOption("Song of Solomon", "ot/song"),
        BookOption("Isaiah", "ot/isa"),
        BookOption("Jeremiah", "ot/jer"),
        BookOption("Lamentations", "ot/lam"),
        BookOption("Ezekiel", "ot/ezek"),
        BookOption("Daniel", "ot/dan"),
        BookOption("Hosea", "ot/hos"),
        BookOption("Joel", "ot/joel"),
        BookOption("Amos", "ot/amos"),
        BookOption("Obadiah", "ot/obad"),
        BookOption("Jonah", "ot/jonah"),
        BookOption("Micah", "ot/mic"),
        BookOption("Nahum", "ot/nah"),
        BookOption("Habakkuk", "ot/hab"),
        BookOption("Zephaniah", "ot/zeph"),
        BookOption("Haggai", "ot/hag"),
        BookOption("Zechariah", "ot/zech"),
        BookOption("Malachi", "ot/mal"),
        BookOption("Matthew", "nt/matt"),
        BookOption("Mark", "nt/mark"),
        BookOption("Luke", "nt/luke"),
        BookOption("John", "nt/john"),
        BookOption("Acts", "nt/acts"),
        BookOption("Romans", "nt/rom"),
        BookOption("1 Corinthians", "nt/1-cor"),
        BookOption("2 Corinthians", "nt/2-cor"),
        BookOption("Galatians", "nt/gal"),
        BookOption("Ephesians", "nt/eph"),
        BookOption("Philippians", "nt/phil"),
        BookOption("Colossians", "nt/col"),
        BookOption("1 Thessalonians", "nt/1-thes"),
        BookOption("2 Thessalonians", "nt/2-thes"),
        BookOption("1 Timothy", "nt/1-tim"),
        BookOption("2 Timothy", "nt/2-tim"),
        BookOption("Titus", "nt/titus"),
        BookOption("Philemon", "nt/philem"),
        BookOption("Hebrews", "nt/heb"),
        BookOption("James", "nt/james"),
        BookOption("1 Peter", "nt/1-pet"),
        BookOption("2 Peter", "nt/2-pet"),
        BookOption("1 John", "nt/1-jn"),
        BookOption("2 John", "nt/2-jn"),
        BookOption("3 John", "nt/3-jn"),
        BookOption("Jude", "nt/jude"),
        BookOption("Revelation", "nt/rev"),
        BookOption("1 Nephi", "bofm/1-ne"),
        BookOption("2 Nephi", "bofm/2-ne"),
        BookOption("Jacob", "bofm/jacob"),
        BookOption("Enos", "bofm/enos"),
        BookOption("Jarom", "bofm/jarom"),
        BookOption("Omni", "bofm/omni"),
        BookOption("Words of Mormon", "bofm/w-of-m"),
        BookOption("Mosiah", "bofm/mosiah"),
        BookOption("Alma", "bofm/alma"),
        BookOption("Helaman", "bofm/hel"),
        BookOption("3 Nephi", "bofm/3-ne"),
        BookOption("4 Nephi", "bofm/4-ne"),
        BookOption("Mormon", "bofm/morm"),
        BookOption("Ether", "bofm/eth"),
        BookOption("Moroni", "bofm/moro"),
        BookOption("Doctrine and Covenants", "dc-testament/dc"),
        BookOption("Moses", "pgp/moses"),
        BookOption("Abraham", "pgp/abr"),
        BookOption("Joseph Smith—Matthew", "pgp/js-m"),
        BookOption("Joseph Smith—History", "pgp/js-h"),
        BookOption("Articles of Faith", "pgp/a-of-f")
    )

    data class BookOption(val name: String, val path: String)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()
        setupBookSpinner()
        setupRecyclerView()
        loadCustomAbbreviations()
        setupListeners()
    }

    private fun initializeViews() {
        bookSpinner = findViewById(R.id.bookSpinner)
        abbreviationInput = findViewById(R.id.abbreviationInput)
        addButton = findViewById(R.id.addAbbreviationButton)
        customAbbreviationsRecyclerView = findViewById(R.id.customAbbreviationsRecyclerView)
        noCustomAbbreviationsText = findViewById(R.id.noCustomAbbreviationsText)
        testInput = findViewById(R.id.testInput)
        testButton = findViewById(R.id.testButton)
        testResults = findViewById(R.id.testResults)
    }

    private fun setupBookSpinner() {
        val bookNames = availableBooks.map { it.name }
        val arrayAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, bookNames)
        bookSpinner.setAdapter(arrayAdapter)
    }

    private fun setupRecyclerView() {
        adapter = CustomAbbreviationAdapter(customAbbreviations) { abbreviation ->
            deleteCustomAbbreviation(abbreviation)
        }
        customAbbreviationsRecyclerView.layoutManager = LinearLayoutManager(this)
        customAbbreviationsRecyclerView.adapter = adapter
    }

    private fun setupListeners() {
        addButton.setOnClickListener {
            addCustomAbbreviation()
        }

        testButton.setOnClickListener {
            testDetection()
        }
    }

    private fun addCustomAbbreviation() {
        val bookName = bookSpinner.text.toString()
        val abbreviation = abbreviationInput.text.toString().trim().lowercase()

        if (bookName.isEmpty()) {
            bookSpinner.error = "Please select a book"
            return
        }

        if (abbreviation.isEmpty()) {
            abbreviationInput.error = "Please enter an abbreviation"
            return
        }

        val selectedBook = availableBooks.find { it.name == bookName } ?: return

        val customAbbr = CustomAbbreviation(abbreviation, selectedBook.name, selectedBook.path)
        customAbbreviations.add(customAbbr)

        saveCustomAbbreviations()
        adapter.updateData(customAbbreviations)
        updateEmptyState()

        abbreviationInput.text?.clear()
        bookSpinner.text.clear()
    }

    private fun deleteCustomAbbreviation(abbreviation: CustomAbbreviation) {
        customAbbreviations.remove(abbreviation)
        saveCustomAbbreviations()
        adapter.updateData(customAbbreviations)
        updateEmptyState()
    }

    private fun saveCustomAbbreviations() {
        val prefs = getSharedPreferences("thummim_prefs", MODE_PRIVATE)
        val jsonArray = JSONArray()

        customAbbreviations.forEach { abbr ->
            val jsonObject = JSONObject()
            jsonObject.put("abbreviation", abbr.abbreviation)
            jsonObject.put("bookName", abbr.bookName)
            jsonObject.put("bookPath", abbr.bookPath)
            jsonArray.put(jsonObject)
        }

        prefs.edit {
            putString("custom_abbreviations", jsonArray.toString())
        }
    }

    private fun loadCustomAbbreviations() {
        val prefs = getSharedPreferences("thummim_prefs", MODE_PRIVATE)
        val jsonString = prefs.getString("custom_abbreviations", "[]") ?: "[]"

        try {
            val jsonArray = JSONArray(jsonString)
            customAbbreviations.clear()
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                customAbbreviations.add(
                    CustomAbbreviation(
                        jsonObject.getString("abbreviation"),
                        jsonObject.getString("bookName"),
                        jsonObject.getString("bookPath")
                    )
                )
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Error parsing abbreviations", e)
        }

        adapter.updateData(customAbbreviations)
        updateEmptyState()
    }

    private fun updateEmptyState() {
        if (customAbbreviations.isEmpty()) {
            customAbbreviationsRecyclerView.visibility = View.GONE
            noCustomAbbreviationsText.visibility = View.VISIBLE
        } else {
            customAbbreviationsRecyclerView.visibility = View.VISIBLE
            noCustomAbbreviationsText.visibility = View.GONE
        }
    }

    private fun testDetection() {
        val text = testInput.text.toString()
        if (text.isEmpty()) {
            testResults.visibility = View.GONE
            return
        }

        val references = scriptureDetector.detectScriptures(text, customAbbreviations)

        if (references.isEmpty()) {
            testResults.setText(R.string.test_no_results)
        } else {
            // Updated to use the new 'reference' string which includes all ranges
            val results = references.joinToString("\n") { "✓ ${it.reference}" }
            testResults.text = getString(R.string.test_results_found, references.size, results)
        }

        testResults.visibility = View.VISIBLE
    }

    companion object {
        fun getCustomAbbreviations(context: Context): List<CustomAbbreviation> {
            val prefs = context.getSharedPreferences("thummim_prefs", MODE_PRIVATE)
            val jsonString = prefs.getString("custom_abbreviations", "[]") ?: "[]"

            return try {
                val jsonArray = JSONArray(jsonString)
                val abbreviations = mutableListOf<CustomAbbreviation>()
                for (i in 0 until jsonArray.length()) {
                    val jsonObject = jsonArray.getJSONObject(i)
                    abbreviations.add(
                        CustomAbbreviation(
                            jsonObject.getString("abbreviation"),
                            jsonObject.getString("bookName"),
                            jsonObject.getString("bookPath")
                        )
                    )
                }
                abbreviations
            } catch (e: Exception) {
                Log.e("MainActivity", "Error loading abbreviations", e)
                emptyList()
            }
        }
    }
}