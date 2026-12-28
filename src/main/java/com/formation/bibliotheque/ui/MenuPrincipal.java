package com.formation.bibliotheque.ui;

import com.formation.bibliotheque.entity.*;
import com.formation.bibliotheque.service.*;
import java.time.LocalDate;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MenuPrincipal {
    Scanner sc = new Scanner(System.in);
    AuteurService auteurs = new AuteurService();
    LivreService livres = new LivreService();
    EnpruntService emprunts = new EnpruntService();

    String lire(String qst) {
        System.out.print(qst+ " : ");
        String reponse = sc.nextLine();
        return reponse.trim();
    }

    long nombre(String question) {
        String reponse = lire(question);
        return Long.parseLong(reponse);
    }

    LocalDate date(String qst) {
        String reponse = lire(qst + " (AAAA-MM-JJ, vide = aujourd'hui)");

        if (reponse.isEmpty()) {
            return LocalDate.now();
        }
        return LocalDate.parse(reponse);
    }
    void voir(Livre liv) {
        String etat = "emprunté";
        if (liv.isDisponible()) {
            etat = "disponible";
        }

        System.out.println("----- Livre " + liv.getId() + " -----");
        System.out.println("Titre : " + liv.getTitre());
        System.out.println("ISBN  : " + liv.getIsbn());
        System.out.println("Année : " + liv.getAnneePublication());
        System.out.println("Auteur : " + liv.getAuteur().getPrenom() + " " + liv.getAuteur().getNom());
        System.out.println("Etat : " + etat);
    }

    void voir(Emprunt emp) {
        System.out.println("----- Emprunt " + emp.getId() + " -----");
        System.out.println("Livre : " + emp.getLivre().getTitre());
        System.out.println("Emprunteur : " + emp.getNomEmprunteur());
        System.out.println("Retour prévu : " + emp.getDateRetourPrevue());
        System.out.println("Statut : " + emp.getStatut());
    }
    public static void main(String[] args) {
        Logger log = Logger.getLogger("org.hibernate");
        log.setLevel(Level.SEVERE);
        MenuPrincipal menu = new MenuPrincipal();
        menu.demarrer();
    }
    public void demarrer() {
        boolean continuer = true;

        while (continuer) {
            System.out.println("FAITES VOTRE CHOIX:");
            System.out.println("1.Auteurs");
            System.out.println("2.Livres ");
            System.out.println("3.Emprunts");
            System.out.println("4.Test N+1 ");
            System.out.println("0.Quitter");
            try {
                String choix = lire("Choix");

                switch (choix) {
                    case "1":
                        menuAuteurs();
                        break;
                    case "2":
                        menuLivres();
                        break;
                    case "3":
                        menuEmprunts();
                        break;
                    case "4":
                        System.out.println("--- SANS JOIN FETCH ---");
                        livres.afficher(false);
                        System.out.println("--- AVEC JOIN FETCH ---");
                        livres.afficher(true);
                        break;
                    case "0":
                        continuer = false;
                        break;
                    default:
                        System.out.println("Choix inconnu.");
                }
            } catch (Exception e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }
    void menuAuteurs() {
        System.out.println("1.Ajouter un auteur:");
        System.out.println("2.Lister les auteurs:");
        System.out.println("3.Rechercher un auteur:");
        System.out.println("4.Modifier un auteur:");
        System.out.println("5.Supprimer un auteur:");
        String choix = lire("Choix");

        switch (choix) {
            case "1": {
                String nom = lire("Nom");
                String prenom = lire("Prénom");
                String nationalite = lire("Nationalité");
                auteurs.save(nom, prenom, nationalite);
                break;
            }
            case "2": {
                for (Auteur a : auteurs.findAll()) {
                    System.out.println(a);
                }
                break;
            }
            case "3": {
                long id = nombre("Id");
                Auteur a = auteurs.findById(id);
                System.out.println(a);
                break;
            }
            case "4": {
                long id = nombre("Id");
                String nom = lire("Nom");
                String prenom = lire("Prénom");
                String nationalite = lire("Nationalité");
                auteurs.update(id, nom, prenom, nationalite);
                break;
            }
            case "5": {
                long id = nombre("Id");
                auteurs.delete(id);
                break;
            }
            default:
                System.out.println("Choix inconnu.");
        }
    }
    void menuLivres() {
        System.out.println("1.Ajouter un livre:");
        System.out.println("2.Lister les livres:");
        System.out.println("3.Rechercher un livre:");
        System.out.println("4.Modifier un livre:");
        System.out.println("5.Supprimer un livre:");
        String choix = lire("Choix");

        switch (choix) {
            case "1": {
                String titre = lire("Titre");
                String isbn = lire("ISBN");
                int annee = (int) nombre("Année");
                long idAuteur = nombre("Id auteur");
                livres.save(titre, isbn, annee, idAuteur);
                break;
            }
            case "2": {
                for (Livre l : livres.findAll()) {
                    voir(l);
                }
                break;
            }
            case "3": {
                long id = nombre("Id");
                Livre l = livres.findById(id);
                voir(l);
                break;
            }
            case "4": {
                String mot = lire("Titre");
                for (Livre l : livres.findByTitre(mot)) {
                    voir(l);
                }
                break;
            }
            case "5": {
                long id = nombre("Id");
                String titre = lire("Titre");
                String isbn = lire("ISBN");
                int annee = (int) nombre("Année");
                livres.update(id, titre, isbn, annee);
                break;
            }
            case "6": {
                long id = nombre("Id");
                livres.delete(id);
                break;
            }
            default:
                System.out.println("Choix inconnu.");
        }
    }
    void menuEmprunts() {
        System.out.println("1.Emprunter:");
        System.out.println("2.Lister:");
        System.out.println("3.Retourner:");
        System.out.println("4.En cours:");
        System.out.println("5.En retard:");
        System.out.println("6.Modifier:");
        System.out.println(("7.Supprimer:"));
        String choix = lire("Choix");

        switch (choix) {
            case "1": {
                long idLivre = nombre("Id livre");
                String nom = lire("Emprunteur");
                LocalDate debut = date("Date emprunt");
                LocalDate prevu = date("Retour prévu");
                emprunts.save(idLivre, nom, debut, prevu);
                break;
            }
            case "2": {
                for (Emprunt e : emprunts.findAll()) {
                    voir(e);
                }
                break;
            }
            case "3": {
                long id = nombre("Id emprunt");
                LocalDate retour = date("Date retour");
                emprunts.retourner(id, retour);
                break;
            }
            case "4": {
                for (Emprunt e : emprunts.enCours()) {
                    voir(e);
                }
                break;
            }
            case "5": {
                for (Emprunt e : emprunts.enRetard()) {
                    voir(e);
                }
                break;
            }
            case "6": {
                long id = nombre("Id emprunt");
                String nom = lire("Emprunteur");
                LocalDate prevu = date("Retour prévu");
                emprunts.update(id, nom, prevu);
                break;
            }
            case "7": {
                long id = nombre("Id emprunt");
                emprunts.delete(id);
                break;
            }
            default:
                System.out.println("Choix inconnu.");
        }
    }
}
