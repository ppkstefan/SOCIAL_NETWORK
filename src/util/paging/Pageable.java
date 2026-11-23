package util.paging;

/**
 * Represents pagination parameters (page number and page size).
 */
public class Pageable {
    private final int pageNumber;
    private final int pageSize;

    /**
     * Constructs a Pageable object.
     *
     * @param pageNumber the zero-based page index
     * @param pageSize   the size of the page to be returned
     */
    public Pageable(int pageNumber, int pageSize) {
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    /**
     * @return the zero-based page index
     */
    public int getPageNumber() {
        return pageNumber;
    }

    /**
     * @return the number of elements per page
     */
    public int getPageSize() {
        return pageSize;
    }
}