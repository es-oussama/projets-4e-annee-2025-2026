package Metier;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appareil {
    private int id;
    private String reference;
    private String type;
    private String marque;
    private String modele;
    private String description;
    private Integer clientId; // nullable
}
