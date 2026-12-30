package com.example.cycledevieactivity

import android.R
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private var etUsername: EditText? = null
    private var etPassword: EditText? = null
    private var btnLogin: Button? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etUsername = findViewById<EditText?>(R.id.etUsername)
        etPassword = findViewById<EditText?>(R.id.etPassword)
        btnLogin = findViewById<Button?>(R.id.btnLogin)

        btnLogin!!.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                val username = etUsername!!.getText().toString()
                val password = etPassword!!.getText().toString()

                val intent: Intent = Intent(this@MainActivity, DisplayActivity::class.java)
                intent.putExtra("username", username)
                intent.putExtra("password", password)
                startActivity(intent)
            }
        })
    }
}