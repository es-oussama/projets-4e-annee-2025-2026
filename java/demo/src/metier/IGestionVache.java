package metier;

import dao.Vache;

public interface IGestionVache {
public void AjouterVache(Vache v);
public void modifierVache(int mat);
public void supprimerVache(int mat);
public void rechercherVache(int mat);
public void listerVache();
public  double calculerPrixPot(int mat);
public double calculerprix();

}
