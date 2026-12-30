public class TestePersonne {
    public static void main(String[] args) {
        Personne p1 = new Personne("Ali", "Ben", "123456789", "0600000000");
        Personne p2 = new Personne("Sara", "Ben", "987654321", "0611111111");

        p1.setTelephone("0700000000");

        // Affichage
        System.out.println(p1);
        System.out.println(p2);
        System.out.println("Ont-ils le même nom ? =>" + p1.memeNom(p2));

    }
}
