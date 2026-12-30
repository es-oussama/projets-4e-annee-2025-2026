package dao;

import Metier.Reparateur;
import java.util.List;

public interface IReparateurCrudDao {
    Reparateur save(Reparateur r);
    Reparateur update(Reparateur r);
    boolean delete(int id);
    Reparateur findById(int id);
    List<Reparateur> findAll();
    List<Reparateur> searchByName(String keyword);
}
