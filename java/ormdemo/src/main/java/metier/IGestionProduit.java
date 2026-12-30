package metier;

import java.util.List;

import dao.Produit;
import exception.ProductNotFoundException;

public interface IGestionProduit {
	public void ajouterProduit(Produit p);
	public Produit rechercherProduit(int id) throws  ProductNotFoundException;
	public void supprimerProduit(int id);
	public void modifierProduit(Produit id);
	public List<Produit> listerProduits();
	
	

}
