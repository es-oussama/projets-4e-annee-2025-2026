class Rectangle implements AvecSurface, AvecTranslation {
    protected Point basGauche;
    protected double dimHor, dimVer;
    
    public Rectangle(Point bg, double dh, double dv) {
        basGauche = bg;
        dimHor = dh;
        dimVer = dv;
    }
    
    public double surface() {
        return dimHor * dimVer;
    }
    
    public void translation(double deplHor, double deplVer) {
        basGauche.translation(deplHor, deplVer);
    }
    
    public String getPosition() {
        return String.format("Rectangle - coin bas-gauche: %s, dim: %.2fx%.2f", 
                           basGauche.getPosition(), dimHor, dimVer);
    }
}