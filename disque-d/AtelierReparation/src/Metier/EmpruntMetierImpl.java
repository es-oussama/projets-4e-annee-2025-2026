package Metier;

import dao.EmpruntDaoImpl;
import dao.IEmpruntDao;

import java.time.LocalDate;
import java.util.List;

public class EmpruntMetierImpl {

    private IEmpruntDao dao = new EmpruntDaoImpl();
    private CaisseMetierImpl caisse = new CaisseMetierImpl();

    // Quand on prend un emprunt
    public Emprunt emprunter(Emprunt e) {
        e.setEtat("EN_COURS");
        e.setDateEmprunt(LocalDate.now());
        e.setDateRetour(null);

        e = dao.save(e);

        int repId = extractRepId(e.getEmpruntePar());

        CaisseOperation op = CaisseOperation.builder()
                .dateOperation(e.getDateEmprunt())
                .typeOperation("EMPRUNT")
                .montant(-e.getMontant()) // argent qui SORT
                .description("EMPRUNT rep#" + repId)
                .build();

        caisse.ajouterOperation(op);

        return e;
    }

    // Quand on rend l'emprunt
    public Emprunt rembourser(int id) {
        Emprunt e = dao.findById(id);
        if (e == null) return null;

        e.setEtat("RENDU");
        e.setDateRetour(LocalDate.now());
        e = dao.update(e);

        int repId = extractRepId(e.getEmpruntePar());

        CaisseOperation op = CaisseOperation.builder()
                .dateOperation(e.getDateRetour())
                .typeOperation("REMBOURSEMENT")
                .montant(e.getMontant()) // argent qui ENTRE
                .description("REMBOURSEMENT rep#" + repId)
                .build();

        caisse.ajouterOperation(op);

        return e;
    }

    // extrait l'ID réparateur depuis "Rep#3"
    private int extractRepId(String empruntePar) {
        if (empruntePar == null) return 0;
        int idx = empruntePar.indexOf('#');
        if (idx >= 0 && idx < empruntePar.length() - 1) {
            try {
                return Integer.parseInt(empruntePar.substring(idx + 1).trim());
            } catch (NumberFormatException ignored) {}
        }
        return 0;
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
