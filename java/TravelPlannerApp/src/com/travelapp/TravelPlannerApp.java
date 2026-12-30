package com.travelapp;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

// Main application class
public class TravelPlannerApp extends JFrame {
    private static final long serialVersionUID = 1L;
    
    // UI components
    private JTabbedPane tabbedPane;
    private DestinationPanel destinationPanel;
    private DatesPanel datesPanel;
    private BudgetPanel budgetPanel;
    private ActivitiesPanel activitiesPanel;
    private SummaryPanel summaryPanel;
    
    // Travel data
    private TravelData travelData;
    
    // Color scheme
    public static final Color PRIMARY_COLOR = new Color(211, 47, 47);   // Bright red
    public static final Color SECONDARY_COLOR = new Color(210, 36, 47); // Soft white
    public static final Color ACCENT_COLOR = new Color(222, 202, 40);    // Golden yellow
    
    public TravelPlannerApp() {
        travelData = new TravelData();
        initializeComponents();
        setupUI();
    }
    
    private void initializeComponents() {
        setTitle("Travel Planner Pro - Planificateur de Voyage");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 800);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(800, 600));
        
        // Initialize panels
        destinationPanel = new DestinationPanel(travelData);
        datesPanel = new DatesPanel(travelData);
        budgetPanel = new BudgetPanel(travelData);
        activitiesPanel = new ActivitiesPanel(travelData);
        summaryPanel = new SummaryPanel(travelData);
        
        // Initialize tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(SECONDARY_COLOR);
        tabbedPane.setForeground(PRIMARY_COLOR);
    }
    
    private void setupUI() {
        // Set modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("Button.background", ACCENT_COLOR);
            UIManager.put("Button.foreground", SECONDARY_COLOR);
            UIManager.put("Button.font", new Font("Segoe UI", Font.PLAIN, 12));
            UIManager.put("TabbedPane.selected", PRIMARY_COLOR);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Add tabs with icons
        tabbedPane.addTab("Destination", new ImageIcon("icons/destination.png"), destinationPanel);
        tabbedPane.addTab("Dates", new ImageIcon("icons/calendar.png"), datesPanel);
        tabbedPane.addTab("Budget", new ImageIcon("icons/budget.png"), budgetPanel);
        tabbedPane.addTab("Activités", new ImageIcon("icons/activities.png"), activitiesPanel);
        tabbedPane.addTab("Résumé", new ImageIcon("icons/summary.png"), summaryPanel);
        
        // Set menu bar
        setJMenuBar(createMenuBar());
        
        // Add navigation buttons
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        navPanel.setBackground(SECONDARY_COLOR);
        JButton prevButton = new JButton("Précédent");
        JButton nextButton = new JButton("Suivant");
        
        prevButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        nextButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        prevButton.addActionListener(e -> navigateTabs(false));// Onglet précédent
        nextButton.addActionListener(e -> navigateTabs(true));// Onglet suivant
        
        navPanel.add(prevButton);
        navPanel.add(nextButton);
        
        // Add main content
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(SECONDARY_COLOR);
        getContentPane().add(tabbedPane, BorderLayout.CENTER);
        getContentPane().add(navPanel, BorderLayout.SOUTH);
    }
    
    private void navigateTabs(boolean next) {
        int currentIndex = tabbedPane.getSelectedIndex();
        int totalTabs = tabbedPane.getTabCount();
        int newIndex = next ? (currentIndex + 1) % totalTabs : (currentIndex - 1 + totalTabs) % totalTabs;
        tabbedPane.setSelectedIndex(newIndex);
    }
