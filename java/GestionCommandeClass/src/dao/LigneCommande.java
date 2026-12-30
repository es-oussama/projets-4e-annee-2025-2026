package dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LigneCommande {
	private int id;
	private double quantiteCommande;
	private Commande commande;
	private Produit produit;

}
