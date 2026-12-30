package Metier;

import dao.CaisseDaoImpl;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;

public class CaisseMetierImpl {

    private CaisseDaoImpl dao = new CaisseDaoImpl();

    public void ajouterOperation(CaisseOperation op) {
        dao.save(op);
    }

    // ===== PROPRIETAIRE =====
    public List<CaisseOperation> list(LocalDate from, LocalDate to) {
        return dao.findBetween(from, to);
    }

    // ===== REPARATEUR =====
    public List<CaisseOperation> listByReparateur(
            int reparateurId,
            LocalDate from,
            LocalDate to
    ) {
        return dao.findByReparateurBetween(reparateurId, from, to);
    }

    // ===== TOTAL =====
    public double calculerTotal(List<CaisseOperation> list) {
        return list.stream()
                .mapToDouble(CaisseOperation::getMontant)
                .sum();
    }

    // ===== HELPERS =====
    public LocalDate startOfWeek() {
        return LocalDate.now()
                .with(WeekFields.of(Locale.getDefault()).dayOfWeek(), 1);
    }

    public LocalDate startOfMonth() {
        return LocalDate.now().withDayOfMonth(1);
    }

    public LocalDate startOfYear() {
        return LocalDate.now().withDayOfYear(1);
    }
}