// Création de la barre de menus

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(PRIMARY_COLOR);
        menuBar.setForeground(SECONDARY_COLOR);
        
        JMenu fileMenu = new JMenu("Fichier");
        fileMenu.setForeground(SECONDARY_COLOR);
        JMenuItem newTrip = new JMenuItem("Nouveau voyage");
        JMenuItem loadTrip = new JMenuItem("Charger voyage");
        JMenuItem saveTrip = new JMenuItem("Sauvegarder");
        JMenuItem exitApp = new JMenuItem("Quitter");
        
        newTrip.addActionListener(e -> resetApplication());
        loadTrip.addActionListener(e -> loadTrip());
        saveTrip.addActionListener(e -> saveTrip());
        exitApp.addActionListener(e -> System.exit(0));
        
        fileMenu.add(newTrip);
        fileMenu.add(loadTrip);
        fileMenu.add(saveTrip);
        fileMenu.addSeparator();
        fileMenu.add(exitApp);
        
        JMenu helpMenu = new JMenu("Aide");
        helpMenu.setForeground(SECONDARY_COLOR);
        JMenuItem about = new JMenuItem("À propos");
        about.addActionListener(e -> showAbout());
        helpMenu.add(about);
        
        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        
        return menuBar;
    }
    
    private void saveTrip() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Enregistrer le voyage");
        fileChooser.setSelectedFile(new File("mon_voyage.txt"));
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fichiers texte (*.txt)", "txt"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String filePath = fileToSave.getAbsolutePath();
            
            if (!filePath.toLowerCase().endsWith(".txt")) {
                fileToSave = new File(filePath + ".txt");
            }
            
            try (PrintWriter writer = new PrintWriter(fileToSave)) {
                writer.println("=== VOYAGE SAUVEGARDÉ ===");
                writer.println("Destination: " + (travelData.getDestination() != null ? travelData.getDestination() : "Non définie"));
                writer.println("Date de départ: " + (travelData.getDepartureDate() != null ? travelData.getDepartureDate() : "Non définie"));
                writer.println("Date de retour: " + (travelData.getReturnDate() != null ? travelData.getReturnDate() : "Non définie"));
                writer.println("Budget total: " + travelData.getBudget() + " €");
                writer.println("Catégorie: " + travelData.getBudgetCategory());
                writer.println("Budget transport: " + travelData.getBudgetTransport() + " €");
                writer.println("Budget hébergement: " + travelData.getBudgetAccommodation() + " €");
                writer.println("Budget nourriture: " + travelData.getBudgetFood() + " €");
                writer.println("Budget activités: " + travelData.getBudgetActivities() + " €");
                writer.println("\nActivités planifiées:");
                if (travelData.getActivities().isEmpty()) {
                    writer.println("- Aucune activité");
                } else {
                    for (String activity : travelData.getActivities()) {
                        writer.println("- " + activity);
                    }
                }
                if (travelData.getNotes() != null && !travelData.getNotes().isEmpty()) {
                    writer.println("\nNotes:");
                    writer.println(travelData.getNotes());
                }
                writer.println("\nSauvegardé le: " + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));
                
                JOptionPane.showMessageDialog(this, 
                    "Voyage sauvegardé avec succès!\n" + fileToSave.getAbsolutePath(), 
                    "Sauvegarde réussie", 
                    JOptionPane.INFORMATION_MESSAGE);
                    
            } catch (FileNotFoundException ex) {
                JOptionPane.showMessageDialog(this, 
                    "Erreur lors de la sauvegarde:\n" + ex.getMessage(), 
                    "Erreur", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void loadTrip() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Charger un voyage");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fichiers texte (*.txt)", "txt"));
        
        int userSelection = fileChooser.showOpenDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToLoad = fileChooser.getSelectedFile();
            try (BufferedReader reader = new BufferedReader(new FileReader(fileToLoad))) {
                travelData = new TravelData();
                String line;
                List<String> activities = new ArrayList<>();
                StringBuilder notes = new StringBuilder();
                boolean readingNotes = false;
                
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("Destination: ")) {
                        travelData.setDestination(line.substring(13));
                    } else if (line.startsWith("Date de départ: ")) {
                        travelData.setDepartureDate(line.substring(16));
                    } else if (line.startsWith("Date de retour: ")) {
                        travelData.setReturnDate(line.substring(16));
                    } else if (line.startsWith("Budget total: ")) {
                        travelData.setBudget(Double.parseDouble(line.substring(14, line.indexOf(" €"))));
                    } else if (line.startsWith("Catégorie: ")) {
                        travelData.setBudgetCategory(line.substring(11));
                    } else if (line.startsWith("Budget transport: ")) {
                        travelData.setBudgetTransport(Double.parseDouble(line.substring(18, line.indexOf(" €"))));
                    } else if (line.startsWith("Budget hébergement: ")) {
                        travelData.setBudgetAccommodation(Double.parseDouble(line.substring(20, line.indexOf(" €"))));
                    } else if (line.startsWith("Budget nourriture: ")) {
                        travelData.setBudgetFood(Double.parseDouble(line.substring(18, line.indexOf(" €"))));
                    } else if (line.startsWith("Budget activités: ")) {
                        travelData.setBudgetActivities(Double.parseDouble(line.substring(18, line.indexOf(" €"))));
                    } else if (line.startsWith("- ")) {
                        activities.add(line.substring(2));
                    } else if (line.equals("Notes:")) {
                        readingNotes = true;
                    } else if (readingNotes && !line.startsWith("Sauvegardé le:")) {
                        notes.append(line).append("\n");
                    }
                }
                travelData.setActivities(activities);
                travelData.setNotes(notes.toString().trim());
                
                // Update all panels
                destinationPanel.setTravelData(travelData);
                datesPanel.setTravelData(travelData);
                budgetPanel.setTravelData(travelData);
                activitiesPanel.setTravelData(travelData);
                summaryPanel.setTravelData(travelData);
                
                JOptionPane.showMessageDialog(this, 
                    "Voyage chargé avec succès!\n" + fileToLoad.getAbsolutePath(), 
                    "Chargement réussi", 
                    JOptionPane.INFORMATION_MESSAGE);
                    
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, 
                    "Erreur lors du chargement:\n" + ex.getMessage(), 
                    "Erreur", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void resetApplication() {
        travelData = new TravelData();
        destinationPanel.setTravelData(travelData);
        datesPanel.setTravelData(travelData);
        budgetPanel.setTravelData(travelData);
        activitiesPanel.setTravelData(travelData);
        summaryPanel.setTravelData(travelData);
        tabbedPane.setSelectedIndex(0);
        JOptionPane.showMessageDialog(this, 
            "Nouveau voyage créé!", 
            "Nouveau voyage", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showAbout() {
        JOptionPane.showMessageDialog(this,
            "Travel Planner Pro v2.0\nApplication de planification de voyage\n\nDéveloppé avec Java Swing\n© 2025 TravelApp Inc.",
            "À propos",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TravelPlannerApp().setVisible(true);
        });
    }
}

