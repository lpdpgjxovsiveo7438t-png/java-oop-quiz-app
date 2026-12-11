package quiz.repository;

/**
 * Contract for domain objects that can be persisted as CSV rows by ID.
 */
public interface Storable {
    String getId();

    String toCsv();
}
