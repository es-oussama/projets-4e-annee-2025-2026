package dao;

import Metier.CaisseOperation;

import java.time.LocalDate;
import java.util.List;

public interface ICaisseDao {
    CaisseOperation save(CaisseOperation op);
    List<CaisseOperation> findBetween(LocalDate from, LocalDate to);
}
