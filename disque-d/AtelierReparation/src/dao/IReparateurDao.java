package dao;

import Metier.Reparateur;

public interface IReparateurDao {
    Reparateur findByLoginAndPassword(String login, String password);
}
