package com.formation.bibliotheque.service;

import com.formation.bibliotheque.config.JpaUtil;
import com.formation.bibliotheque.dao.JpaGenericDAO;
import com.formation.bibliotheque.entity.*;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

public class EnpruntService {
    // Une seule transaction pour l'emprunt ET le livre
    private void transaction(Consumer<EntityManager> action) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            action.accept(em);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
    private Emprunt chercher(EntityManager em, long id) {
        Emprunt e = em.find(Emprunt.class, id);
        if (e == null) throw new IllegalArgumentException("Emprunt introuvable.");
        return e;
    }
    private void verifier(String nom, LocalDate debut, LocalDate prevue) {
        AuteurService.obligatoire(nom);
        if (prevue.isBefore(debut) || debut.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Dates incohérentes.");
    }
    private StatutEmprunt statut(LocalDate prevue) {
        return prevue.isBefore(LocalDate.now()) ? StatutEmprunt.EN_RETARD : StatutEmprunt.EN_COURS;
    }
    public void save(long livreId, String nom, LocalDate debut, LocalDate prevue) {
        verifier(nom, debut, prevue);
        transaction(em -> {
            Livre l = em.find(Livre.class, livreId, LockModeType.PESSIMISTIC_WRITE);
            if (l == null) throw new IllegalArgumentException("Livre introuvable.");
            if (!l.isDisponible()) throw new IllegalArgumentException("Refusé : livre déjà emprunté.");
            l.setDisponible(false);
            em.persist(new Emprunt(null, debut, prevue, null, statut(prevue), nom, l));
        });
    }
    public void retourner(long id, LocalDate date) {
        transaction(em -> {
            Emprunt e = chercher(em, id);
            if (e.getDateRetourEffective() != null) throw new IllegalArgumentException("Déjà retourné.");
            if (date.isBefore(e.getDateEmprunt()) || date.isAfter(LocalDate.now()))
                throw new IllegalArgumentException("Date de retour incohérente.");
            e.setDateRetourEffective(date);
            e.setStatut(StatutEmprunt.RETOURNE);
            e.getLivre().setDisponible(true);
        });
    }
    // Règle : seul un emprunt non retourné est modifiable
    public void update(long id, String nom, LocalDate prevue) {
        transaction(em -> {
            Emprunt e = chercher(em, id);
            if (e.getDateRetourEffective() != null) throw new IllegalArgumentException("Emprunt clôturé.");
            verifier(nom, e.getDateEmprunt(), prevue);
            e.setNomEmprunteur(nom);
            e.setDateRetourPrevue(prevue);
            e.setStatut(statut(prevue));
        });
    }
    // Règle : seul un emprunt retourné peut être supprimé
    public void delete(long id) {
        transaction(em -> {
            Emprunt e = chercher(em, id);
            if (e.getDateRetourEffective() == null) throw new IllegalArgumentException("Retournez d'abord le livre.");
            em.remove(e);
        });
    }
    private void actualiserRetards() {
        transaction(em -> em.createQuery("update Emprunt e set e.statut = :s where e.dateRetourEffective is null and e.dateRetourPrevue < :j")
                .setParameter("s", StatutEmprunt.EN_RETARD).setParameter("j", LocalDate.now()).executeUpdate());
    }
    private List<Emprunt> liste(String condition) {
        actualiserRetards();
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("select e from Emprunt e join fetch e.livre " + condition, Emprunt.class).getResultList();
        } finally {
            em.close();
        }
    }
    public List<Emprunt> findAll() { return liste(""); }
    public List<Emprunt> enCours() { return liste("where e.dateRetourEffective is null"); }
    public List<Emprunt> enRetard() { return liste("where e.statut = com.formation.bibliotheque.entity.StatutEmprunt.EN_RETARD"); }
}
