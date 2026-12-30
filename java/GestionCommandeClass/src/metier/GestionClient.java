package metier;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import dao.Client;
import exeption.ClientNotFoundException;

public class GestionClient implements IGestionClient {
	private Set<Client> clients;
	public GestionClient() {
		clients=new HashSet<>();
	}
	@Override
	public void ajouterClient(Client c) {
          if(c!=null)
        	  clients.add(c);
		
	}

	@Override
	public Client rechercherClient(int id) {
		Iterator<Client >  i=clients.iterator();
		while(i.hasNext()) {
			Client c=i.next();
			if(c.getId()==id)
				return c;
		}
		return null;
	}

	@Override
	public void supprimerClient(int id) throws ClientNotFoundException {
		Client c=rechercherClient(id);
		if(c!=null)
			clients.remove(c);
		else 
			throw new ClientNotFoundException("client introuvable");
		
		
	}

	@Override
	public void modifierClient(int id, Client c) {
		// TODO Auto-generated method stub
		
	}

	// Dans la classe GestionClient
	@Override
	public void afficherClient() {
	    if (clients.isEmpty()) {
	        System.out.println("Aucun client trouvé.");
	        return;
	    }
	    
	    System.out.println("=== LISTE DES CLIENTS ===");
	    for (Client client : clients) {
	        System.out.println("ID: " + client.getId() + 
	                          " | Nom: " + client.getNom() + 
	                          " | Prénom: " + client.getPrenom());
	        
	        // Afficher les commandes du client si elles existent
	        if (client.getCommandes() != null && !client.getCommandes().isEmpty()) {
	            System.out.println("  Commandes:");
	            for (Commande commande : client.getCommandes()) {
	                System.out.println("    - Commande ID: " + commande.getId() + 
	                                 " | Date: " + commande.getDate());
	            }
	        }
	        System.out.println("------------------------");
	    }
	}
	
     
}
