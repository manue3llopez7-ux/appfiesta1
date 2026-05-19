package com.example.appfiesta

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.appfiesta.databinding.ItemEventBinding

data class Event(
    val id: String = "",
    val name: String = "",
    val location: String = "",
    val date: String = "",
    val time: String = "",
    val description: String = ""
)

class EventAdapter(private val events: List<Event>) :
    RecyclerView.Adapter<EventAdapter.EventViewHolder>() {

    inner class EventViewHolder(private val binding: ItemEventBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(event: Event) {
            binding.tvEventName.text = event.name
            binding.tvEventDate.text = "${event.date} a las ${event.time}"
            binding.tvEventLocation.text = event.location

            // Botón Chat
            binding.btnChat.setOnClickListener {
                val context = binding.root.context
                val intent = Intent(context, ChatActivity::class.java).apply {
                    putExtra("eventId", event.id)
                    putExtra("eventName", event.name)
                }
                context.startActivity(intent)
            }

            // Botón Maps
            binding.btnMaps.setOnClickListener {
                val context = binding.root.context
                val uri = Uri.parse("geo:0,0?q=${Uri.encode(event.location)}")
                val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                mapIntent.setPackage("com.google.android.apps.maps")
                if (mapIntent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(mapIntent)
                } else {
                    val browserUri = Uri.parse("https://maps.google.com/?q=${Uri.encode(event.location)}")
                    context.startActivity(Intent(Intent.ACTION_VIEW, browserUri))
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = ItemEventBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return EventViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(events[position])
    }

    override fun getItemCount() = events.size
}