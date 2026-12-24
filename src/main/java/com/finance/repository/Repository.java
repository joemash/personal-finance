package com.finance.repository;

import java.util.List;
import java.util.Optional;

public interface Repository<T, ID> {
    void save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    // I choose this instead of findById(...).isPresent(). as this is more readable and less complex
    boolean existsById(ID id);
}