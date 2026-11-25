package com.nibm.mothercare.pregnantmother;

public class DeliveryInfo {
    private int motherId;
    private String expectedDeliveryDate; // ISO date string
    private String status; // e.g., "pending", "delivered"

    public DeliveryInfo() {}

    public DeliveryInfo(int motherId, String expectedDeliveryDate, String status) {
        this.motherId = motherId;
        this.expectedDeliveryDate = expectedDeliveryDate;
        this.status = status;
    }

    public int getMotherId() { return motherId; }
    public void setMotherId(int motherId) { this.motherId = motherId; }

    public String getExpectedDeliveryDate() { return expectedDeliveryDate; }
    public void setExpectedDeliveryDate(String expectedDeliveryDate) { this.expectedDeliveryDate = expectedDeliveryDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
