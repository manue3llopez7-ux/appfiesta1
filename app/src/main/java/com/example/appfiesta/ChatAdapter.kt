package com.example.appfiesta

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.appfiesta.databinding.ItemMessageBinding
import java.text.SimpleDateFormat
import java.util.*

data class Message(
    val id: String = "",
    val text: String = "",
    val sender: String = "",
    val timestamp: Long = 0L
)

class ChatAdapter(private val messages: List<Message>) :
    RecyclerView.Adapter<ChatAdapter.MessageViewHolder>() {

    inner class MessageViewHolder(private val binding: ItemMessageBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(message: Message) {
            binding.tvSender.text = message.sender
            binding.tvMessageText.text = message.text
            val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
            binding.tvTimestamp.text = sdf.format(Date(message.timestamp))
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val binding = ItemMessageBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MessageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(messages[position])
    }

    override fun getItemCount() = messages.size
}