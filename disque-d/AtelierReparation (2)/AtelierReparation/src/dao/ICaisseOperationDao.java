package dao;

import Metier.CaisseOperation;

import java.time.LocalDate;
import java.util.List;

public interface ICaisseOperationDao {
    CaisseOperation save(CaisseOperation c);
    List<CaisseOperation> findAll();
    List<CaisseOperation> findBetweenDates(LocalDate from, LocalDate to);
}
