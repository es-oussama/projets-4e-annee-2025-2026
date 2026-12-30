public class MainVache {
    public static void main(String[] args) {
        // Création de trois vaches
        Vache v1 = new Vache("B001", 500);
        Vache v2 = new Vache("B002", 600);
        Vache v3 = new Vache("B003", 550);

        // Affichage individuel
        v1.afficher();
        v2.afficher();
        v3.afficher();

        // Calcul du prix total du troupeau
        double prixTotal = v1.prix() + v2.prix() + v3.prix();
        System.out.println("Prix total du troupeau : " + prixTotal + " €");
    }
}
