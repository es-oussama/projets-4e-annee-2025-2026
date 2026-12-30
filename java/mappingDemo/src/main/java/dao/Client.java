package dao;

import java.util.List;

import javax.persistence.Column;
import javax.persistence.DiscriminatorColumn;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.OneToMany;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@Entity
//@DiscriminatorValue(value= "ctl")
public class Client extends Personne{
	@Column(length = 150)
	private String addresse;
	@Column(length = 20)
	private String numTel;
	@OneToMany(mappedBy = "client")
	private List<Commande>commandes;
	

}
