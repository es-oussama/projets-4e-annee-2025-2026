package dao;

import Metier.Appareil;
import java.util.List;

public interface IAppareilDao {
    Appareil save(Appareil a);
    Appareil update(Appareil a);
    boolean delete(int id);
    Appareil findById(int id);
    List<Appareil> findAll();
    List<Appareil> search(String keyword);
}
