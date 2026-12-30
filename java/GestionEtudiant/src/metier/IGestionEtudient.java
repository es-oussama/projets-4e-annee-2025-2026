package metier;

import java.util.List;

import dao.Client;

public interface IGestionEtudient throws etud {
	public void ajouter(Client c);
	public void supprimer(int id);
	public Client rechercher(int id);
	public void modifier(int id,Client c);
	public List<Client>lister();
	
}
