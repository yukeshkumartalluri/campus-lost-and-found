package lostfound.gui;

import lostfound.model.User;

import java.awt.Color;

/** Dashboard shown to administrators (users that implement Manageable). */
public class AdminDashboard extends BaseDashboard {

    private ClaimsReviewPanel claimsPanel;
    private ItemBrowserPanel browser;

    public AdminDashboard(AppContext ctx, User user) {
        super(ctx, user);
    }

    @Override
    protected void buildTabs() {
        claimsPanel = new ClaimsReviewPanel(this);
        browser = new ItemBrowserPanel(this, true);
        addTab("  Overview  ", new AdminOverviewPanel(this));
        addTab("  Verify Claims  ", claimsPanel);
        addTab("  Manage Items  ", browser);
        addTab("  Users  ", new UsersPanel(this));
    }

    @Override
    protected Color headerColor() {
        return new Color(38, 50, 56);   // darker header so admins notice the mode
    }

    public ClaimsReviewPanel getClaimsPanel() {
        return claimsPanel;
    }

    public ItemBrowserPanel getBrowser() {
        return browser;
    }
}
