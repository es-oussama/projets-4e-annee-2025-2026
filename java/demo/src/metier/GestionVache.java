package metier;

import java.util.ArrayList;
import java.util.List;

import dao.Vache;

public class GestionVache implements IGestionVache{
	private List<Vache> troupeaux=null;
	public GestionVache() {
		troupeaux=new ArrayList<>();
	}
	@Override
	public void AjouterVache(Vache v) {
		if (v!=null) {
			troupeaux.add(v);
			}
	}

	@Override
	public void modifierVache(int mat,Vache v) {
		Vache vr =rechercherVache(mat);
		if(vr!=null) {
			int pos=troupeaux.indexOf(vr);		
			troupeaux.set(pos,v);
		}
		else System.out.println("Vache n existe pas");
	}

	@Override
	public void supprimerVache(int mat) {
		Vache vr =rechercherVache(mat);
		if(vr!=null) {
			troupeaux.remove(vr);		
		}
		else System.out.println("Vache n existe pas");	}

	@Override
	public Vache rechercherVache(int mat) {
			for (Vache v:troupeaux) {
				if(v.getImmatruculaton()==mat)
					return v;
			}
			return null;
	}

	@Override
	public void listerVache() {
		for (Vache v: troupeaux)
			System.out.println(v);
	}

	@Override
	public double calculerPrixPot(int mat) {
		Vache v= rechercherVache(mat);
		double somme =0;
		if(v!=null) {
			somme = v.getPoids()*Vache.getPrixKilo();	
			}

return somme;
	}

	@Override

	
	public double calculerPrix() {
	    double somme = 0;
	    for (Vache v : troupeaux) {
	        somme = somme + calculerPot(v.getLitresLait());
	    }
	    return somme;
	}

}
