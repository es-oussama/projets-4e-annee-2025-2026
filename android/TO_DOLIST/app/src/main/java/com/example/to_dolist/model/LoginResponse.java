package com.example.to_dolist.model;

public class LoginResponse {

    private String nom;
    private String prenom;
    private String sessionToken;
    private String error;

    // Getters
    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getSessionToken() {
        return sessionToken;
    }

    public String getError() {
        return error;
    }
}
