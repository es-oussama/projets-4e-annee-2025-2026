package com.example.to_dolist.adapter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sharedpreferences.R;
import com.example.sharedpreferences.database.ToDoDatabaseHelper;
import com.example.sharedpreferences.model.TodoTask;
import java.util.List;
/**
 * Adapter du RecyclerView pour afficher les TodoTask.
 */
public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.TodoViewHolder> {
    /**
     * Interface pour prévenir l'Activity que la liste a changé.
     */
    public interface OnTasksChangedListener {
        void onTasksChanged();
    }
    private List<TodoTask> tasks;
    private ToDoDatabaseHelper db;
    private OnTasksChangedListener listener;
    public TodoAdapter(List<TodoTask> tasks,
                       ToDoDatabaseHelper db,
                       OnTasksChangedListener listener) {
        this.tasks = tasks;
        this.db = db;
        this.listener = listener;
    }
    @NonNull
    @Override
    public TodoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
// Gonfler le layout item_todo.xml pour chaque ligne
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_todo, parent, false);
        return new TodoViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull TodoViewHolder holder, int position) {
// Récupérer la tâche correspondant à cette position
        TodoTask task = tasks.get(position);
// Remplir la description
        holder.textDescription.setText(task.description);
// Éviter les callbacks inutiles en retirant le listener temporairement
        holder.checkDone.setOnCheckedChangeListener(null);
        holder.checkDone.setChecked(task.isDone);
// Barrer le texte si la tâche est terminée
        if (task.isDone) {
            holder.textDescription.setPaintFlags(
                    holder.textDescription.getPaintFlags()
                            | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
            );
        } else {
            holder.textDescription.setPaintFlags(
                    holder.textDescription.getPaintFlags()
                            & (~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG)
            );
        }
// Quand on coche / décoche la tâche
        holder.checkDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
// Mise à jour dans SQLite
            db.updateTaskStatus(task.id, isChecked);
// Mise à jour dans l'objet
            task.isDone = isChecked;
// Mettre à jour le style visuel
            if (task.isDone) {
                holder.textDescription.setPaintFlags(
                        holder.textDescription.getPaintFlags()
                                | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                );
            } else {
                holder.textDescription.setPaintFlags(
                        holder.textDescription.getPaintFlags()
                                & (~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG)
                );
            }
// Prévenir l'Activity
            if (listener != null) listener.onTasksChanged();
        });
// Bouton poubelle : suppression
        holder.btnDelete.setOnClickListener(v -> {
            int adapterPosition = holder.getAdapterPosition();
            if (adapterPosition != RecyclerView.NO_POSITION) {
                TodoTask t = tasks.get(adapterPosition);
// Supprimer dans la BD
                db.deleteTask(t.id);
// Prévenir l'Activity pour recharger la liste
                if (listener != null) listener.onTasksChanged();
            }
        });
    }
    @Override
    public int getItemCount() {
        return tasks.size();
    }
    /**
     * ViewHolder = représente les vues d'une ligne.
     */
    static class TodoViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkDone;
        TextView textDescription;
        ImageButton btnDelete;
        public TodoViewHolder(@NonNull View itemView) {
            super(itemView);
            checkDone = itemView.findViewById(R.id.checkDone);
            textDescription = itemView.findViewById(R.id.textDescription);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}