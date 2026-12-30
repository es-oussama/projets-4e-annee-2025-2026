package View;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.Font;


public class Alert {
	public Alert(String content,JFrame parent) {
		JFrame frame = new JFrame("Morrocan Airlines");
		frame.setSize(430,170);
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frame.setResizable(false);

		JPanel panel = new JPanel(new BorderLayout(5,5));
		panel.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
		panel.setBackground(Constants.background);


		panel.add(new JLabel("Alert", 24, Constants.orange, Font.BOLD), BorderLayout.NORTH);
		panel.add(new JLabel(content, 18, Constants.black, Font.PLAIN), BorderLayout.CENTER);

		frame.getContentPane().add(panel);
		frame.setLocationRelativeTo(parent);
		frame.setVisible(true);
	}
}
