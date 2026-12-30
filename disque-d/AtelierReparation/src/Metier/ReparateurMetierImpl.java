package Metier;

import dao.IReparateurCrudDao;
import dao.ReparateurCrudDaoImpl;

import java.util.List;

public class ReparateurMetierImpl {

    private IReparateurCrudDao dao = new ReparateurCrudDaoImpl();

    public Reparateur add(Reparateur r) {
        return dao.save(r);
    }

    public Reparateur update(Reparateur r) {
        return dao.update(r);
    }

    public boolean delete(int id) {
        return dao.delete(id);
    }

    public java.util.List<Reparateur> list() {
        return dao.findAll();
    }

    public java.util.List<Reparateur> search(String keyword) {
        return dao.searchByName(keyword);
    }
}
