package dao;

import java.time.LocalDate;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Commande {
	private int id;
	private LocalDate date;
	private Client client ;
	private Set<LigneCommande>Commande;
}
