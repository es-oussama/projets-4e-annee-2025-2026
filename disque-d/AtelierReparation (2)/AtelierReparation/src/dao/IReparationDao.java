package dao;

import Metier.ReparationDossier;

import java.util.List;

public interface IReparationDao {
    ReparationDossier save(ReparationDossier r);
    ReparationDossier update(ReparationDossier r);
    boolean delete(int id);

    ReparationDossier findById(int id);
    ReparationDossier findByCodeSuivi(String code);

    List<ReparationDossier> findAll();
    List<ReparationDossier> findByEtat(String etat);       // ✅ required by your impl
    List<ReparationDossier> findByReparateur(int repId);   // ✅ required by your impl
}
	