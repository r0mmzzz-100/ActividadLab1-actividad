package com.example.smartreply

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.smartreply.databinding.ActivityMainBinding
import com.google.mlkit.nl.smartreply.SmartReply
import com.google.mlkit.nl.smartreply.SmartReplySuggestionResult
import com.google.mlkit.nl.smartreply.TextMessage

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var conversation = ArrayList<TextMessage>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.sendButton.setOnClickListener {
            addMesage(binding.messageText.text.toString())
        }

        binding.hintsButton.setOnClickListener {
            getHints()
        }

        binding.clearButton.setOnClickListener {
            conversation = ArrayList()
            binding.hint0Button.visibility = View.GONE
            binding.hint1Button.visibility = View.GONE
            binding.hint2Button.visibility = View.GONE
            binding.messageText.setText("")
            binding.errorText.text = ""
        }

        binding.hint0Button.setOnClickListener {
            addMesage(binding.hint0Button.text.toString())
        }

        binding.hint1Button.setOnClickListener {
            addMesage(binding.hint1Button.text.toString())
        }

        binding.hint2Button.setOnClickListener {
            addMesage(binding.hint2Button.text.toString())
        }
    }

    private fun addMesage(text: String) {
        if (text.isNotEmpty()) {
            val message = if (binding.rbYo.isChecked) {
                // Mensaje enviado por mí (usuario local)
                TextMessage.createForLocalUser(
                    text,
                    System.currentTimeMillis()
                )
            } else {
                // Mensaje enviado por un tercero (la otra persona)
                TextMessage.createForRemoteUser(
                    text,
                    System.currentTimeMillis(),
                    "Otro"
                )
            }
            conversation.add(message)
            binding.messageText.setText("")
        }
    }

    private fun getHints() {
        val smartReply = SmartReply.getClient()

        smartReply.suggestReplies(conversation)
            .addOnSuccessListener { result ->
                if (result.status == SmartReplySuggestionResult.STATUS_NOT_SUPPORTED_LANGUAGE) {
                    Toast.makeText(
                        applicationContext,
                        "Lenguaje no soportado",
                        Toast.LENGTH_SHORT
                    ).show()
                } else if (result.status == SmartReplySuggestionResult.STATUS_SUCCESS) {
                    binding.hint0Button.text = result.suggestions[0].text
                    binding.hint1Button.text = result.suggestions[1].text
                    binding.hint2Button.text = result.suggestions[2].text

                    binding.hint0Button.visibility = View.VISIBLE
                    binding.hint1Button.visibility = View.VISIBLE
                    binding.hint2Button.visibility = View.VISIBLE
                }
            }
            .addOnFailureListener { exception ->
                binding.errorText.text = exception.toString()
            }
    }
}