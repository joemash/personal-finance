package com.finance.repository;

import java.util.List;
import java.util.Optional;

/*
Repository provides reusable, generic behaviour.

This interface defines operations that most repositories will need, regardless of the entity.

For example:
- Account repository
- Customer repository
- Transaction repository
- Payment repository
You don't want to rewrite these methods for every entity.
Each repository inherits the common operations but can introduce entity-specific operations.
*/
public interface Repository<T, ID> {
    void save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    //  existsById becomes a cheap SELECT EXISTS(...), while findById(...).isPresent()
    //  loads and maps the whole row only to throw it away. Spring Data includes existsById for that reason.
    boolean existsById(ID id);
}