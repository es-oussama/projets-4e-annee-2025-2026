public class TestFormes {
    public static void main(String[] args) {
        PieceMobile[] pieces = new PieceMobile[4];

        pieces[0] = new PieceMobile(new Point(0, 0), 1, 1);
        pieces[1] = new PieceMobile(new Cercle(new Point(2, 2), 1), 0.5, 0.5);
        pieces[2] = new PieceMobile(new Rectangle(new Point(1, 1), 2, 3), 1, 0);
        pieces[3] = new PieceMobile(new Triangle(new Point(0,0), new Point(1,0), new Point(0,1)), 0, 1);

        // Affichage de la position à 3 tops successifs
        for (int top = 1; top <= 3; top++) {
            System.out.println("Top " + top + " :");
            for (int i = 0; i < pieces.length; i++) {
                pieces[i].top();
                System.out.println("Piece " + i + " -> " + pieces[i].position());
            }
            System.out.println();
        }
    }
}
