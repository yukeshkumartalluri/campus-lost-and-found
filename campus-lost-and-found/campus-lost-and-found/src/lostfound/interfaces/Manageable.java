package lostfound.interfaces;

/**
 * Users who can moderate the system (verify claims, delete reports).
 * Only Admin implements this interface, so the GUI can check
 * "user instanceof Manageable" to decide which dashboard to open.
 */
public interface Manageable {

    boolean canVerifyClaims();

    boolean canDeleteItems();
}
