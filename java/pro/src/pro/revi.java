package pro;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;
public class revi {

    public static void main(String[] args) {
    		//List:Permet les doublons, accès par index
    	   ArrayList<String> fruits = new ArrayList<>();
           fruits.add("Pomme");
           fruits.add("Banane");
           fruits.add("Pomme"); // Doublon autorisé
           System.out.println(fruits); // [Pomme, Banane, Pomme]
           System.out.println(fruits.get(1)); // Banane
           
           //------------------------------------------------
           //set:Pas de doublons
           HashSet<String> villes = new HashSet<>();
           villes.add("Paris");
           villes.add("Lyon");
           villes.add("Paris"); // Doublon ignoré
           System.out.println(villes); // [Paris, Lyon] (ordre non garanti)
           //------------------------------------
           HashMap<Integer, String> map = new HashMap<>();
           map.put(1, "Alice");
           map.put(2, "Bob");
           map.put(3, "Charlie");
           System.out.println(map.get(2)); // Bob
           System.out.println(map); // Bob
       }
}
