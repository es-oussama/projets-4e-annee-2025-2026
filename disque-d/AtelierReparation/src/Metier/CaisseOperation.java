package Metier;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaisseOperation {
    private int id;
    private LocalDate dateOperation;
    private String typeOperation; // REPARATION, EMPRUNT, REMBOURSEMENT, AUTRE
    private double montant;
    private String description;
}
