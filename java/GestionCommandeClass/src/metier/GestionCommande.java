package metier;

import dao.Commande;

import java.util.ArrayList;
import java.util.List;

public class GestionCommande implements IGestionCommande {

    private List<Commande> commandes = new ArrayList<>();

    @Override
    public void ajouterCommande(Commande c) {
        commandes.add(c);
    }

    @Override
    public boolean supprimerCommande(int id) {
        return commandes.removeIf(c -> c.getId() == id);
    }

    @Override
    public Commande rechercherCommande(int id) {
        return commandes.stream()
                        .filter(c -> c.getId() == id)
                        .findFirst()
                        .orElse(null);
    }

    @Override
    public List<Commande> listerCommandes() {
        return commandes;
    }
}
