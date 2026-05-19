package com.example.appfiesta

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appfiesta.databinding.ActivityCreateEventBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CreateEventActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateEventBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private val guestList = mutableListOf<String>()
    private lateinit var guestAdapter: GuestAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateEventBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        // Botón regresar
        binding.btnBack.setOnClickListener { finish() }

        // RecyclerView de invitados
        guestAdapter = GuestAdapter(guestList) { position ->
            guestList.removeAt(position)
            guestAdapter.notifyDataSetChanged()
        }
        binding.rvGuests.layoutManager = LinearLayoutManager(this)
        binding.rvGuests.adapter = guestAdapter

        // Agregar invitado
        binding.btnAddGuest.setOnClickListener {
            val email = binding.etGuestEmail.text.toString().trim()
            if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Ingresa un correo válido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (guestList.contains(email)) {
                Toast.makeText(this, "Ese correo ya fue agregado", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            guestList.add(email)
            guestAdapter.notifyDataSetChanged()
            binding.etGuestEmail.text.clear()
        }

        // Abrir Google Maps
        binding.btnOpenMaps.setOnClickListener {
            val location = binding.etLocation.text.toString().trim()
            if (location.isEmpty()) {
                Toast.makeText(this, "Escribe una ubicación primero", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val uri = Uri.parse("geo:0,0?q=${Uri.encode(location)}")
            val mapIntent = Intent(Intent.ACTION_VIEW, uri)
            mapIntent.setPackage("com.google.android.apps.maps")
            if (mapIntent.resolveActivity(packageManager) != null) {
                startActivity(mapIntent)
            } else {
                val browserUri = Uri.parse("https://maps.google.com/?q=${Uri.encode(location)}")
                startActivity(Intent(Intent.ACTION_VIEW, browserUri))
            }
        }

        // Guardar evento
        binding.btnSaveEvent.setOnClickListener {
            val name = binding.etEventName.text.toString().trim()
            val location = binding.etLocation.text.toString().trim()
            val date = binding.etDate.text.toString().trim()
            val time = binding.etTime.text.toString().trim()
            val description = binding.etDescription.text.toString().trim()

            if (name.isEmpty() || location.isEmpty() || date.isEmpty() || time.isEmpty()) {
                Toast.makeText(this, "Por favor llena los campos obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnSaveEvent.isEnabled = false

            val uid = auth.currentUser?.uid ?: return@setOnClickListener
            val event = hashMapOf(
                "name" to name,
                "location" to location,
                "date" to date,
                "time" to time,
                "description" to description,
                "createdBy" to uid,
                "guests" to guestList,
                "timestamp" to System.currentTimeMillis()
            )

            db.collection("events").add(event)
                .addOnSuccessListener { docRef ->
                    // Guardar invitados en subcolección
                    guestList.forEach { email ->
                        val invite = hashMapOf(
                            "email" to email,
                            "eventId" to docRef.id,
                            "eventName" to name,
                            "status" to "pending"
                        )
                        db.collection("invitations").add(invite)
                    }
                    Toast.makeText(this, "¡Evento creado con éxito!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    binding.btnSaveEvent.isEnabled = true
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}