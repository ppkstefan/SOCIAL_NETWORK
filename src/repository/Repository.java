package repository;

import domain.Entity;
import domain.exceptions.ValidationException;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public interface Repository<ID, E extends Entity<ID>> {
    Optional<E> findOne(ID id);
    Iterable<E> findAll();
    Optional<E> save(E entity) throws ValidationException;
    Optional<E> delete(ID id);
    Optional<E> update(E entity) throws ValidationException;

     //filtreaza predicatele din repo
    default List<E> findAll(Predicate<E> filter) {
        return StreamSupport.stream(findAll().spliterator(), false)
                .filter(filter)
                .collect(Collectors.toList());
    }
}