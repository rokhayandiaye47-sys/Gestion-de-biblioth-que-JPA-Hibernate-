package com.formation.bibliotheque.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JpaUtil {
    private static EntityManagerFactory emf = Persistence.
            createEntityManagerFactory("ISIUnit");

    public static EntityManager getEntityManager(){

        return emf.createEntityManager();
    }


}
