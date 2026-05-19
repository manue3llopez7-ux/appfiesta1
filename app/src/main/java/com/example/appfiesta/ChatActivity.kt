package com.example.appfiesta

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appfiesta.databinding.ActivityChatBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private val messageList = mutableListOf<Message>()
    private lateinit var chatAdapter: ChatAdapter
    private var eventId: String = ""
    private var eventName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        eventId = intent.getStringExtra("eventId") ?: ""
        eventName = intent.getStringExtra("eventName") ?: "Chat"
        binding.tvChatTitle.text = "Chat: $eventName"

        binding.btnBackChat.setOnClickListener { finish() }

        chatAdapter = ChatAdapter(messageList)
        binding.rvMessages.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        binding.rvMessages.adapter = chatAdapter

        listenMessages()

        binding.btnSendMessage.setOnClickListener {
            val text = binding.etMessage.text.toString().trim()
            if (text.isEmpty()) return@setOnClickListener
            sendMessage(text)
        }
    }

    private fun listenMessages() {
        db.collection("events").document(eventId)
            .collection("chat")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    messageList.clear()
                    for (doc in snapshot.documents) {
                        val msg = Message(
                            id = doc.id,
                            text = doc.getString("text") ?: "",
                            sender = doc.getString("sender") ?: "",
                            timestamp = doc.getLong("timestamp") ?: 0L
                        )
                        messageList.add(msg)
                    }
                    chatAdapter.notifyDataSetChanged()
                    if (messageList.isNotEmpty()) {
                        binding.rvMessages.scrollToPosition(messageList.size - 1)
                    }
                }
            }
    }

    private fun sendMessage(text: String) {
        val sender = auth.currentUser?.email ?: "Anónimo"
        val message = hashMapOf(
            "text" to text,
            "sender" to sender,
            "timestamp" to System.currentTimeMillis()
        )
        db.collection("events").document(eventId)
            .collection("chat").add(message)
            .addOnSuccessListener {
                binding.etMessage.text.clear()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al enviar", Toast.LENGTH_SHORT).show()
            }
    }
}