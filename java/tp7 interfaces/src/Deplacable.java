public class Deplacable {
    private AvecTranslation obj;
    private double deplHor, deplVer;

    public Deplacable(AvecTranslation o, double dh, double dv){
        obj = o;
        deplHor = dh;
        deplVer = dv;
    }

    public void top(){
        obj.translation(deplHor, deplVer);
    }

    public void afficherPosition(){
        System.out.println(obj.position());
    }
}
