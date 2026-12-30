public class PieceMobile {
    private AvecTranslation objet;
    private double deplHor, deplVer;

    public PieceMobile(AvecTranslation obj, double dh, double dv) {
        objet = obj;
        deplHor = dh;
        deplVer = dv;
    }

    public void top() {
        objet.translation(deplHor, deplVer);
    }

    public String position() {
        return objet.position();
    }
}
