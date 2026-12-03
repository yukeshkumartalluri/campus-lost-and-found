package lostfound.db;

import lostfound.interfaces.Identifiable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Generic in-memory collection of records, keyed by ID.
 * T is bounded: it must implement Identifiable (bounded generics).
 */
public class Repository<T extends Identifiable> {

    private final List<T> records = new ArrayList<>();

    public void add(T record) {
        records.add(record);
    }

    public Optional<T> findById(String id) {
        for (T r : records) {
            if (r.getId().equals(id)) {
                return Optional.of(r);
            }
        }
        return Optional.empty();
    }

    public boolean removeById(String id) {
        return records.removeIf(r -> r.getId().equals(id));
    }

    public List<T> getAll() {
        return Collections.unmodifiableList(records);
    }

    public void clear() {
        records.clear();
    }

    public int size() {
        return records.size();
    }
}
