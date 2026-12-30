package metier;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import dao.Client;
import execption.ClientNotFoundException;

public class GestionClient implements IGestionClient {
	private Set<Client> clients;
	public GestionClient() {
		clients =new HashSet<>();
	}	
	@Override
	public void ajouterClient(Client c) {
		if (c!=null) {
			clients.add(c);	}

	}

	@Override
	public Client rechercheClient(int id) {
		Iterator<Client> i= clients.iterator();
		while(i.hasNext()) {
			Client c=i.next();
			if(c.getId()==id)
				return c;
		}
		return null;
	}

	@Override
	public void supprimerClient(int id)throws ClientNotFoundException{
		Client c = rechercheClient(id);
		if (c!=null)
			clients.remove(c);
		else 
			throw new ClientNotFoundException("Client Introuvable!!!!!!!!!!")

	}

	@Override
	public void modifierClient(int id, Client c) {
		// TODO Auto-generated method stub

	}

	@Override
	public void afficherClient() {
		// TODO Auto-generated method stub

	}

}
