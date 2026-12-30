package dao;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LigneCommande {
	private int id;
	private double qteCmd;
	private Commande commande;
	private Produit produit;
}
