package dao;

import java.time.LocalDate;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity

public class Commande {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int ref;
	private LocalDate date;
	@ManyToOne
	private Client client;
	@OneToMany(mappedBy = "commande",fetch = FetchType.LAZY)
	private List<LigneCommannde>LigneCommandes;
	
}
