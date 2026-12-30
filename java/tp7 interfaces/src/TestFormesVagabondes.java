public class TestFormesVagabondes {
    public static void main(String[] args) {
        // Question 2 : Création de 4 objets PieceEnMouvement
        PieceEnMouvement[] pieces = new PieceEnMouvement[4];
        
        // Pièce 0 : Un Point qui se déplace de (1, 2) à chaque top
        pieces[0] = new PieceEnMouvement(new Point(0, 0), 1.0, 2.0);
        
        // Pièce 1 : Un Cercle qui se déplace de (0.5, -1) à chaque top
        pieces[1] = new PieceEnMouvement(new Cercle(new Point(5, 5), 3.0), 0.5, -1.0);
        
        // Pièce 2 : Un Rectangle qui se déplace de (-0.5, 0.5) à chaque top
        pieces[2] = new PieceEnMouvement(new Rectangle(new Point(10, 10), 4.0, 6.0), -0.5, 0.5);
        
        // Pièce 3 : Un Triangle qui se déplace de (2, 0) à chaque top
        pieces[3] = new PieceEnMouvement(
            new Triangle(new Point(0, 0), new Point(4, 0), new Point(2, 3)), 
            2.0, 0.0
        );
System.out.println("========== POSITION INITIALE ==========");
afficherPositions(pieces);

System.out.println("\n========== APRÈS TOP 1 ==========");
executerTop(pieces);
afficherPositions(pieces);

System.out.println("\n========== APRÈS TOP 2 ==========");
executerTop(pieces);
afficherPositions(pieces);

System.out.println("\n========== APRÈS TOP 3 ==========");
executerTop(pieces);
afficherPositions(pieces);
}

private static void executerTop(PieceEnMouvement[] pieces) {
for (PieceEnMouvement piece : pieces) {
    piece.top();
}
}

private static void afficherPositions(PieceEnMouvement[] pieces) {
for (int i = 0; i < pieces.length; i++) {
    System.out.println("Pièce " + i + ": " + pieces[i].getPosition());
}
}
}