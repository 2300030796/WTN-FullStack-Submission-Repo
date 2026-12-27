package com.ecommerce.common.enums;

public enum DeliveryStage {
    ORDER_PLACED("Order Placed"),
    PAYMENT_CONFIRMED("Payment Confirmed"),
    PROCESSING("Processing"),
    SHIPPED("Shipped"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    private final String label;

    DeliveryStage(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
