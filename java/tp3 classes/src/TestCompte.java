public class TestCompte {
    public static void main(String[] args) {
        // Création de deux comptes
    	//Q2:
        //Compte c1 = new Compte();
       // Compte c2 = new Compte();

        // Opérations
       //c1.deposer(500);       
       // c2.deposer(1000);      
       // c2.retirer(10);        
       // c1.virerVers(75, c2);  // virement de 75€ du premier vers le second

       // Affichage des soldes
       // System.out.println("Compte 1 : " + c1.getSolde());
       // System.out.println("Compte 2 : " + c2.getSolde());
        
        
        //Q3:
        Compte[] comptes = new Compte[10];

        for (int i = 0; i < comptes.length; i++) {
            comptes[i] = new Compte();
            comptes[i].deposer(200 + (100 * i));
        }

        // Affichage des soldes
        for (int i = 0; i < comptes.length; i++) {
            System.out.println("Compte " + i + " : " + comptes[i].getSolde() + " €");
        }
    }
}
