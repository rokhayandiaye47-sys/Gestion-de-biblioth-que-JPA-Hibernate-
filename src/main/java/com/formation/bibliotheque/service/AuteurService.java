package com.formation.bibliotheque.service;

import com.formation.bibliotheque.config.JpaUtil;
import com.formation.bibliotheque.dao.JpaGenericDAO;
import com.formation.bibliotheque.entity.Auteur;
import jakarta.persistence.EntityManager;

import java.util.List;

public class AuteurService {

    JpaGenericDAO<Auteur, Long> dao = new JpaGenericDAO<>(Auteur.class);

    static void obligatoire(String... valeurs) {
        for (String v : valeurs) {
            if (v == null || v.isBlank()) {
                throw new IllegalArgumentException("Champ obligatoire");
            }
        }
    }

    public void save(String nom, String prenom, String nationalite) {
        obligatoire(nom, prenom);

        Auteur aut = new Auteur();
        aut.setNom(nom);
        aut.setPrenom(prenom);
        aut.setNationalite(nationalite);

        dao.save(aut);
    }

    public Auteur findById(long id) {
        Auteur a = dao.findById(id);
        if (a == null) {
            throw new IllegalArgumentException("Auteur introuvable");
        }
        return a;
    }

    public List<Auteur> findAll() {
        return dao.findAll();
    }

    public void update(long id, String nom, String prenom, String nationalite) {
        obligatoire(nom, prenom);

        Auteur a = findById(id);
        a.setNom(nom);
        a.setPrenom(prenom);
        a.setNationalite(nationalite);

        dao.update(a);
    }

    public void delete(long id) {
        Auteur a = findById(id);

        EntityManager em = JpaUtil.getEntityManager();
        long nombreLivres = em
                .createQuery("select count(l) from Livre l where l.auteur.id = " + id, Long.class)
                .getSingleResult();
        em.close();

        if (nombreLivres > 0) {
            throw new IllegalArgumentException("Cet auteur a deja  des livres");
        }
        dao.delete(a);
    }
}