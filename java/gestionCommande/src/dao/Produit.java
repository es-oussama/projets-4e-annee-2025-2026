package dao;

import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Produit {
    private int id;
    private String designation;
    private double prixUni;
    private double qteStock;
    private Set<LigneCommande> lignes;
}
