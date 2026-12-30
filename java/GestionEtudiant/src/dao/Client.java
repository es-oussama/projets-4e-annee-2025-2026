package dao;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Client {
	private int id ;
	private String nom ;
	private String prenom ;
	private double age ;
	private double moyenneGeneral ; 
	private String ville;
}
