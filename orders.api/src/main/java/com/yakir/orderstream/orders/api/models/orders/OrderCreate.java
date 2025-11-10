package com.yakir.orderstream.orders.api.models.orders;


import com.yakir.orderstream.orders.common.Item;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class OrderCreate {

    @NotEmpty
    private List<@Valid Item> items;

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }
}
