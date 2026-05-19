package com.example.appfiesta

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appfiesta.databinding.ActivityDashboardBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private val eventList = mutableListOf<Event>()
    private lateinit var adapter: EventAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        NotificationHelper.createChannel(this)
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val email = auth.currentUser?.email ?: "Usuario"
        binding.tvGreeting.text = "¡Hola! 👋"
        binding.tvSubGreeting.text = email
        binding.tvProfileEmail.text = email

        // RecyclerView
        adapter = EventAdapter(eventList)
        binding.rvEvents.layoutManager = LinearLayoutManager(this)
        binding.rvEvents.adapter = adapter

        loadEvents()

        // Verificar eventos próximos (dentro de las próximas 24 horas)
        for (event in eventList) {
            try {
                val sdf = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
                val eventDate = sdf.parse("${event.date} ${event.time}")
                val now = java.util.Date()
                val diff = eventDate.time - now.time
                val hoursLeft = diff / (1000 * 60 * 60)
                if (hoursLeft in 0..24) {
                    NotificationHelper.showEventNotification(
                        this,
                        event.name,
                        "${hoursLeft}h"
                    )
                }
            } catch (e: Exception) {
                // ignorar error de formato de fecha
            }
        }
        // FAB
        binding.fabCreateEvent.setOnClickListener {
            startActivity(Intent(this, CreateEventActivity::class.java))
        }

        // Cerrar sesión
        binding.btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, WelcomeActivity::class.java))
            finishAffinity()
        }

        // Bottom Navigation
        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    binding.viewEvents.visibility = View.VISIBLE
                    binding.viewProfile.visibility = View.GONE
                    binding.fabCreateEvent.visibility = View.VISIBLE
                    binding.tvSubGreeting.text = email
                    true
                }
                R.id.nav_create -> {
                    startActivity(Intent(this, CreateEventActivity::class.java))
                    true
                }
                R.id.nav_profile -> {
                    binding.viewEvents.visibility = View.GONE
                    binding.viewProfile.visibility = View.VISIBLE
                    binding.fabCreateEvent.visibility = View.GONE
                    binding.tvSubGreeting.text = "Tu perfil"
                    binding.tvEventCount.text = "${eventList.size} eventos creados"
                    true
                }
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadEvents()
    }

    private fun loadEvents() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("events")
            .whereEqualTo("createdBy", uid)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                eventList.clear()
                for (doc in documents) {
                    val event = Event(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        location = doc.getString("location") ?: "",
                        date = doc.getString("date") ?: "",
                        time = doc.getString("time") ?: "",
                        description = doc.getString("description") ?: ""
                    )
                    eventList.add(event)
                }
                adapter.notifyDataSetChanged()

                if (eventList.isEmpty()) {
                    binding.tvEmptyState.visibility = View.VISIBLE
                    binding.rvEvents.visibility = View.GONE
                } else {
                    binding.tvEmptyState.visibility = View.GONE
                    binding.rvEvents.visibility = View.VISIBLE
                }

                binding.tvEventCount.text = "${eventList.size} eventos creados"
            }
            .addOnFailureListener {
                binding.tvEmptyState.visibility = View.VISIBLE
                binding.rvEvents.visibility = View.GONE
            }
    }
}