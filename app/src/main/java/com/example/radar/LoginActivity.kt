package com.example.radar

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val registrarse: TextView = findViewById(R.id.registrate)

        registrarse.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

        val recuperar: TextView = findViewById(R.id.recuperar)

        recuperar.setOnClickListener {
            val intent = Intent(this, RecuperationActivity::class.java)
            startActivity(intent)
        }
    }
}