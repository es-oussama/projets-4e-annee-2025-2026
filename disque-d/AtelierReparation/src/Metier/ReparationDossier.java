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
public class ReparationDossier {
    private int id;
    private int appareilId;
    private int clientId;
    private int reparateurId;
    private LocalDate dateDepot;
    private LocalDate dateRetrait;
    private String etat;
    private double cout;
    private String commentaire;
    private String codeSuivi;
}
