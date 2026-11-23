package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.repository;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.TestFixtures;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.model.Order;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.model.OrderItem;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
class OrderItemRepositoryIT {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private OrderItemRepository repository;

    private Product hobbit;
    private Product phone;
    private Order orderA;
    private Order orderB;

    @BeforeEach
    void setup() {
        final var user = entityManager.persist(TestFixtures.joshua().build());
        hobbit = entityManager.persist(TestFixtures.hobbit().build());
        phone = entityManager.persist(TestFixtures.phone().build());
        orderA = entityManager.persist(new Order(user));
        orderB = entityManager.persist(new Order(user));
        entityManager.flush();
    }

    @Test
    void findAllByOrderId_orderWithNoItems_returnsEmptyList() {
        assertThat(repository.findAllByOrderId(orderA.id())).isEmpty();
    }

    @Test
    void findAllByOrderId_orderWithItems_returnsItems() {
        entityManager.persist(new OrderItem(orderA, hobbit, 1));
        entityManager.persist(new OrderItem(orderA, phone, 2));
        entityManager.flush();

        assertThat(repository.findAllByOrderId(orderA.id())).hasSize(2);
    }

    @Test
    void findAllByOrderId_multipleOrders_returnsOnlyMatchingOrdersItems() {
        repository.saveAll(List.of(
                new OrderItem(orderA, hobbit, 1),
                new OrderItem(orderB, phone, 1)
        ));

        final var result = repository.findAllByOrderId(orderA.id());

        assertThat(result).hasSize(1)
                .extracting(OrderItem::order)
                .extracting(Order::id)
                .containsExactly(orderA.id());
    }

    @Test
    void findAllByOrderId_existingOrderItem_returnsItemWithCorrectFields() {
        final var orderItem = repository.save(new OrderItem(orderA, hobbit, 1));

        final var result = repository.findAllByOrderId(orderA.id());

        assertThat(result).hasSize(1);
        assertThat(result.getFirst()).satisfies(i -> {
            assertThat(i.id()).isEqualTo(orderItem.id());
            assertThat(i.order().id()).isEqualTo(orderItem.order().id());
            assertThat(i.product().id()).isEqualTo(orderItem.product().id());
            assertThat(i.quantity()).isEqualTo(orderItem.quantity());
        });
    }
}
