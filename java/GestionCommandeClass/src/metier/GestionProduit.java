package metier;

import dao.Produit;
import exeption.StockOutException;

import java.util.ArrayList;
import java.util.List;

public class GestionProduit implements IGestionProduit {

    private List<Produit> produits = new ArrayList<>();

    @Override
    public void ajouterProduit(Produit p) {
        produits.add(p);
    }

    @Override
    public boolean supprimerProduit(int id) {
        return produits.removeIf(p -> p.getId() == id);
    }

    @Override
    public Produit rechercherProduit(int id) {
        return produits.stream()
                       .filter(p -> p.getId() == id)
                       .findFirst()
                       .orElse(null);
    }

    @Override
    public List<Produit> listerProduits() {
        return produits;
    }

    public void retirerStock(Produit p, double qte) throws StockOutException {
        if (p.getQteStock() < qte) {
            throw new StockOutException("Stock insuffisant pour le produit " + p.getDesignation());
        }
        p.setQteStock(p.getQteStock() - qte);
    }


    @Override
    public boolean mettreAJourStock(int id, double nouvelleQte) {
        Produit p = rechercherProduit(id);
        if (p != null) {
            p.setQteStock(nouvelleQte);
            return true;
        }
        return false;
    }
}
