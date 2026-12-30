package dao;

import Metier.ReparationDossier;
import java.util.List;

public interface IReparationDao {
    ReparationDossier save(ReparationDossier r);
    ReparationDossier update(ReparationDossier r);
    boolean delete(int id);
    ReparationDossier findById(int id);
    List<ReparationDossier> findAll();
    List<ReparationDossier> findByEtat(String etat);
    List<ReparationDossier> findByReparateur(int reparateurId);
    List<ReparationDossier> findByCodeSuivi(String codeSuivi);
}
