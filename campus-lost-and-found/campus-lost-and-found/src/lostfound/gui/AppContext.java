package lostfound.gui;

import lostfound.db.DataStore;
import lostfound.service.AuthService;
import lostfound.service.ClaimService;
import lostfound.service.ItemService;

/**
 * Holds the single DataStore and the services, so every screen
 * uses the same objects (simple dependency injection).
 */
public class AppContext {

    private final DataStore store;
    private final AuthService authService;
    private final ItemService itemService;
    private final ClaimService claimService;

    public AppContext(DataStore store) {
        this.store = store;
        this.authService = new AuthService(store);
        this.itemService = new ItemService(store);
        this.claimService = new ClaimService(store);
    }

    public DataStore getStore() { return store; }
    public AuthService auth() { return authService; }
    public ItemService items() { return itemService; }
    public ClaimService claims() { return claimService; }
}
