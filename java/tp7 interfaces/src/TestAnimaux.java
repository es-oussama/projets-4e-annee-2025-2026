public class TestAnimaux {
    public static void main(String[] args) {
        Criant[] animaux = new Criant[3];
        animaux[0] = new Chat();
        animaux[1] = new Chien();
        animaux[2] = new Chat();

        for(Criant a : animaux) {
            a.crier(); // Appelle la méthode crier de chaque animal
        }
    }
}