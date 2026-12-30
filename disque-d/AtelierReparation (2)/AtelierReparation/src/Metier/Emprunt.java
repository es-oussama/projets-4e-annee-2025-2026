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
public class Emprunt {
    private int id;
    private int reparationId;
    private double montant;
    private String emprunteDe;
    private String empruntePar;
    private LocalDate dateEmprunt;
    private LocalDate dateRetour;
    private String etat; // EN_COURS, RENDU
    private Integer reparateurId; // ✅ Track which reparateur owns this loan
}
