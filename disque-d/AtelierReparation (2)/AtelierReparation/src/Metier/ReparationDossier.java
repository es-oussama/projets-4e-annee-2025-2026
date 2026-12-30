package Metier;

import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReparationDossier {

    private Integer id;
    private Integer appareilId;
    private Integer clientId;
    private Integer reparateurId;

    private LocalDate dateDepot;
    private LocalDate dateRetrait;

    private String etat;
    private Double cout;

    private String commentaire; // ✅ required (you had getCommentaire)
    private String codeSuivi;
}
