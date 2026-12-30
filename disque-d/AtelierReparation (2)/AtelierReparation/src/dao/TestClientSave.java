package dao;

import Metier.Client;

public class TestClientSave {
    public static void main(String[] args) {
        ClientDaoImpl dao = new ClientDaoImpl();

        Client c = Client.builder()
                .nom("Manar Yasser")
                .telephone("0612345678")
                .adresse("Yasser@example.com")
                .reparateurId(null)  // Global client
                .build();

        Client saved = dao.save(c);

        if (saved == null || saved.getId() == null || saved.getId() == 0) {
            System.out.println("Client save failed. Check DB connection and driver. Returned: " + saved);
        } else {
            System.out.println("Saved with ID: " + saved.getId());
        }
    }
}