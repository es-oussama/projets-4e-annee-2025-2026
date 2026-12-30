package Metier;

import dao.ClientDaoImpl;
import dao.IClientDao;

import java.util.List;

public class ClientMetierImpl {

    private IClientDao dao = new ClientDaoImpl();

    public Client add(Client c) {
        return dao.save(c);
    }

    public Client update(Client c) {
        return dao.update(c);
    }

    public boolean delete(int id) {
        return dao.delete(id);
    }

    public List<Client> list() {
        return dao.findAll();
    }

    public List<Client> listByReparateur(int reparateurId) {
        return dao.findByReparateurOrGlobal(reparateurId);
    }

    public List<Client> searchByName(String keyword) {
        return dao.searchByName(keyword);
    }

    public Client findById(int id) {
        return dao.findById(id);
    }
}
