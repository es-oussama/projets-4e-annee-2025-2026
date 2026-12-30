package Metier;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Proprietaire {
    private int id;
    private String nom;
    private String login;
    private String motDePasse;
    private String telephone;
}
