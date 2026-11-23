package repository;

import domain.Entity;
import util.paging.Page;
import util.paging.Pageable;

/**
 * Repository extension supporting paginated queries.
 *
 * @param <ID> the type of the entity identifier
 * @param <E>  the type of the entity
 */
public interface PagingRepository<ID, E extends Entity<ID>> extends Repository<ID, E> {

    /**
     * Retrieves a specific page of entities.
     *
     * @param pageable the pagination parameters (page number and page size)
     * @return a Page containing the requested entities and total element count
     */
    Page<E> findAllOnPage(Pageable pageable);
}