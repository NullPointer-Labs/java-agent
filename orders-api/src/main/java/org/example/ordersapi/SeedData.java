package org.example.ordersapi;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Configuration
public class SeedData {

    @Bean
    CommandLineRunner seed(OrderRepository orders) {
        return args -> {
            if (orders.count() > 0) {
                return;
            }
            Instant now = Instant.now();
            for (int i = 0; i < 100; i++) {
                Order order = new Order("customer-" + i, now.minus(i, ChronoUnit.MINUTES));
                for (int j = 0; j < 3; j++) {
                    order.add(new OrderItem(order, "sku-" + (i * 3 + j), j + 1));
                }
                orders.save(order);
            }
        };
    }
}
