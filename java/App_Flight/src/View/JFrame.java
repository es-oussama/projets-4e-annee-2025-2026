package View;

@SuppressWarnings("serial")
public class JFrame extends javax.swing.JFrame{
	
	public JFrame() {
		super("Morrocan Airlines");
		getContentPane().setBackground(Constants.background);
		setSize(1000,625);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
	}

}
