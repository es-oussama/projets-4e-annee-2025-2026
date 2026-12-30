package Metier;

import dao.AppareilDaoImpl;
import dao.IAppareilDao;

import java.util.List;

public class AppareilMetierImpl {

    private IAppareilDao dao = new AppareilDaoImpl();

    public Appareil add(Appareil a) {
        return dao.save(a);
    }

    public Appareil update(Appareil a) {
        return dao.update(a);
    }

    public boolean delete(int id) {
        return dao.delete(id);
    }

    public List<Appareil> list() {
        return dao.findAll();
    }

    public List<Appareil> search(String keyword) {
        return dao.search(keyword);
    }

    // REQUIRED for PDF
    public Appareil findById(int id) {
        return dao.findById(id);
    }
}
