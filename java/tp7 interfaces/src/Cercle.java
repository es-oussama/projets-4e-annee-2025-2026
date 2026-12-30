class Cercle implements AvecSurface, AvecTranslation {
    protected Point centre;
    protected double rayon;
    
    public Cercle(Point ctr, double r) {
        centre = ctr;
        rayon = r;
    }
    
    public double surface() {
        return Math.PI * rayon * rayon;
    }
    
    public void translation(double deplHor, double deplVer) {
        centre.translation(deplHor, deplVer);
    }
    
    public String getPosition() {
        return String.format("Cercle - centre: %s, rayon: %.2f", 
                           centre.getPosition(), rayon);
    }
}