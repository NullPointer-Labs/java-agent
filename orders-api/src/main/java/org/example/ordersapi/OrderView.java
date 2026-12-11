package org.example.ordersapi;

import java.util.List;

public record OrderView(Long id, String customer, List<ItemView> items) {

    public record ItemView(String sku, int quantity) {

    }

}
