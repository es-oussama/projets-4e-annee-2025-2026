package dao;

import Metier.Proprietaire;

public interface IProprietaireDao {
    Proprietaire findByLoginAndPassword(String login, String password);
    Proprietaire save(Proprietaire p);
}
