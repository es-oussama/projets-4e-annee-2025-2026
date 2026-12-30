package Metier;

import Metier.ClientMetierImpl;
import Metier.Client;

public class TestClientMetier {
    public static void main(String[] args) {
        ClientMetierImpl metier = new ClientMetierImpl();

        Client c = new Client(0, "Alice", "0622334455", "alice@mail.com");
        metier.add(c);

        System.out.println("Added client: " + c);
    }
}
