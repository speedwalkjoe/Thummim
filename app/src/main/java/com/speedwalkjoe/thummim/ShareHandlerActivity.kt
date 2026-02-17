package com.speedwalkjoe.thummim

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri

class ShareHandlerActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "ThummimShare"
    }

    private val scriptureDetector by lazy { ScriptureDetector() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleSharedText()
    }

    private fun handleSharedText() {
        when {
            intent?.action == Intent.ACTION_SEND -> {
                if (intent.type == "text/plain") {
                    val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
                    if (sharedText != null) {
                        processSharedText(sharedText)
                    } else {
                        Toast.makeText(this, "No text found", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
            }
            else -> {
                finish()
            }
        }
    }

    private fun processSharedText(text: String) {
        Log.d(TAG, "Received text: '$text'")
        val customList = MainActivity.getCustomAbbreviations(this)
        val references = scriptureDetector.detectScriptures(text, customList)
        Log.d(TAG, "Found ${references.size} references")

        references.forEachIndexed { index, ref ->
            val firstRange = ref.verseRanges.firstOrNull()
            Log.d(TAG, "Reference $index: ${ref.reference} -> ${ref.book} ${ref.chapter}:${firstRange?.start}")
        }

        if (references.isEmpty()) {
            Toast.makeText(this, "No scripture references found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        if (references.size == 1) {
            showSingleReferenceDialog(references[0], text)
        } else {
            showMultipleReferencesDialog(references, text)
        }
    }

    private fun showSingleReferenceDialog(reference: ScriptureReference, fullText: String) {
        val options = arrayOf(
            "Open in Gospel Library",
            "Copy Reference",
            "Copy Full Text"
        )

        AlertDialog.Builder(this)
            .setTitle(reference.reference)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openInGospelLibrary(reference)
                    1 -> copyToClipboard(reference.reference)
                    2 -> copyToClipboard(fullText)
                }
                finish()
            }
            .setOnCancelListener { finish() }
            .show()
    }

    private fun showMultipleReferencesDialog(references: List<ScriptureReference>, fullText: String) {
        val referenceStrings = references.map { it.reference }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Select Scripture Reference")
            .setItems(referenceStrings) { _, which ->
                showSingleReferenceDialog(references[which], fullText)
            }
            // Logic updated to only copy the detected references on new lines
            .setNegativeButton("Copy All References") { _, _ ->
                val allRefsText = references.joinToString("\n") { it.reference }
                copyToClipboard(allRefsText)
                finish()
            }
            .setOnCancelListener { finish() }
            .show()
    }

    private fun openInGospelLibrary(reference: ScriptureReference) {
        val url = buildGospelLibraryUrl(reference)
        Log.d(TAG, "Opening URL: $url")

        try {
            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Error opening Gospel Library", e)
            Toast.makeText(this, "Could not open Gospel Library", Toast.LENGTH_SHORT).show()
        }
    }

    private fun buildGospelLibraryUrl(reference: ScriptureReference): String {
        val baseUrl = "https://www.churchofjesuschrist.org/study/scriptures"
        val chapter = reference.chapter

        val idParam = reference.verseRanges.joinToString(",") { range ->
            if (range.end != null) {
                "p${range.start}-p${range.end}"
            } else {
                "p${range.start}"
            }
        }

        val firstVerse = reference.verseRanges.firstOrNull()?.start ?: 1

        return "$baseUrl/${reference.bookPath}/$chapter?lang=eng&id=$idParam#p$firstVerse"
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Scripture", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, "Copied to clipboard", Toast.LENGTH_SHORT).show()
    }
}