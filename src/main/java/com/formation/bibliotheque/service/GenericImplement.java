package com.formation.bibliotheque.service;

import java.util.List;

public interface GenericImplement<T, ID> {
    void save (T entity);
    void update(T entity);
    void delete(T entity);
    T findById(long id);
    List<T> findAll();
}
