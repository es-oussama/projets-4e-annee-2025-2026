class PieceEnMouvement {
    private AvecTranslation objet;
    private double deplacementHorizontal;
    private double deplacementVertical;
    
    public PieceEnMouvement(AvecTranslation obj, double deplHor, double deplVer) {
        this.objet = obj;
        this.deplacementHorizontal = deplHor;
        this.deplacementVertical = deplVer;
    }
    
    public void top() {
        objet.translation(deplacementHorizontal, deplacementVertical);
    }
    
    public String getPosition() {
        return objet.getPosition();
    }
}