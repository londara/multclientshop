package com.flowershop.order.entity;

/** Lowercase names, because the database stores them this way. */
public enum OrderStatus {
    pending("រង់ចាំ"),
    preparing("កំពុងរៀបចំ"),
    delivering("កំពុងដឹកជញ្ជូន"),
    completed("បានបញ្ចប់"),
    cancelled("បានបោះបង់");

    private final String khmer;

    OrderStatus(String khmer) { this.khmer = khmer; }

    /** For messages. The database and the JSON use the English name. */
    public String khmer() { return khmer; }

    public boolean canMoveTo(OrderStatus next) {
        return switch (this) {
            case pending    -> next == preparing  || next == cancelled;
            case preparing  -> next == delivering || next == cancelled;
            case delivering -> next == completed  || next == cancelled;
            case completed, cancelled -> false;
        };
    }
}
