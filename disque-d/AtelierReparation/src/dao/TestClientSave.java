package dao;

import Metier.Client;

public class TestClientSave {
    public static void main(String[] args) {
        ClientDaoImpl dao = new ClientDaoImpl();

        Client c = new Client(0, "Manar Yasser", "0612345678", "Yasser@example.com");

        dao.save(c);

        System.out.println("Saved with ID: " + c.getId());
    }
}
