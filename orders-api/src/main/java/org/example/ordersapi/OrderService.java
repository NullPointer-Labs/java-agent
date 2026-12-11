package org.example.ordersapi;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orders;

    public OrderService(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional(readOnly = true)
    public List<OrderView> recent() {
        return orders.findRecent().stream()
                .map(this::toView)
                .toList();
    }

    private OrderView toView(Order order) {
        List<OrderView.ItemView> items = order.getItems().stream()
                .map(item -> new OrderView.ItemView(item.getSku(), item.getQuantity()))
                .toList();
        return new OrderView(order.getId(), order.getCustomer(), items);
    }
}
