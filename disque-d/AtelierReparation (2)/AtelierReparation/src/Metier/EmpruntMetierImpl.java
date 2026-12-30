package Metier;

import dao.EmpruntDaoImpl;
import dao.IEmpruntDao;
import dao.IReparationDao;
import dao.ReparationDaoImpl;

import java.time.LocalDate;
import java.util.List;

public class EmpruntMetierImpl {

    private IEmpruntDao dao = new EmpruntDaoImpl();
    private IReparationDao reparationDao = new ReparationDaoImpl();
    private CaisseMetierImpl caisse = new CaisseMetierImpl();

    // PRENDRE un emprunt => on enregistre une sortie (NEGATIF) dans la caisse
    public Emprunt emprunter(Emprunt e) {
        if (e == null) return null;

        ReparationDossier r = reparationDao.findById(e.getReparationId());
        if (r == null) return null;
        if ("TERMINEE".equals(r.getEtat())) return null;

        e.setEtat("EN_COURS");
        e.setDateEmprunt(LocalDate.now());
        e.setDateRetour(null);
        e.setEmpruntePar("Rep#" + r.getReparateurId()); // auto
        e.setReparateurId(r.getReparateurId()); // Track which reparateur made this loan

        e = dao.save(e);
        if (e == null) return null;

        // Caisse: sortie d'argent (emprunt pris) - negative amount
        caisse.ajouterOperation(
                CaisseOperation.builder()
                        .dateOperation(e.getDateEmprunt())
                        .typeOperation("EMPRUNT")
                        .montant(-e.getMontant())
                        .description("EMPRUNT rep#" + r.getReparateurId() + " emprunt#" + e.getId())
                        .reparateurId(r.getReparateurId())
                        .build()
        );

        return e;
    }

    // RENDRE => on ajoute une ENTREE (POSITIF) dans la caisse
    public Emprunt rendre(int id) {
        Emprunt e = dao.findById(id);
        if (e == null) return null;

        if ("RENDU".equals(e.getEtat())) return e;

        e.setEtat("RENDU");
        e.setDateRetour(LocalDate.now());
        e = dao.update(e);

        if (e != null) {
            // Caisse: entree d'argent (emprunt rendu) - positive amount
            Integer repId = e.getReparateurId();
            if (repId == null) {
                // Fallback if reparateur_id is not set
                ReparationDossier r = reparationDao.findById(e.getReparationId());
                if (r != null) repId = r.getReparateurId();
            }

            caisse.ajouterOperation(
                    CaisseOperation.builder()
                            .dateOperation(e.getDateRetour())
                            .typeOperation("REMBOURSEMENT")
                            .montant(e.getMontant())
                            .description("REMBOURSEMENT rep#" + repId + " emprunt#" + e.getId())
                            .reparateurId(repId)
                            .build()
            );
        }

        return e;
    }

    public List<Emprunt> list() {
        return dao.findAll();
    }

    public List<Emprunt> listParEtat(String etat) {
        return dao.findByEtat(etat);
    }

    public boolean supprimer(int id) {
        return dao.delete(id);
    }
}
