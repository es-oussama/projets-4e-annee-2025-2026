package metier;

import dao.Commande;

import java.util.List;

public interface IGestionCommande {
	void ajouterCommande(Commande c);
	boolean supprimerCommande(int id);
	Commande rechercherCommande(int id);
	List<Commande> listerCommandes();
}
