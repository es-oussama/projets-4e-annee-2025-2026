package pro;

import javax.swing.*;
import java.awt.event.*;

public class TestSwing {
    public static void main(String[] args) {

        JFrame f = new JFrame("Calculatrice");
        JPanel p = new JPanel();
        JButton b = new JButton("Calculer");
        JTextField t1 = new JTextField(10);
        JTextField t2 = new JTextField(10);

        // ajouter les composants au JPanel
        p.add(t1);
        p.add(t2);
        p.add(b);

        // ajouter le JPanel au JFrame
        f.add(p);
        f.pack();
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setVisible(true);

        // Événement sur le bouton
        b.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // lire les valeurs des champs texte
                int n1 = Integer.parseInt(t1.getText());
                int n2 = Integer.parseInt(t2.getText());

                // afficher la somme dans la console
                System.out.println("La somme est : " + (n1 + n2));
            }
        });
    }
}

