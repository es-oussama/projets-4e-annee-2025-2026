
 public class LaDate {
    private int jour;
    private int mois;
    private int annee;

    public LaDate(int j, int m, int a) {
        this.jour = j;
        this.mois = m;
        this.annee = a;
    }

    public int getJour() { return jour; }
    public int getMois() { return mois; }
    public int getAnnee() { return annee; }

    public String toString() {
        return jour + "/" + mois + "/" + annee;
    }
}

class LaPersonne {
    protected LaDate naissance;
    protected String nom;

    public LaPersonne(String name, LaDate naiss) {
        this.nom = name;
        this.naissance = naiss;
    }

    public LaDate getNaissance() { return naissance; }
    public String getNom() { return nom; }

    public String toString() {
        return nom + " (" + naissance + ")";
    }
}
class PersonneAvecLieu extends LaPersonne {
    private String lieuNaissance;

    public PersonneAvecLieu(String name, LaDate naiss, String lieu) {
        super(name, naiss);
        this.lieuNaissance = lieu;
    }

    public String getLieuNaissance() {
        return lieuNaissance;
    }

    @Override
    public String toString() {
        return nom + " (" + naissance + "), né à " + lieuNaissance;
    }
}

