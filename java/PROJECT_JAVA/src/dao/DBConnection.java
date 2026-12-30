package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // Configuration de la connexion
    private static final String URL = "jdbc:mysql://localhost:3306/gestion_reparations";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    
    // Instance unique (Singleton)
    private static Connection connection = null;
    
    // Constructeur privé pour empêcher l'instanciation
    private DBConnection() {}
    
    /**
     * Obtient la connexion à la base de données
     * @return Connection à la base de données
     * @throws SQLException si la connexion échoue
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Charger le driver MySQL
                Class.forName("com.mysql.cj.jdbc.Driver");
                
                // Établir la connexion
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                
                // Configurer la connexion
                connection.setAutoCommit(false); // Désactiver auto-commit pour gérer les transactions manuellement
                connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
                
                System.out.println("✅ Connexion à la base de données établie avec succès !");
                
            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver MySQL introuvable : " + e.getMessage());
            } catch (SQLException e) {
                throw new SQLException("Erreur de connexion à la base de données : " + e.getMessage());
            }
        }
        return connection;
    }
    
    /**
     * Ferme la connexion à la base de données
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    System.out.println("🔌 Connexion à la base de données fermée.");
                }
            } catch (SQLException e) {
                System.err.println("❌ Erreur lors de la fermeture de la connexion : " + e.getMessage());
            }
        }
    }
    
    /**
     * Valide la transaction en cours
     */
    public static void commit() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.commit();
                System.out.println("✅ Transaction validée.");
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors du commit : " + e.getMessage());
        }
    }
    
    /**
     * Annule la transaction en cours
     */
    public static void rollback() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.rollback();
                System.out.println("↩️ Transaction annulée.");
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors du rollback : " + e.getMessage());
        }
    }
    
    /**
     * Teste la connexion à la base de données
     * @return true si la connexion est réussie, false sinon
     */
    public static boolean testConnection() {
        try {
            Connection testConn = getConnection();
            boolean isValid = testConn != null && !testConn.isClosed();
            
            if (isValid) {
                System.out.println("✅ Test de connexion : RÉUSSI");
            } else {
                System.out.println("❌ Test de connexion : ÉCHEC");
            }
            
            return isValid;
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors du test de connexion : " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Rétablit le mode auto-commit
     * @param autoCommit true pour activer l'auto-commit, false pour le désactiver
     */
    public static void setAutoCommit(boolean autoCommit) {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.setAutoCommit(autoCommit);
                System.out.println("⚙️ Auto-commit : " + (autoCommit ? "ACTIVÉ" : "DÉSACTIVÉ"));
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la configuration de l'auto-commit : " + e.getMessage());
        }
    }
    
    /**
     * Affiche des informations sur la connexion
     */
    public static void displayConnectionInfo() {
        try {
            if (connection != null && !connection.isClosed()) {
                System.out.println("📊 Informations de connexion :");
                System.out.println("   URL : " + URL);
                System.out.println("   Utilisateur : " + USER);
                System.out.println("   Auto-commit : " + connection.getAutoCommit());
                System.out.println("   Base de données : " + connection.getCatalog());
                System.out.println("   Isolation : " + getIsolationLevel(connection.getTransactionIsolation()));
            } else {
                System.out.println("❌ Aucune connexion active.");
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de l'affichage des informations : " + e.getMessage());
        }
    }
    
    /**
     * Convertit le niveau d'isolation en texte
     */
    private static String getIsolationLevel(int level) {
        switch (level) {
            case Connection.TRANSACTION_READ_UNCOMMITTED:
                return "READ_UNCOMMITTED";
            case Connection.TRANSACTION_READ_COMMITTED:
                return "READ_COMMITTED";
            case Connection.TRANSACTION_REPEATABLE_READ:
                return "REPEATABLE_READ";
            case Connection.TRANSACTION_SERIALIZABLE:
                return "SERIALIZABLE";
            default:
                return "NONE";
        }
    }
}