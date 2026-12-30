import java.util.ArrayList;

public class Personnel {
    private ArrayList<Employe> listeEmployes;

    public Personnel() {
        listeEmployes = new ArrayList<>();
    }

    public void ajouter(Employe e) {
        listeEmployes.add(e);
    }

    public void retirer(Employe e) {
        listeEmployes.remove(e);
    }

    public double salaireTotal() {
        double total = 0;
        for (Employe e : listeEmployes) {
            total += e.getSalaire();
        }
        return total;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder("Liste du personnel:\n");
        for (Employe e : listeEmployes) {
            sb.append(e).append("\n");
        }
        return sb.toString();
    }
}
