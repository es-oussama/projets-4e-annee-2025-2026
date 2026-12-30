package Metier;

import dao.CaisseOperationDaoImpl;
import dao.ICaisseOperationDao;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class CaisseMetierImpl {

    private ICaisseOperationDao dao = new CaisseOperationDaoImpl();

    public CaisseOperation ajouterOperation(CaisseOperation c) {
        if (c.getDateOperation() == null) {
            c.setDateOperation(LocalDate.now());
        }
        return dao.save(c);
    }

    public List<CaisseOperation> list() {
        return dao.findAll();
    }

    public List<CaisseOperation> listEntre(LocalDate from, LocalDate to) {
        return dao.findBetweenDates(from, to);
    }

    // Pour filtrer par réparateur côté propriétaire
    public List<CaisseOperation> listParReparateur(int repId) {
        String token = "rep#" + repId;
        return dao.findAll().stream()
                .filter(op -> op.getDescription() != null && op.getDescription().contains(token))
                .collect(Collectors.toList());
    }

    // Total sur une liste d'opérations (les emprunts sont déjà en négatif)
    public double total(List<CaisseOperation> ops) {
        return ops.stream().mapToDouble(CaisseOperation::getMontant).sum();
    }
}
