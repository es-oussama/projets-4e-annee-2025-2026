package Metier;

import dao.IReparationDao;
import dao.ReparationDaoImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class ReparationMetierImpl {

    private IReparationDao dao = new ReparationDaoImpl();
    private CaisseMetierImpl caisse = new CaisseMetierImpl();

    // ================= OUVRIR =================
    public ReparationDossier ouvrir(ReparationDossier r) {
        r.setEtat("EN_COURS");
        r.setDateDepot(LocalDate.now());
        r.setCodeSuivi(UUID.randomUUID().toString()
                .substring(0, 8).toUpperCase());
        return dao.save(r);
    }

    // ================= CLOTURER =================
    public ReparationDossier cloturer(int id, double cout) {
        ReparationDossier r = dao.findById(id);
        if (r == null) return null;

        r.setEtat("TERMINEE");
        r.setCout(cout);
        r.setDateRetrait(LocalDate.now());
        r = dao.update(r);

        caisse.ajouterOperation(
                CaisseOperation.builder()
                        .dateOperation(r.getDateRetrait())
                        .typeOperation("REPARATION")
                        .montant(cout)
                        .description("REPARATION #" + r.getId()
                                + " rep#" + r.getReparateurId())
                        .build()
        );

        return r;
    }

    // ================= LIST =================
    public List<ReparationDossier> list() {
        return dao.findAll();
    }

    // ================= FIND BY ID =================
    public ReparationDossier findById(int id) {
        return dao.findById(id);
    }

    // ================= FIND BY CODE SUIVI =================
    public ReparationDossier findByCode(String code) {
        if (code == null || code.isBlank()) return null;
        return dao.findByCodeSuivi(code.trim());
    }
}
