public class TestPersonne {
    public static void main(String[] args) {
        LaDate d1 = new LaDate(5, 6, 2000);
        LaPersonne p1 = new LaPersonne("Ali", d1);
        PersonneAvecLieu p2 = new PersonneAvecLieu("Sara", new LaDate(10, 3, 1999), "Rabat");

        System.out.println(p1);
        System.out.println(p2);
    }
}
