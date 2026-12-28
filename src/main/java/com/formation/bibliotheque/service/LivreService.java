package com.formation.bibliotheque.service;

import com.formation.bibliotheque.config.JpaUtil;
import com.formation.bibliotheque.dao.JpaGenericDAO;
import com.formation.bibliotheque.entity.*;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;

public class LivreService {
    JpaGenericDAO<Livre, Long> dao = new JpaGenericDAO<>(Livre.class);
    AuteurService auteurs = new AuteurService();

    private <R> List<R> requete(String jpql, Class<R> type, Object... params) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<R> q = em.createQuery(jpql, type);
            for (int i = 0; i < params.length; i++) q.setParameter(i + 1, params[i]);
            return q.getResultList();
        } finally {
            em.close();
        }
    }
    public Livre findById(long id) {
        List<Livre> r = requete("select l from Livre l join fetch l.auteur where l.id = ?1", Livre.class, id);
        if (r.isEmpty()) throw new IllegalArgumentException("Livre introuvable.");
        return r.get(0);
    }
    public List<Livre> findAll() {
        return requete("select l from Livre l join fetch l.auteur", Livre.class);
    }
    public List<Livre> findByTitre(String mot) {
        return requete("select l from Livre l join fetch l.auteur where lower(l.titre) like ?1",
                Livre.class, "%" + mot.toLowerCase() + "%");
    }
    private void verifier(String titre, String isbn, int annee, Long id) {
        AuteurService.obligatoire(titre, isbn);
        if (annee < 1 || annee > LocalDate.now().getYear()) throw new IllegalArgumentException("Année invalide.");
        if (requete("select l from Livre l where l.isbn = ?1", Livre.class, isbn)
                .stream().anyMatch(l -> !l.getId().equals(id)))
            throw new IllegalArgumentException("ISBN déjà utilisé.");
    }
    public void save(String titre, String isbn, int annee, long auteurId) {
        verifier(titre, isbn, annee, null);
        Livre l = new Livre();
        l.setTitre(titre); l.setIsbn(isbn); l.setAnneePublication(annee);
        l.setAuteur(auteurs.findById(auteurId));
        dao.save(l);
    }
    public void update(long id, String titre, String isbn, int annee) {
        Livre l = findById(id);
        verifier(titre, isbn, annee, id);
        l.setTitre(titre); l.setIsbn(isbn); l.setAnneePublication(annee);
        dao.update(l);
    }
    public void delete(long id) {
        Livre l = findById(id);
        if (!requete("select e from Emprunt e where e.livre.id = ?1", Emprunt.class, id).isEmpty())
            throw new IllegalArgumentException("Ce livre a des emprunts.");
        dao.delete(l);
    }
    /** N+1 : observer les requêtes affichées dans la console. */
    public void afficher(boolean joinFetch) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            String jpql = joinFetch ? "select l from Livre l join fetch l.auteur" : "select l from Livre l";
            for (Livre l : em.createQuery(jpql, Livre.class).getResultList())
                System.out.println(l.getTitre() + " - " + l.getAuteur().getNom());
        } finally {
            em.close();
        }
    }
}
