package Metier;

import dao.ProprietaireDaoImpl;
import dao.ReparateurDaoImpl;

public class AuthMetierImpl {

    private ProprietaireDaoImpl propDao = new ProprietaireDaoImpl();
    private ReparateurDaoImpl repDao = new ReparateurDaoImpl();

    public Proprietaire loginProprietaire(String login, String pass) {
        return propDao.findByLoginAndPassword(login, pass);
    }

    public Reparateur loginReparateur(String login, String pass) {
        return repDao.findByLoginAndPassword(login, pass);
    }
}
