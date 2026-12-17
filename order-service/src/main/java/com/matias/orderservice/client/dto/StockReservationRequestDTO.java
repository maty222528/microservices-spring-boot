package com.matias.orderservice.client.dto;


public class StockReservationRequestDTO {

    private Integer quantity;

    public StockReservationRequestDTO(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}