// Data model for travel information
class TravelData {
    private String destination;
    private String departureDate;
    private String returnDate;
    private double budget;
    private String budgetCategory;
    private double budgetTransport;
    private double budgetAccommodation;
    private double budgetFood;
    private double budgetActivities;
    private List<String> activities;
    private String notes;
    
    public TravelData() {
        activities = new ArrayList<>();
        budget = 0.0;
        budgetCategory = "Économique";
        budgetTransport = 0.0;
        budgetAccommodation = 0.0;
        budgetFood = 0.0;
        budgetActivities = 0.0;
    }
    
    // Getters and Setters
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    
    public String getDepartureDate() { return departureDate; }
    public void setDepartureDate(String departureDate) { this.departureDate = departureDate; }
    
    public String getReturnDate() { return returnDate; }
    public void setReturnDate(String returnDate) { this.returnDate = returnDate; }
    
    public double getBudget() { return budget; }
    public void setBudget(double budget) { this.budget = budget; }
    
    public String getBudgetCategory() { return budgetCategory; }
    public void setBudgetCategory(String budgetCategory) { this.budgetCategory = budgetCategory; }
    
    public double getBudgetTransport() { return budgetTransport; }
    public void setBudgetTransport(double budgetTransport) { this.budgetTransport = budgetTransport; }
    
    public double getBudgetAccommodation() { return budgetAccommodation; }
    public void setBudgetAccommodation(double budgetAccommodation) { this.budgetAccommodation = budgetAccommodation; }
    
    public double getBudgetFood() { return budgetFood; }
    public void setBudgetFood(double budgetFood) { this.budgetFood = budgetFood; }
    
    public double getBudgetActivities() { return budgetActivities; }
    public void setBudgetActivities(double budgetActivities) { this.budgetActivities = budgetActivities; }
    
    public List<String> getActivities() { return activities; }
    public void setActivities(List<String> activities) { this.activities = activities; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}

// Destination selection panel
class DestinationPanel extends JPanel {
    private TravelData travelData;
    private JTextField destinationField;
    private JComboBox<String> countryCombo;
    private JTextArea descriptionArea;
    
