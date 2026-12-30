package Metier;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appareil {

    private Integer id;
    private String reference;
    private String marque;
    private String modele;
    private String type;
    private String description; // ✅ required (you had getDescription & builder.description)
    private Integer clientId;

    @Override
    public String toString() {
        // ✅ dropdown shows only a clean label
        return marque + " " + modele;
    }
}
