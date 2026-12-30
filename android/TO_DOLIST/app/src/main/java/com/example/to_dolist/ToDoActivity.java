package com.example.to_dolist;
import android.content.to_dolist;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.to_dolist.adapter.TodoAdapter;
import com.example.to_dolist.database.ToDoDatabaseHelper;
import com.example.to_dolist.model.TodoTask;
import java.util.List;
/**
 * Deuxième écran : gestion de la ToDo List.
 * - Affiche le nom de l'utilisateur
 * - Permet d'ajouter, cocher, supprimer des tâches
 */
public class ToDoActivity extends AppCompatActivity {
    private ToDoDatabaseHelper db;
    private TodoAdapter adapter;
    private List<TodoTask> tasks;
    private RecyclerView recycler;
    private EditText editTask;
    private Button btnAdd;
    private TextView textUser;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_todo);
// Récupération des vues
        textUser = findViewById(R.id.textUser);
        editTask = findViewById(R.id.editTask);
        btnAdd = findViewById(R.id.btnAdd);
        recycler = findViewById(R.id.recyclerTasks);
// Récupérer le username depuis SharedPreferences
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String username = prefs.getString("username", "Utilisateur");
        textUser.setText("Bienvenue, " + username + " !");
// Initialiser la base de données
        db = new ToDoDatabaseHelper(this);
// Charger la liste initiale des tâches
        tasks = db.getAllTasks();
// Créer l'adapter avec un listener qui appelle reloadTasks()
        adapter = new TodoAdapter(tasks, db, () -> reloadTasks());
// Configurer le RecyclerView
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);
// Bouton "Ajouter" : insert + reload
        btnAdd.setOnClickListener(v -> {
            String txt = editTask.getText().toString().trim();
            if (txt.isEmpty()) {
                return;
            }
// Insérer dans SQLite
            db.insertTask(txt);
// Recharger la liste
            reloadTasks();
// Vider le champ
            editTask.setText("");
        });
    }
    /**
     * Recharge la liste des tâches depuis SQLite et rafraîchit l'affichage.
     * Méthode utilitaire appelée :
     * - après ajout
     * - après suppression
     * - après mise à jour (checkbox)
     */
    private void reloadTasks() {
        tasks.clear();
        tasks.addAll(db.getAllTasks());
        adapter.notifyDataSetChanged();
    }
}