    public DestinationPanel(TravelData travelData) {
        this.travelData = travelData;
        initializeComponents();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(TravelPlannerApp.SECONDARY_COLOR);
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Title
        JLabel titleLabel = new JLabel("Choisissez votre destination");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(TravelPlannerApp.PRIMARY_COLOR);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);
        
        // Country
        gbc.gridwidth = 1; gbc.gridy = 1; gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(new JLabel("Pays:"), gbc);
        
        String[] countries = {"France", "Espagne", "Italie", "Allemagne", "Royaume-Uni", 
                             "États-Unis", "Canada", "Japon", "Australie", "Brésil", "Autre"};
        countryCombo = new JComboBox<>(countries);
        countryCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(countryCombo, gbc);
        
        // City/Destination
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Ville/Destination:"), gbc);
        
        destinationField = new JTextField(20);
        destinationField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(destinationField, gbc);
        
        // Description
        gbc.gridx = 0; gbc.gridy = 3; gbc.anchor = GridBagConstraints.NORTHWEST;
        mainPanel.add(new JLabel("Description/Notes:"), gbc);
        
        descriptionArea = new JTextArea(5, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        scrollPane.setBorder(new TitledBorder("Notes"));
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        mainPanel.add(scrollPane, gbc);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Listeners
        destinationField.addActionListener(e -> updateTravelData());
        countryCombo.addActionListener(e -> updateTravelData());
        descriptionArea.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                updateTravelData();
            }
        });
    }
    
    private void updateTravelData() {
        String country = (String) countryCombo.getSelectedItem();
        String city = destinationField.getText().trim();
        if (!city.isEmpty()) {
            travelData.setDestination(city + ", " + country);
        } else {
            JOptionPane.showMessageDialog(this, 
                "Veuillez entrer une ville ou destination valide.", 
                "Erreur", 
                JOptionPane.WARNING_MESSAGE);
        }
        travelData.setNotes(descriptionArea.getText());
    }
    
    public void setTravelData(TravelData travelData) {
        this.travelData = travelData;
        destinationField.setText("");
        countryCombo.setSelectedIndex(0);
        descriptionArea.setText("");
    }
}

// Date selection panel
class DatesPanel extends JPanel {
    private TravelData travelData;
    private JTextField departureDateField;
    private JTextField returnDateField;
    private JLabel durationLabel;
    
    public DatesPanel(TravelData travelData) {
        this.travelData = travelData;
        initializeComponents();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(TravelPlannerApp.SECONDARY_COLOR);
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Title
        JLabel titleLabel = new JLabel("Sélectionnez vos dates de voyage");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(TravelPlannerApp.PRIMARY_COLOR);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);
        
        // Departure Date
        gbc.gridwidth = 1; gbc.gridy = 1; gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(new JLabel("Date de départ (JJ/MM/AAAA):"), gbc);
        
        departureDateField = new JTextField(15);
        departureDateField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        departureDateField.setText(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
        departureDateField.setToolTipText("Entrez la date au format JJ/MM/AAAA");
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(departureDateField, gbc);
        
        // Return Date
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Date de retour (JJ/MM/AAAA):"), gbc);
        
        returnDateField = new JTextField(15);
        returnDateField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        returnDateField.setToolTipText("Entrez la date au format JJ/MM/AAAA");
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(returnDateField, gbc);
        
        // Duration
        durationLabel = new JLabel("Durée: À calculer");
        durationLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        mainPanel.add(durationLabel, gbc);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Listeners
        departureDateField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                updateTravelData();
            }
        });
        
        returnDateField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                updateTravelData();
            }
        });
    }
    
    private void updateTravelData() {
        travelData.setDepartureDate(departureDateField.getText());
        travelData.setReturnDate(returnDateField.getText());
        
        // Simple duration calculation (approximate)
        if (!departureDateField.getText().isEmpty() && !returnDateField.getText().isEmpty()) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                Date departure = sdf.parse(departureDateField.getText());
                Date returnDate = sdf.parse(returnDateField.getText());
                long diff = returnDate.getTime() - departure.getTime();
                long days = diff / (1000 * 60 * 60 * 24);
                if (days >= 0) {
                    durationLabel.setText("Durée: " + days + " jour(s)");
                } else {
                    durationLabel.setText("Durée: Dates invalides");
                    JOptionPane.showMessageDialog(this, 
                        "La date de retour doit être postérieure à la date de départ.", 
                        "Erreur", 
                        JOptionPane.WARNING_MESSAGE);
                }
            } catch (Exception e) {
                durationLabel.setText("Durée: Format de date invalide");
                JOptionPane.showMessageDialog(this, 
                    "Veuillez entrer des dates au format JJ/MM/AAAA.", 
                    "Erreur", 
                    JOptionPane.WARNING_MESSAGE);
            }
        }
    }
    
    public void setTravelData(TravelData travelData) {
        this.travelData = travelData;
        departureDateField.setText("");
        returnDateField.setText("");
        durationLabel.setText("Durée: À calculer");
    }
}

