package com.crimedb.repositories;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface CrudRepository<T> {
    List<T> findAll() throws SQLException;
    Optional<T> findById(int id) throws SQLException;
    int save(T entity) throws SQLException;
    void update(T entity) throws SQLException;
}
