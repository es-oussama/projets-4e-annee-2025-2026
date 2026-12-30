package dao;

import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Produit {
	private int id;
	private String designation;
	private double prixUnit;
	private double qteStock;
	private Set<LigneCommande> ligneCommandes;
}
