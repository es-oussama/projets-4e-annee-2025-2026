package Metier;

import Metier.ClientMetierImpl;
import Metier.Client;

public class TestClientMetier {
    public static void main(String[] args) {
        ClientMetierImpl metier = new ClientMetierImpl();

        Client c = Client.builder()
                .nom("Alice")
                .telephone("0622334455")
                .adresse("alice@mail.com")
                .reparateurId(null)  // Global client
                .build();
        
        metier.add(c);

        System.out.println("Added client: " + c);
    }
}
