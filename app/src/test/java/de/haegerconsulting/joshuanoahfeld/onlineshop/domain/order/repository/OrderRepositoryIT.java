package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.repository;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.model.User;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.shared.Gender;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.Month;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
class OrderRepositoryIT {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private OrderRepository repository;

    private User userA;
    private User userB;

    @BeforeEach
    void setup() {
        userA = entityManager.persist(new User(
                "Joshua",
                "Feld",
                LocalDate.of(2001, Month.NOVEMBER, 20),
                Gender.MAN,
                "DE",
                "IT-Consultant"
        ));
        userB = entityManager.persist(new User(
                "André",
                "Feld",
                LocalDate.of(1970, Month.DECEMBER, 26),
                Gender.MAN,
                "DE",
                "Cloud Architect"
        ));
        entityManager.flush();
    }

    @Test
    void findAllByUserId_userWithNoOrders_returnsEmptyList() {
        assertThat(repository.findAllByUserId(userA.id(), Pageable.unpaged())).isEmpty();
    }

    @Test
    void findAllByUserId_userWithOrders_returnsOrders() {
        entityManager.persist(new Order(userA));
        entityManager.persist(new Order(userA));
        entityManager.flush();

        assertThat(repository.findAllByUserId(userA.id(), Pageable.unpaged())).hasSize(2);
    }

    @Test
    void findAllByUserId_multipleUsers_returnsOnlyMatchingUsersOrders() {
        entityManager.persist(new Order(userA));
        entityManager.persist(new Order(userB));
        entityManager.flush();

        final var result = repository.findAllByUserId(userA.id(), Pageable.unpaged());

        assertThat(result).hasSize(1)
                .extracting(Order::user)
                .extracting(User::id)
                .containsExactly(userA.id());
    }

    @Test
    void detachUserByUserId_userWithOrders_detachesUser() {
        final var order = entityManager.persist(new Order(userA));
        entityManager.flush();

        repository.detachUserByUserId(userA.id());

        entityManager.refresh(order);
        assertThat(order.user()).isNull();
    }
}
