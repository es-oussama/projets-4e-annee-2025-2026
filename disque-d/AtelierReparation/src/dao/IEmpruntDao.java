package dao;

import Metier.Emprunt;
import java.util.List;

public interface IEmpruntDao {
    Emprunt save(Emprunt e);
    Emprunt update(Emprunt e);
    boolean delete(int id);
    Emprunt findById(int id);
    List<Emprunt> findAll();
    List<Emprunt> findByEtat(String etat);
}