// Enhanced Budget planning panel
class BudgetPanel extends JPanel {
    private TravelData travelData;
    private JTextField budgetTotalField;
    private JTextField budgetTransportField;
    private JTextField budgetAccommodationField;
    private JTextField budgetFoodField;
    private JTextField budgetActivitiesField;
    private JComboBox<String> categoryCombo;
    private JLabel budgetStatusLabel;
    private JProgressBar budgetProgressBar;
    private JLabel recommendationLabel;
    
    public BudgetPanel(TravelData travelData) {
        this.travelData = travelData;
        initializeComponents();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(TravelPlannerApp.SECONDARY_COLOR);
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Title
        JLabel titleLabel = new JLabel("Planifiez votre budget");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(TravelPlannerApp.PRIMARY_COLOR);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);
        
        // Budget total
        gbc.gridwidth = 1; gbc.gridy = 1; gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(new JLabel("Budget total (€):"), gbc);
        
        budgetTotalField = new JTextField(15);
        budgetTotalField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        budgetTotalField.setToolTipText("Entrez le budget total (nombre positif)");
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(budgetTotalField, gbc);
        
        // Budget category
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Catégorie:"), gbc);
        
        String[] categories = {"Économique", "Confort", "Luxe"};
        categoryCombo = new JComboBox<>(categories);
        categoryCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(categoryCombo, gbc);
        
