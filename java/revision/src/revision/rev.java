package revision;

import java.util.ArrayList;

public class rev {

    public static void main(String[] args) {

        // Création d'une ArrayList
        ArrayList<String> fruits = new ArrayList<>();

        // Ajout des éléments
        fruits.add("Pomme");
        fruits.add("Banane");
        fruits.add("Orange");

        // Affichage de toute la liste
        System.out.println("Liste des fruits : " + fruits);

        // Affichage d’un élément par index
        System.out.println("Fruit à l’index 1 : " + fruits.get(1));

        // Parcours de la liste
        System.out.println("Parcours avec for-each :");
        for (String fruit : fruits) {
            System.out.println(fruit);
        }

        // Taille de la liste
        System.out.println("Nombre de fruits : " + fruits.size());
    }
}
