package metier;

import java.util.Set;

import exception.ObjetNomRetrouver;
import exception.PrixNegativeEXecption;
import exception.QuantiteStockNegatifExeption;

public interface IGestionDao <T>{
	public void ajouter(T obj)throws QuantiteStockNegatifExeption ,PrixNegativeEXecption;
	public T rechercher(int id);
	public void supprimer(int id)throws ObjetNomRetrouver;
	public void modifier(int id,T obj);
	public Set<T> lister();
	
}
