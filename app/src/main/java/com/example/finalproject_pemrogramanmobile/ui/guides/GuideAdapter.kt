package com.example.finalproject_pemrogramanmobile.ui.guides

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.data.model.GuideCategory
import com.example.finalproject_pemrogramanmobile.data.model.GuideItem
import com.example.finalproject_pemrogramanmobile.databinding.ItemGuideCardBinding
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress

class GuideAdapter(
    private val language: AppLanguage,
    private val completedIds: Set<String>,
    private val onGuideClick: (GuideItem) -> Unit
) : RecyclerView.Adapter<GuideAdapter.GuideViewHolder>() {

    private var items: List<GuideItem> = emptyList()

    fun submitList(newItems: List<GuideItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GuideViewHolder {
        val binding = ItemGuideCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return GuideViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GuideViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class GuideViewHolder(private val binding: ItemGuideCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: GuideItem) {
            val ctx = binding.root.context
            binding.tvGuideTitle.text = item.title(language)
            binding.tvGuideMeta.text = ctx.getString(
                R.string.guides_meta_format,
                item.minutes,
                item.difficulty(language)
            )
            val iconRes = when (item.category) {
                GuideCategory.DAILY_LOOK -> R.drawable.ic_cat_look
                GuideCategory.HOME -> R.drawable.ic_cat_home
                GuideCategory.ROAD -> R.drawable.ic_cat_road
                GuideCategory.HELP -> R.drawable.ic_cat_help
            }
            binding.ivGuideIcon.setImageResource(iconRes)
            binding.tvGuideDoneBadge.visibility =
                if (completedIds.contains(item.id)) View.VISIBLE else View.GONE

            binding.root.attachApplePress(scaleDown = 0.98f)
            binding.root.setOnClickListener {
                onGuideClick(item)
            }
        }
    }
}
