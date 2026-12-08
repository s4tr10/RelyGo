package com.example.finalproject_pemrogramanmobile.ui.mentor

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.util.LruCache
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
import com.example.finalproject_pemrogramanmobile.ui.common.ImageDecodeHelper
import java.util.concurrent.Executors

class ChatAdapter(
    private val onFindNearby: () -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var messages: List<ChatMessage> = emptyList()
    private var lastAnimatedPosition = -1
    private val decodeExecutor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val bitmapCache = object : LruCache<String, Bitmap>(8 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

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
            if (path.isNullOrBlank()) {
                binding.ivUserPhoto.tag = null
                binding.ivUserPhoto.setImageDrawable(null)
                binding.ivUserPhoto.visibility = View.GONE
                return
            }

            binding.ivUserPhoto.tag = path
            val cached = bitmapCache.get(path)
            if (cached != null && !cached.isRecycled) {
                binding.ivUserPhoto.setImageBitmap(cached)
                binding.ivUserPhoto.visibility = View.VISIBLE
                return
            }

            binding.ivUserPhoto.setImageDrawable(null)
            binding.ivUserPhoto.visibility = View.GONE
            decodeExecutor.execute {
                val decoded = ImageDecodeHelper.decodeSampledBitmap(path, 640)
                if (decoded != null) {
                    bitmapCache.put(path, decoded)
                }
                mainHandler.post {
                    if (binding.ivUserPhoto.tag == path && decoded != null && !decoded.isRecycled) {
                        binding.ivUserPhoto.setImageBitmap(decoded)
                        binding.ivUserPhoto.visibility = View.VISIBLE
                    }
                }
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
