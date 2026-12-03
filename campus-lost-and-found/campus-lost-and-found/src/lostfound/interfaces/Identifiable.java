package lostfound.interfaces;

/** Every stored record (user, item, claim) has a unique ID. */
public interface Identifiable {
    String getId();
}
