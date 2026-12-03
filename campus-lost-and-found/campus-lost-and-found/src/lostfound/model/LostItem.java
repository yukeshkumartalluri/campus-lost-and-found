package lostfound.model;

import java.time.LocalDate;

/** An item a student has LOST. The owner may offer a reward. */
public class LostItem extends Item {

    private double reward;   // in AED, 0 = no reward

    public LostItem(String id, String name, Category category, String description,
                    String location, LocalDate date, String reporterId,
                    ItemStatus status, double reward) {
        super(id, name, category, description, location, date, reporterId, status);
        this.reward = reward;
    }

    @Override
    public String getType() {
        return "LOST";
    }

    @Override
    public String getExtraDetail() {
        return reward > 0 ? String.format("Reward: AED %.0f", reward) : "No reward";
    }

    /** You cannot "claim" a lost report - you wait for someone to find it. */
    @Override
    public boolean isClaimable() {
        return false;
    }

    public double getReward() { return reward; }
    public void setReward(double reward) { this.reward = reward; }
}
