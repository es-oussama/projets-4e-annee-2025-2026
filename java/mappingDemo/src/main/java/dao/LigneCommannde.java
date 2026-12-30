package dao;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
@Builder
@Entity
public class LigneCommannde {
	@Id 
	@GeneratedValue(strategy = GenerationType.IDENTITY)
private int idLc;
private int qtecmd;
@ManyToOne
private Commande commande;


}
