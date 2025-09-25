package ru.startandroid.develop.user_profile

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ShowDataActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_show_data)

        val name = intent.getStringExtra("USER_NAME")
        val email = intent.getStringExtra("USER_EMAIL")

        val textView: TextView = findViewById(R.id.showDataTextView)
        textView.text = "ФИО: $name\nEmail: $email"
    }
}


