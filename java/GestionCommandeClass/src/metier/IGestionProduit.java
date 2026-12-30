package metier;

import dao.Produit;
import java.util.List;

public interface IGestionProduit {

    void ajouterProduit(Produit p);
    boolean supprimerProduit(int id);
    Produit rechercherProduit(int id);
    List<Produit> listerProduits();
    boolean mettreAJourStock(int id, double nouvelleQte);
}
