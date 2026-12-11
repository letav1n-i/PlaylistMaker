package com.example.playlistmaker.ui.search.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.playlistmaker.databinding.ViewSearchHistoryClearButtonBinding

class SearchHistoryButtonAdapter(
    private val onClick: () -> Unit
) : RecyclerView.Adapter<SearchHistoryButtonAdapter.ButtonViewHolder>() {

    class ButtonViewHolder(private val binding: ViewSearchHistoryClearButtonBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(onClick: () -> Unit) {
            binding.clearSearchHistoryButton.setOnClickListener { onClick() }
        }

        companion object {
            fun from(parent: ViewGroup): ButtonViewHolder {
                val inflater = LayoutInflater.from(parent.context)
                val binding = ViewSearchHistoryClearButtonBinding.inflate(inflater, parent, false)
                return ButtonViewHolder(binding)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ButtonViewHolder =
        ButtonViewHolder.from(parent)

    override fun onBindViewHolder(holder: ButtonViewHolder, position: Int) {
        holder.bind(onClick)
    }

    override fun getItemCount() = 1
}
