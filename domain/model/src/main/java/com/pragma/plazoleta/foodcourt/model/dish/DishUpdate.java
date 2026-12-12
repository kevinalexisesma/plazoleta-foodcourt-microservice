package com.pragma.plazoleta.foodcourt.model.dish;

public record DishUpdate(Integer price, String description) {

    public boolean hasPrice() {
        return price != null;
    }

    public boolean hasDescription() {
        return description != null;
    }
}
