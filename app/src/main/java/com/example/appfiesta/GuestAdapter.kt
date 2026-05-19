package com.example.appfiesta

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.appfiesta.databinding.ItemGuestBinding

class GuestAdapter(
    private val guests: MutableList<String>,
    private val onRemove: (Int) -> Unit
) : RecyclerView.Adapter<GuestAdapter.GuestViewHolder>() {

    inner class GuestViewHolder(private val binding: ItemGuestBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(email: String, position: Int) {
            binding.tvGuestEmail.text = email
            binding.btnRemoveGuest.setOnClickListener { onRemove(position) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GuestViewHolder {
        val binding = ItemGuestBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return GuestViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GuestViewHolder, position: Int) {
        holder.bind(guests[position], position)
    }

    override fun getItemCount() = guests.size
}