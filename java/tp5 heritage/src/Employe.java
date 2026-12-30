public class Employe {
    private String nom;
    private int matricule;
    private double indiceSalarial;
    private static double valeurIndice = 1000.0; // même pour tous

    public Employe(String nom, int matricule, double indiceSalarial) {
        this.nom = nom;
        this.matricule = matricule;
        this.indiceSalarial = indiceSalarial;
    }

    public static void setValeurIndice(double nouvelleValeur) {
        valeurIndice = nouvelleValeur;
    }

    public double getSalaire() {
        return indiceSalarial * valeurIndice;
    }

    public String toString() {
        return "Employé: " + nom + " (Matricule: " + matricule + "), Salaire: " + getSalaire();
    }
}
 class Commercial extends Employe {
    private double ventes;          // ventes du mois
    private double tauxCommission;  // pourcentage de commission, ex: 0.05

    public Commercial(String nom, int matricule, double indice, double taux) {
        super(nom, matricule, indice);
        this.tauxCommission = taux;
        this.ventes = 0;
    }

    public void setVentes(double ventes) {
        this.ventes = ventes;
    }

    @Override
    public double getSalaire() {
        return super.getSalaire() + (ventes * tauxCommission);
    }

    @Override
    public String toString() {
        return super.toString() + " [Commercial - ventes: " + ventes + "]";
    }
}

