package com.example.to_dolist;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
/**
 * Première Activity : écran d'authentification très simple.
 * - Récupère un nom d'utilisateur et un mot de passe
 * - Sauvegarde le username dans SharedPreferences
 * - Ouvre ToDoActivity
 */
public class MainActivity extends AppCompatActivity {
    private EditText etUsername, etPassword;
    private Button btnLogin;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
// Récupération des vues
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
// Gestion du clic sur "Se connecter"
        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
// Vérification de base : champs obligatoires
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this,
                        "Veuillez remplir tous les champs",
                        Toast.LENGTH_SHORT).show();
                return;
            }
// Sauvegarder le nom d'utilisateur dans SharedPreferences
            SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
            prefs.edit()
                    .putString("username", username)
                    .apply();
// Ouvrir l'écran de la ToDo List
            Intent i = new Intent(MainActivity.this, ToDoActivity.class);
            startActivity(i);
        });
    }
}