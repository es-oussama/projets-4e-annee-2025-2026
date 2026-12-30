public class Personne {
    private String prenom;
    private String nom;
    private String numeroINSEE;
    private String telephone;

    public Personne(String prenom, String nom, String numeroINSEE, String telephone) {
        this.prenom = prenom;
        this.nom = nom;
        this.numeroINSEE = numeroINSEE;
        this.telephone = telephone;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getNom() {
        return nom;
    }

    public String getNumeroINSEE() {
        return numeroINSEE;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String nouveauTelephone) {
        this.telephone = nouveauTelephone;
    }
    public boolean memeNom(Personne autre) {
        return this.nom.equalsIgnoreCase(autre.nom);
    }


    public String toString() {
        return prenom + " " + nom + " | INSEE: " + numeroINSEE + " | Téléphone: " + telephone;
    }
}
