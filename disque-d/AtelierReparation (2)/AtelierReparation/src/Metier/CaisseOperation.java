package Metier;

import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaisseOperation {

    private Integer id;
    private LocalDate dateOperation;
    private String typeOperation;
    private Double montant;
    private String description;

    private Integer reparateurId; // ✅ required (you had getReparateurId)
}
