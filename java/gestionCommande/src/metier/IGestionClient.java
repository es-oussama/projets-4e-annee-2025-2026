package metier;
import dao.*;
import execption.ClientNotFoundException;
public interface IGestionClient {
	public void ajouterClient(Client c) ;
	public Client  rechercheClient(int id) ;
	public void supprimerClient(int id) throws ClientNotFoundException;
	public void modifierClient(int id,Client c) ;
	public void afficherClient() ;
	
	
}