        // Budget breakdown
        gbc.gridx = 0; gbc.gridy = 3;
        mainPanel.add(new JLabel("Budget transport (€):"), gbc);
        budgetTransportField = new JTextField(15);
        budgetTransportField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        budgetTransportField.setToolTipText("Entrez le budget pour le transport");
        gbc.gridx = 1;
        mainPanel.add(budgetTransportField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        mainPanel.add(new JLabel("Budget hébergement (€):"), gbc);
        budgetAccommodationField = new JTextField(15);
        budgetAccommodationField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        budgetAccommodationField.setToolTipText("Entrez le budget pour l'hébergement");
        gbc.gridx = 1;
        mainPanel.add(budgetAccommodationField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        mainPanel.add(new JLabel("Budget nourriture (€):"), gbc);
        budgetFoodField = new JTextField(15);
        budgetFoodField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        budgetFoodField.setToolTipText("Entrez le budget pour la nourriture");
        gbc.gridx = 1;
        mainPanel.add(budgetFoodField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 6;
        mainPanel.add(new JLabel("Budget activités (€):"), gbc);
        budgetActivitiesField = new JTextField(15);
        budgetActivitiesField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        budgetActivitiesField.setToolTipText("Entrez le budget pour les activités");
        gbc.gridx = 1;
        mainPanel.add(budgetActivitiesField, gbc);
        
        // Budget status
        budgetStatusLabel = new JLabel("Budget restant: 0.00 €");
        budgetStatusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        mainPanel.add(budgetStatusLabel, gbc);
        
        // Budget progress bar
        budgetProgressBar = new JProgressBar(0, 100);
        budgetProgressBar.setStringPainted(true);
        budgetProgressBar.setForeground(TravelPlannerApp.ACCENT_COLOR);
        gbc.gridy = 8;
        mainPanel.add(budgetProgressBar, gbc);
        
        // Recommendations
        recommendationLabel = new JLabel("<html>Entrez votre budget pour voir les recommandations</html>");
        recommendationLabel.setBorder(new TitledBorder("Recommandations"));
        gbc.gridy = 9; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        mainPanel.add(recommendationLabel, gbc);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Listeners
        ActionListener updateListener = e -> updateTravelData();
        budgetTotalField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                updateTravelData();
            }
        });
        budgetTransportField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                updateTravelData();
            }
        });
        budgetAccommodationField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                updateTravelData();
            }
        });
        budgetFoodField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                updateTravelData();
            }
        });
        budgetActivitiesField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                updateTravelData();
            }
        });
        categoryCombo.addActionListener(updateListener);
    }
    
    private void updateTravelData() {
        try {
            double total = parseBudgetField(budgetTotalField, "Budget total");
            double transport = parseBudgetField(budgetTransportField, "Budget transport");
            double accommodation = parseBudgetField(budgetAccommodationField, "Budget hébergement");
            double food = parseBudgetField(budgetFoodField, "Budget nourriture");
            double activities = parseBudgetField(budgetActivitiesField, "Budget activités");
            
            double allocated = transport + accommodation + food + activities;
            double remaining = total - allocated;
            
            travelData.setBudget(total);
            travelData.setBudgetTransport(transport);
            travelData.setBudgetAccommodation(accommodation);
            travelData.setBudgetFood(food);
            travelData.setBudgetActivities(activities);
            travelData.setBudgetCategory((String) categoryCombo.getSelectedItem());
            
            // Update status and progress bar
            budgetStatusLabel.setText(String.format("Budget restant: %.2f €", remaining));
            if (total > 0) {
                int progress = (int) (allocated / total * 100);
                budgetProgressBar.setValue(Math.min(progress, 100));
                budgetProgressBar.setString(String.format("%d%% alloué", progress));
                if (remaining < 0) {
                    budgetStatusLabel.setForeground(Color.RED);
                    JOptionPane.showMessageDialog(this, 
                        "Le budget alloué dépasse le budget total!", 
                        "Avertissement", 
                        JOptionPane.WARNING_MESSAGE);
                } else {
                    budgetStatusLabel.setForeground(Color.BLACK);
                }
            } else {
                budgetProgressBar.setValue(0);
                budgetProgressBar.setString("0% alloué");
                budgetStatusLabel.setForeground(Color.BLACK);
            }
            
            String recommendations = generateRecommendations(total, (String) categoryCombo.getSelectedItem());
            recommendationLabel.setText("<html>" + recommendations + "</html>");
            
        } catch (NumberFormatException e) {
            budgetStatusLabel.setText("Erreur: Budget invalide");
            budgetStatusLabel.setForeground(Color.RED);
            budgetProgressBar.setValue(0);
            budgetProgressBar.setString("Erreur");
            JOptionPane.showMessageDialog(this, 
                e.getMessage(), 
                "Erreur", 
                JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private double parseBudgetField(JTextField field, String fieldName) throws NumberFormatException {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            return 0.0;
        }
        try {
            double value = Double.parseDouble(text);
            if (value < 0) {
                throw new NumberFormatException(fieldName + " ne peut pas être négatif");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new NumberFormatException("Veuillez entrer un nombre valide pour " + fieldName.toLowerCase());
        }
    }
    
    private String generateRecommendations(double budget, String category) {
        StringBuilder sb = new StringBuilder();
        sb.append("<b>Recommandations pour ").append(category.toLowerCase()).append(" (").append(String.format("%.2f", budget)).append("€):</b><br><br>");
        
        if (budget < 500) {
            sb.append("• Hébergement: Auberges de jeunesse ou Airbnb économiques<br>");
            sb.append("• Transport: Bus ou trains régionaux<br>");
            sb.append("• Nourriture: Marchés locaux, street food<br>");
            sb.append("• Activités: Musées gratuits, promenades à pied<br>");
        } else if (budget < 1500) {
            sb.append("• Hébergement: Hôtels 2-3 étoiles ou locations confortables<br>");
            sb.append("• Transport: Trains à grande vitesse, vols low-cost<br>");
            sb.append("• Nourriture: Restaurants locaux, quelques repas raffinés<br>");
            sb.append("• Activités: Visites guidées, activités culturelles<br>");
        } else {
            sb.append("• Hébergement: Hôtels 4-5 étoiles ou villas de luxe<br>");
            sb.append("• Transport: Vols en classe affaires, location de voiture<br>");
            sb.append("• Nourriture: Restaurants gastronomiques, expériences culinaires<br>");
            sb.append("• Activités: Excursions privées, expériences exclusives<br>");
        }
        
        return sb.toString();
    }
    
    public void setTravelData(TravelData travelData) {
        this.travelData = travelData;
        budgetTotalField.setText("");
        budgetTransportField.setText("");
        budgetAccommodationField.setText("");
        budgetFoodField.setText("");
        budgetActivitiesField.setText("");
        categoryCombo.setSelectedIndex(0);
        budgetStatusLabel.setText("Budget restant: 0.00 €");
        budgetProgressBar.setValue(0);
        budgetProgressBar.setString("0% alloué");
        recommendationLabel.setText("<html>Entrez votre budget pour voir les recommandations</html>");
    }
}

// Activities planning panel
class ActivitiesPanel extends JPanel {
    private TravelData travelData;
    private DefaultListModel<String> activitiesModel;
    private JList<String> activitiesList;
    private JTextField newActivityField;
    
    public ActivitiesPanel(TravelData travelData) {
        this.travelData = travelData;
        initializeComponents();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(TravelPlannerApp.SECONDARY_COLOR);
        
        // Title
        JLabel titleLabel = new JLabel("Planifiez vos activités");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(TravelPlannerApp.PRIMARY_COLOR);
        add(titleLabel, BorderLayout.NORTH);
        
        // Center panel
        JPanel centerPanel = new JPanel(new BorderLayout());
        
        // Activities list
        activitiesModel = new DefaultListModel<>();
        activitiesList = new JList<>(activitiesModel);
        activitiesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        activitiesList.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(activitiesList);
        scrollPane.setBorder(new TitledBorder("Activités prévues"));
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Add activity panel
        JPanel addPanel = new JPanel(new FlowLayout());
        newActivityField = new JTextField(20);
        newActivityField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JButton addButton = new JButton("Ajouter");
        JButton removeButton = new JButton("Supprimer");
        
        addPanel.add(new JLabel("Nouvelle activité:"));
        addPanel.add(newActivityField);
        addPanel.add(addButton);
        addPanel.add(removeButton);
        
        centerPanel.add(addPanel, BorderLayout.SOUTH);
        
        // Suggested activities
        JPanel suggestionsPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        suggestionsPanel.setBorder(new TitledBorder("Activités suggérées"));
        suggestionsPanel.setBackground(TravelPlannerApp.SECONDARY_COLOR);
        
        String[] suggestions = {"Visite de musées", "Excursion guidée", "Dégustation culinaire", 
                               "Activités nautiques", "Randonnée", "Shopping"};
        
        for (String suggestion : suggestions) {
            JButton suggestionBtn = new JButton(suggestion);
            suggestionBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            suggestionBtn.addActionListener(e -> addActivity(suggestion));
            suggestionsPanel.add(suggestionBtn);
        }
        
        add(centerPanel, BorderLayout.CENTER);
        add(suggestionsPanel, BorderLayout.EAST);
        
        // Listeners
        addButton.addActionListener(e -> addNewActivity());
        removeButton.addActionListener(e -> removeSelectedActivity());
        newActivityField.addActionListener(e -> addNewActivity());
    }
    
    private void addNewActivity() {
        String activity = newActivityField.getText().trim();
        if (!activity.isEmpty()) {
            addActivity(activity);
            newActivityField.setText("");
        } else {
            JOptionPane.showMessageDialog(this, 
                "Veuillez entrer une activité valide.", 
                "Erreur", 
                JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void addActivity(String activity) {
        if (!activitiesModel.contains(activity)) {
            activitiesModel.addElement(activity);
            updateTravelData();
        }
    }
    
    private void removeSelectedActivity() {
        int selectedIndex = activitiesList.getSelectedIndex();
        if (selectedIndex != -1) {
            activitiesModel.remove(selectedIndex);
            updateTravelData();
        } else {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner une activité à supprimer.", 
                "Erreur", 
                JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void updateTravelData() {
        List<String> activities = new ArrayList<>();
        for (int i = 0; i < activitiesModel.getSize(); i++) {
            activities.add(activitiesModel.getElementAt(i));
        }
        travelData.setActivities(activities);
    }
    
    public void setTravelData(TravelData travelData) {
        this.travelData = travelData;
        activitiesModel.clear();
        for (String activity : travelData.getActivities()) {
            activitiesModel.addElement(activity);
        }
        newActivityField.setText("");
    }
}

// Summary panel
class SummaryPanel extends JPanel {
    private TravelData travelData;
    private JTextArea summaryArea;
    
    public SummaryPanel(TravelData travelData) {
        this.travelData = travelData;
        initializeComponents();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(TravelPlannerApp.SECONDARY_COLOR);
        
        // Title
        JLabel titleLabel = new JLabel("Résumé de votre voyage");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(TravelPlannerApp.PRIMARY_COLOR);
        add(titleLabel, BorderLayout.NORTH);
        
        // Summary area
        summaryArea = new JTextArea();
        summaryArea.setEditable(false);
        summaryArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        summaryArea.setBackground(TravelPlannerApp.SECONDARY_COLOR);
        
        JScrollPane scrollPane = new JScrollPane(summaryArea);
        scrollPane.setBorder(new TitledBorder("Détails du voyage"));
        add(scrollPane, BorderLayout.CENTER);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton refreshButton = new JButton("Actualiser");
        JButton exportButton = new JButton("Exporter en texte");
        
        refreshButton.addActionListener(e -> updateSummary());
        exportButton.addActionListener(e -> exportSummary());
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(exportButton);
        add(buttonPanel, BorderLayout.SOUTH);
        
        updateSummary();
    }
    
    private void updateSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("=== RÉSUMÉ DU VOYAGE ===\n\n");
        
        summary.append("📍 DESTINATION\n");
        summary.append("Destination: ").append(travelData.getDestination() != null ? travelData.getDestination() : "Non définie").append("\n\n");
        
        summary.append("📅 DATES\n");
        summary.append("Départ: ").append(travelData.getDepartureDate() != null ? travelData.getDepartureDate() : "Non définie").append("\n");
        summary.append("Retour: ").append(travelData.getReturnDate() != null ? travelData.getReturnDate() : "Non définie").append("\n\n");
        
        summary.append("💰 BUDGET\n");
        summary.append("Budget total: ").append(String.format("%.2f", travelData.getBudget())).append(" €\n");
        summary.append("Catégorie: ").append(travelData.getBudgetCategory()).append("\n");
        summary.append("Transport: ").append(String.format("%.2f", travelData.getBudgetTransport())).append(" €\n");
        summary.append("Hébergement: ").append(String.format("%.2f", travelData.getBudgetAccommodation())).append(" €\n");
        summary.append("Nourriture: ").append(String.format("%.2f", travelData.getBudgetFood())).append(" €\n");
        summary.append("Activités: ").append(String.format("%.2f", travelData.getBudgetActivities())).append(" €\n\n");
        
        summary.append("🎯 ACTIVITÉS PRÉVUES\n");
        if (travelData.getActivities().isEmpty()) {
            summary.append("Aucune activité planifiée\n");
        } else {
            for (String activity : travelData.getActivities()) {
                summary.append("• ").append(activity).append("\n");
            }
        }
        
        if (travelData.getNotes() != null && !travelData.getNotes().trim().isEmpty()) {
            summary.append("\n📝 NOTES\n");
            summary.append(travelData.getNotes());
        }
        
        summaryArea.setText(summary.toString());
    }
    
    private void exportSummary() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Exporter le résumé en texte");
        fileChooser.setSelectedFile(new File("voyage_résumé.txt"));
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fichiers texte (*.txt)", "txt"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String filePath = fileToSave.getAbsolutePath();
            
            if (!filePath.toLowerCase().endsWith(".txt")) {
                fileToSave = new File(filePath + ".txt");
            }
            
            try (PrintWriter writer = new PrintWriter(fileToSave)) {
                writer.println(summaryArea.getText());
                JOptionPane.showMessageDialog(this, 
                    "Résumé exporté en texte avec succès!\n" + fileToSave.getAbsolutePath(), 
                    "Export réussi", 
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (FileNotFoundException ex) {
                JOptionPane.showMessageDialog(this, 
                    "Erreur lors de l'exportation:\n" + ex.getMessage(), 
                    "Erreur", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    public void setTravelData(TravelData travelData) {
        this.travelData = travelData;
        updateSummary();
    }
}