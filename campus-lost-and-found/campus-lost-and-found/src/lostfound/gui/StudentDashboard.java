package lostfound.gui;

import lostfound.model.User;

import java.awt.Color;

/** Dashboard shown to students. Inherits header, tabs and status bar from BaseDashboard. */
public class StudentDashboard extends BaseDashboard {

    private ItemBrowserPanel browser;
    private ReportItemPanel reportPanel;

    public StudentDashboard(AppContext ctx, User user) {
        super(ctx, user);
    }

    @Override
    protected void buildTabs() {
        browser = new ItemBrowserPanel(this, false);
        reportPanel = new ReportItemPanel(this);
        addTab("  Browse & Search  ", browser);
        addTab("  Report an Item  ", reportPanel);
        addTab("  My Reports & Claims  ", new MyActivityPanel(this));
    }

    @Override
    protected Color headerColor() {
        return UIStyle.PRIMARY;
    }

    public ItemBrowserPanel getBrowser() {
        return browser;
    }

    public ReportItemPanel getReportPanel() {
        return reportPanel;
    }
}
