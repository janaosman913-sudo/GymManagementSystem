/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gymmembershipmangmentsystem.admin.model;

/**
 *
 * @author user
 */


public class MembershipPlan {
    private String planId;
    private String planName;
    private double price;
    private int durationMonths;

    public MembershipPlan(String planId, String planName, double price, int durationMonths) {
        this.planId = planId;
        this.planName = planName;
        this.price = price;
        this.durationMonths = durationMonths;
    }

    public String getPlanId() { return planId; }
    public void setPlanId(String planId) { this.planId = planId; }

    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getDurationMonths() { return durationMonths; }
    public void setDurationMonths(int durationMonths) { this.durationMonths = durationMonths; }
}