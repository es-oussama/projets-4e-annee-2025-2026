package com.example.to_dolist.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;
import com.example.to_dolist.model.TodoTask;
import java.util.ArrayList;
import java.util.List;
/**
 * Classe responsable de la création et de la gestion de la base SQLite.
 * C’est ici qu’on crée la table, qu’on insère, lit, met à jour et supprime les tâches.
 */
public class ToDoDatabaseHelper extends SQLiteOpenHelper {
    // Nom du fichier SQLite dans /data/data/.../databases
    private static final String DATABASE_NAME = "todo.db";
    // Numéro de version : sert à déclencher onUpgrade() quand on change la BD
    private static final int DATABASE_VERSION = 1;
    // Nom de la table et noms des colonnes
    private static final String TABLE_TODO = "TodoTask";
    private static final String COL_ID = "id";
    private static final String COL_IS_DONE = "isDone";
    private static final String COL_DESCRIPTION = "description";
    /**
     * Constructeur : appelle SQLiteOpenHelper
     * @param context = activité qui utilise la base
     */
    public ToDoDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    /**
     * Méthode appelée UNE SEULE FOIS :
     * - lors de la première installation
     * - ou si la base est supprimée
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
// Requête SQL de création de table
        String createTable = "CREATE TABLE " + TABLE_TODO + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +  // id auto-incrémenté
                COL_IS_DONE + " INTEGER DEFAULT 0, " +
                COL_DESCRIPTION + " TEXT NOT NULL" +
                // 0 = non terminée
// description obligatoire
                ");";
        db.execSQL(createTable);  // Exécution de la requête SQL
    }
    /**
     * Appelée automatiquement SI (et seulement si) on change DATABASE_VERSION.
     * Pour un TP, on supprime et on recrée la table (simple mais efface les données).
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
// On supprime l’ancienne table
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TODO);
// On recrée la table en appelant onCreate()
        onCreate(db);
    }
// ============================================================
// 1) INSERTION D’UNE NOUVELLE TÂCHE
// ============================================================
    /**
     * insertTask :
     * Insère une nouvelle tâche dans SQLite.
     * @param description : texte de la tâche
     */
    public long insertTask(String description) {
// Mode écriture
        SQLiteDatabase db = this.getWritableDatabase();
// Contient les valeurs à insérer
        ContentValues values = new ContentValues();
        values.put(COL_DESCRIPTION, description);
        values.put(COL_IS_DONE, 0);  // une nouvelle tâche n'est jamais terminée
// db.insert() renvoie l'id de la nouvelle ligne
        return db.insert(TABLE_TODO, null, values);
    }
// ============================================================
// 2) LECTURE DE TOUTES LES TÂCHES
// ============================================================
    /**
     * getAllTasks :
     * Retourne toutes les tâches sous forme de List<TodoTask>.
     */
    public List<TodoTask> getAllTasks() {
        List<TodoTask> tasks = new ArrayList<>();
// Mode lecture
        SQLiteDatabase db = this.getReadableDatabase();
// Requête SELECT * avec tri décroissant (les nouvelles en haut)
        Cursor cursor = db.query(
                TABLE_TODO,
                null,
                // toutes les colonnes
                null, null,        // pas de WHERE
                null, null,        // pas de GROUP BY / HAVING
                COL_ID + " DESC"   // ORDER BY id DESC
        );

        // Vérifie que le curseur est valide
        if (cursor != null) {

            // moveToNext() = avancer ligne par ligne
            while (cursor.moveToNext()) {

                // Récupération du champ id
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));

                // Récupération du champ isDone (0/1)
                int isDoneInt = cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_DONE));

                // Récupération du champ description (String)
                String description =
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION));

                // Conversion INT → boolean
                boolean isDone = (isDoneInt == 1);

                // Transformer la ligne SQLite en objet Java
                TodoTask task = new TodoTask(id, isDone, description);

                // Ajouter l'objet dans la liste
                tasks.add(task);
            }

            // Toujours fermer le cursor après utilisation
            cursor.close();
        }

        // On retourne la liste complète des tâches
        return tasks;
    }


    // ============================================================
    // 3) MISE À JOUR DE LA CHECKBOX (STATUT)
    // ============================================================

    /**
     * updateTaskStatus :
     * Met à jour le statut (terminée / non terminée) d'une tâche.
     */
    public int updateTaskStatus(int id, boolean isDone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_IS_DONE, isDone ? 1 : 0); // boolean → 0/1
// UPDATE TodoTask SET isDone=? WHERE id=?
        return db.update(
                TABLE_TODO,
                values,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
    }
// ============================================================
// 4) SUPPRESSION D’UNE TÂCHE
// ============================================================
    /**
     * deleteTask :
     * Supprime une tâche à partir de son id.
     */
    public int deleteTask(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
// DELETE FROM TodoTask WHERE id=?
        return db.delete(
                TABLE_TODO,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
    }
}