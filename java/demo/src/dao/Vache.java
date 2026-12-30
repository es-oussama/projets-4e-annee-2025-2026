package dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Vache {
	private int immatruculaton;
	private double poids;       
	@Setter
	@Getter
	private static double prixKilo = 90;
	
}