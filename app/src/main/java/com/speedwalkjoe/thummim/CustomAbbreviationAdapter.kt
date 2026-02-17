package com.speedwalkjoe.thummim

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

data class CustomAbbreviation(
    val abbreviation: String,
    val bookName: String,
    val bookPath: String
)

class CustomAbbreviationAdapter(
    private val abbreviations: MutableList<CustomAbbreviation>,
    private val onDelete: (CustomAbbreviation) -> Unit
) : RecyclerView.Adapter<CustomAbbreviationAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val abbreviationText: TextView = view.findViewById(R.id.abbreviationText)
        val bookNameText: TextView = view.findViewById(R.id.bookNameText)
        val deleteButton: MaterialButton = view.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_custom_abbreviation, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = abbreviations[position]
        holder.abbreviationText.text = item.abbreviation
        holder.bookNameText.text = item.bookName
        holder.deleteButton.setOnClickListener {
            onDelete(item)
        }
    }

    override fun getItemCount() = abbreviations.size

    fun updateData(newAbbreviations: List<CustomAbbreviation>) {
        val diffCallback = AbbreviationDiffCallback(abbreviations, newAbbreviations)
        val diffResult = DiffUtil.calculateDiff(diffCallback)

        abbreviations.clear()
        abbreviations.addAll(newAbbreviations)

        diffResult.dispatchUpdatesTo(this)
    }

    // Helper class to help DiffUtil compare lists
    class AbbreviationDiffCallback(
        private val oldList: List<CustomAbbreviation>,
        private val newList: List<CustomAbbreviation>
    ) : DiffUtil.Callback() {

        override fun getOldListSize(): Int = oldList.size
        override fun getNewListSize(): Int = newList.size

        override fun areItemsTheSame(oldPos: Int, newPos: Int): Boolean {
            // Check if it's the same unique abbreviation string
            return oldList[oldPos].abbreviation == newList[newPos].abbreviation
        }

        override fun areContentsTheSame(oldPos: Int, newPos: Int): Boolean {
            // Check if the data inside the row has changed
            return oldList[oldPos] == newList[newPos]
        }
    }
}