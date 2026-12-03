package lostfound.interfaces;

/**
 * Objects that can be matched against a search keyword typed by the user.
 */
public interface Searchable {

    /** Returns true if this object matches the given keyword. */
    boolean matches(String keyword);

    /** Default helper: a blank keyword matches everything. */
    default boolean matchesOrBlank(String keyword) {
        return keyword == null || keyword.trim().isEmpty() || matches(keyword.trim());
    }
}
