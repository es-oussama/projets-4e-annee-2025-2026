package dao;

import Metier.Client;
import java.util.List;

public interface IClientDao {
    Client save(Client c);
    Client update(Client c);
    boolean delete(int id);
    Client findById(int id);
    List<Client> findAll();
    List<Client> searchByName(String keyword);
    List<Client> findByReparateur(int reparateurId);
    List<Client> findByReparateurOrGlobal(int reparateurId);
}
