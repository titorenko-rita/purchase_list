package ru.startandroid.develop.user_profile

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val textViewName = findViewById<TextView>(R.id.textViewName)
        val textViewEmail = findViewById<TextView>(R.id.textViewEmail)
        val buttonBack = findViewById<Button>(R.id.buttonBack)

        val name = intent.getStringExtra("name")
        val email = intent.getStringExtra("email")

        textViewName.text = "Имя: $name"
        textViewEmail.text = "Email: $email"

        buttonBack.setOnClickListener {
            finish()
        }
    }
}
