package metier;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import dao.Client;
import exception.EtudiantNotFound;

public class GestionMetier implements IGestionEtudient{
	private List<Client>ListeClient;
	public GestionMetier() {
		ListeClient=new ArrayList<>();
	}
	@Override
	public void ajouter(Client c) {
		// TODO Auto-generated method stub

	}w

	@Override
	public void supprimer(int id) {
		// TODO Auto-generated method stub

	}

	@Override
	public Client rechercher(int id) throws EtudiantNotFound{
		Optional<Client>er=ListeClient.stream()
									  .filter(x->x.getId()==id)	
									  .findFirst();
		if(er.isPresent())
			return er.get();
		else
			throw new EtudiantNotFound("etudiant introuvable");
	}

	@Override
	public void modifier(int id, Client c) {
		// TODO Auto-generated method stub

	}

	@Override
	public List<Client> lister() {

		return null;
	}


}
