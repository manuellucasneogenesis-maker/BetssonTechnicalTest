package com.betsson.interviewtest

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.betsson.interviewtest.databinding.ListItemBinding

class ItemAdapter(
    initialBets: List<Bet> = emptyList()
) : ListAdapter<Bet, ItemAdapter.ViewHolder>(BetDiffCallback) {

    init {
        if (initialBets.isNotEmpty()) {
            submitList(initialBets)
        }
    }

    class ViewHolder(private val binding: ListItemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Bet) {
            val context = binding.root.context
            binding.textView.text = item.type
            binding.sellInText.text = context.getString(R.string.sell_in_format, item.sellIn)
            binding.oddsText.text = context.getString(R.string.odds_format, item.odds)
            binding.betImage.contentDescription =
                context.getString(R.string.bet_image_content_description, item.type)
            binding.betImage.load(item.image) {
                crossfade(true)
                placeholder(R.mipmap.ic_launcher)
                error(R.mipmap.ic_launcher_round)
                transformations(RoundedCornersTransformation(16f))
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ListItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    object BetDiffCallback : DiffUtil.ItemCallback<Bet>() {
        override fun areItemsTheSame(oldItem: Bet, newItem: Bet): Boolean {
            return oldItem.type == newItem.type
        }

        override fun areContentsTheSame(oldItem: Bet, newItem: Bet): Boolean {
            return oldItem == newItem
        }
    }
}

