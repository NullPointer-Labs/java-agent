package org.example.ordersapi;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @Query("select o from Order o order by o.createdAt desc")
    List<Order> findRecent();

    @Query("select distinct o from Order o left join fetch o.items order by o.createdAt desc")
    List<Order> findRecentWithItems();
}
