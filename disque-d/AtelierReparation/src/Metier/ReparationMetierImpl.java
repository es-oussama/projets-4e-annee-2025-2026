package Metier;

import dao.IReparationDao;
import dao.ReparationDaoImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class ReparationMetierImpl {

    private IReparationDao dao = new ReparationDaoImpl();
    private CaisseMetierImpl caisse = new CaisseMetierImpl();

    // Ouvrir un dossier : date dépôt now, état EN_COURS, code suivi généré
    public ReparationDossier ouvrir(ReparationDossier r) {
        r.setEtat("EN_COURS");
        r.setDateDepot(LocalDate.now());
        r.setDateRetrait(null);

        if (r.getCodeSuivi() == null || r.getCodeSuivi().isEmpty()) {
            r.setCodeSuivi("RP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }

        return dao.save(r);
    }

    // Clôturer : date retrait now, coût, état TERMINEE + entrée en caisse
    public ReparationDossier cloturer(int id, double cout) {
        ReparationDossier r = dao.findById(id);
        if (r == null) return null;

        r.setEtat("TERMINEE");
        r.setCout(cout);
        r.setDateRetrait(LocalDate.now());
        r = dao.update(r);

        CaisseOperation op = CaisseOperation.builder()
                .dateOperation(r.getDateRetrait())
                .typeOperation("REPARATION")
                .montant(r.getCout())                    // argent qui ENTRE
                .description("REPARATION rep#" + r.getReparateurId())
                .build();

        caisse.ajouterOperation(op);

        return r;
    }

    // Annuler : juste changer l'état
    public ReparationDossier annuler(int id) {
        ReparationDossier r = dao.findById(id);
        if (r == null) return null;
        r.setEtat("ANNULEE");
        return dao.update(r);
    }

    public List<ReparationDossier> list() {
        return dao.findAll();
    }

    public List<ReparationDossier> listParEtat(String etat) {
        return dao.findByEtat(etat);
    }

    // Pour réparateur (Mes réparations)
    public List<ReparationDossier> listByReparateur(int reparateurId) {
        return dao.findByReparateur(reparateurId);
    }

    public ReparationDossier findByCode(String code) {
        List<ReparationDossier> list = dao.findByCodeSuivi(code);
        return list.isEmpty() ? null : list.get(0);
    }
}
