class Vache {
    private String immatriculation; // identifiant unique
    private double poids;           // poids en kg
    private static double prixKilo = 10.0; // prix au kilo pour toutes les vaches

    // Constructeur
    public Vache(String immatriculation, double poids) {
        this.immatriculation = immatriculation;
        this.poids = poids;
    }

    // Méthode pour mettre à jour le poids
    public void setPoids(double nouveauPoids) {
        this.poids = nouveauPoids;
    }

    // Méthode pour calculer le prix de la vache
    public double prix() {
        return this.poids * prixKilo;
    }

    // Méthode statique pour mettre à jour le prix au kilo
    public static void setPrixKilo(double nouveauPrix) {
        prixKilo = nouveauPrix;
    }

    // Méthode pour afficher les informations de la vache
    public void afficher() {
        System.out.println("Vache " + immatriculation + " : poids=" + poids + " kg, prix=" + prix() + " €");
    }
}

