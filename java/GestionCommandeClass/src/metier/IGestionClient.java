package metier;

import dao.Client;
import exeption.ClientNotFoundException;

public interface IGestionClient {
   public void ajouterClient (Client c);
   public Client rechercherClient (int id);
   public void supprimerClient (int id)throws ClientNotFoundException;
   public void modifierClient (int id, Client c);
   public void afficherClient ();
}
