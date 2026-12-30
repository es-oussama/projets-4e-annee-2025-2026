package Metier;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Client {
    private Integer id;
    private String nom;
    private String telephone;
    private String adresse;
    private Integer reparateurId; // ✅ Track which reparateur added this client (null = global)

    @Override
    public String toString() {
        return nom;
    }
}
