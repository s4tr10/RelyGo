package com.example.finalproject_pemrogramanmobile.ui.guides

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.data.model.GuideCategory
import com.example.finalproject_pemrogramanmobile.data.model.GuideItem
import com.example.finalproject_pemrogramanmobile.databinding.ItemFeaturedGuideCardBinding
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion.attachApplePress

class FeaturedGuideAdapter(
    private val language: AppLanguage,
    private val completedIds: Set<String>,
    private val onGuideClick: (GuideItem) -> Unit
) : RecyclerView.Adapter<FeaturedGuideAdapter.ShowcaseViewHolder>() {

    private var items: List<GuideItem> = emptyList()

    fun submitList(newItems: List<GuideItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShowcaseViewHolder {
        val binding = ItemFeaturedGuideCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ShowcaseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ShowcaseViewHolder, position: Int) {
        holder.bind(items[position], position)
    }

    override fun getItemCount(): Int = items.size

    inner class ShowcaseViewHolder(private val binding: ItemFeaturedGuideCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: GuideItem, position: Int) {
            val ctx = binding.root.context
            val styleIndex = position % 3
            val bgRes = when (styleIndex) {
                0 -> R.drawable.bg_showcase_dark
                1 -> R.drawable.bg_showcase_sand
                else -> R.drawable.bg_showcase_sage
            }
            val fgColor = ContextCompat.getColor(
                ctx,
                if (styleIndex == 0) R.color.rely_card_on_dark else R.color.rely_card_on_light
            )

            binding.boxShowcaseBg.setBackgroundResource(bgRes)
            binding.boxShowcaseCatPill.setBackgroundResource(
                if (styleIndex == 0) R.drawable.bg_pill_translucent_dark else R.drawable.bg_pill_white
            )
            binding.boxShowcaseCatPill.alpha = if (styleIndex == 0) 1f else 0.88f
            binding.ivShowcaseIcon.imageTintList = ColorStateList.valueOf(fgColor)
            binding.ivShowcaseWatermark.imageTintList = ColorStateList.valueOf(fgColor)
            binding.tvShowcaseCat.setTextColor(fgColor)
            binding.tvShowcaseTitle.setTextColor(fgColor)
            binding.tvShowcaseMeta.setTextColor(fgColor)

            val (iconRes, catLabelRes) = when (item.category) {
                GuideCategory.DAILY_LOOK -> R.drawable.ic_cat_look to R.string.guides_cat_look
                GuideCategory.HOME -> R.drawable.ic_cat_home to R.string.guides_cat_home
                GuideCategory.ROAD -> R.drawable.ic_cat_road to R.string.guides_cat_road
                GuideCategory.HELP -> R.drawable.ic_cat_help to R.string.guides_cat_help
            }

            binding.ivShowcaseIcon.setImageResource(iconRes)
            binding.ivShowcaseWatermark.setImageResource(iconRes)
            binding.tvShowcaseCat.setText(catLabelRes)
            binding.tvShowcaseTitle.text = item.title(language)
            binding.tvShowcaseMeta.text = ctx.getString(
                R.string.guides_meta_format,
                item.minutes,
                item.difficulty(language)
            )
            binding.tvShowcaseDoneDot.visibility =
                if (completedIds.contains(item.id)) View.VISIBLE else View.GONE

            binding.cardShowcaseRoot.attachApplePress(scaleDown = 0.96f)
            binding.cardShowcaseRoot.setOnClickListener {
                onGuideClick(item)
            }
        }
    }
}
