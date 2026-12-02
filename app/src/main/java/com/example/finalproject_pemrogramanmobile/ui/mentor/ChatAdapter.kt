package com.example.finalproject_pemrogramanmobile.ui.mentor

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.model.ChatMessage
import com.example.finalproject_pemrogramanmobile.data.model.SafetyTriage
import com.example.finalproject_pemrogramanmobile.databinding.ItemChatMentorBinding
import com.example.finalproject_pemrogramanmobile.databinding.ItemChatUserBinding
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion

class ChatAdapter(
    private val onFindNearby: () -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var messages: List<ChatMessage> = emptyList()
    private var lastAnimatedPosition = -1

    fun submitList(list: List<ChatMessage>) {
        if (list.isEmpty()) {
            lastAnimatedPosition = -1
        }
        messages = list
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].isUser) TYPE_USER else TYPE_MENTOR
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_USER) {
            UserViewHolder(ItemChatUserBinding.inflate(inflater, parent, false))
        } else {
            MentorViewHolder(ItemChatMentorBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = messages[position]
        if (holder is UserViewHolder) holder.bind(item)
        else if (holder is MentorViewHolder) holder.bind(item)
        if (position > lastAnimatedPosition) {
            AppleMotion.animatePopIn(holder.itemView)
            lastAnimatedPosition = position
        }
    }

    override fun getItemCount(): Int = messages.size

    inner class UserViewHolder(private val binding: ItemChatUserBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(msg: ChatMessage) {
            binding.tvUserMsg.text = msg.text
            val path = msg.imagePath
            if (!path.isNullOrBlank()) {
                val bmp = BitmapFactory.decodeFile(path)
                if (bmp != null) {
                    binding.ivUserPhoto.setImageBitmap(bmp)
                    binding.ivUserPhoto.visibility = View.VISIBLE
                } else {
                    binding.ivUserPhoto.visibility = View.GONE
                }
            } else {
                binding.ivUserPhoto.visibility = View.GONE
            }
        }
    }

    inner class MentorViewHolder(private val binding: ItemChatMentorBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(msg: ChatMessage) {
            val ctx = binding.root.context
            binding.tvMentorMsg.text = msg.text
            val triage = msg.triage ?: SafetyTriage.USE_CAUTION
            val (fgRes, bgRes, iconRes, labelRes) = when (triage) {
                SafetyTriage.SAFE_DIY -> Quad(
                    R.color.rely_status_safe,
                    R.color.rely_status_safe_bg,
                    R.drawable.ic_check,
                    R.string.mentor_triage_safe
                )
                SafetyTriage.USE_CAUTION -> Quad(
                    R.color.rely_status_caution,
                    R.color.rely_status_caution_bg,
                    R.drawable.ic_shield,
                    R.string.mentor_triage_caution
                )
                SafetyTriage.CALL_A_PRO -> Quad(
                    R.color.rely_status_danger,
                    R.color.rely_status_danger_bg,
                    R.drawable.ic_warning,
                    R.string.mentor_triage_pro
                )
            }
            binding.boxTriageBadge.backgroundTintList = ContextCompat.getColorStateList(ctx, bgRes)
            binding.tvTriageLabel.setTextColor(ContextCompat.getColor(ctx, fgRes))
            binding.tvTriageLabel.setText(labelRes)
            binding.ivTriageIcon.setImageResource(iconRes)
            ImageViewCompat.setImageTintList(
                binding.ivTriageIcon,
                ContextCompat.getColorStateList(ctx, fgRes)
            )

            if (triage == SafetyTriage.CALL_A_PRO) {
                binding.btnMentorFindNearby.visibility = View.VISIBLE
                binding.btnMentorFindNearby.setOnClickListener { onFindNearby() }
            } else {
                binding.btnMentorFindNearby.visibility = View.GONE
            }
        }
    }

    private data class Quad(val fg: Int, val bg: Int, val icon: Int, val label: Int)

    companion object {
        private const val TYPE_USER = 1
        private const val TYPE_MENTOR = 2
    }
}
