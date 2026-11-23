package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.repository;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.TestFixtures;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.model.CartItem;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model.Product;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
class CartItemRepositoryIT {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CartItemRepository repository;

    private User joshua;
    private User andre;
    private Product hobbit;
    private Product phone;

    @BeforeEach
    void setup() {
        joshua = entityManager.persist(TestFixtures.joshua().build());
        andre = entityManager.persist(TestFixtures.andre().build());
        hobbit = entityManager.persist(TestFixtures.hobbit(joshua).build());
        phone = entityManager.persist(TestFixtures.phone(joshua).build());
        entityManager.flush();
    }

    @Test
    void existsByUserIdAndProductId_existingUserAndProduct_returnsTrue() {
        repository.save(new CartItem(joshua, hobbit, 1));

        assertThat(repository.existsByUserIdAndProductId(joshua.id(), hobbit.id())).isTrue();
    }

    @Test
    void existsByUserIdAndProductId_noMatchingCartItem_returnsFalse() {
        assertThat(repository.existsByUserIdAndProductId(joshua.id(), hobbit.id())).isFalse();
    }

    @Test
    void existsByUserIdAndProductId_differentUser_returnsFalse() {
        repository.save(new CartItem(andre, hobbit, 1));

        assertThat(repository.existsByUserIdAndProductId(joshua.id(), hobbit.id())).isFalse();
    }

    @Test
    void existsByUserIdAndProductId_differentProduct_returnsFalse() {
        repository.save(new CartItem(joshua, phone, 1));

        assertThat(repository.existsByUserIdAndProductId(joshua.id(), hobbit.id())).isFalse();
    }

    @Test
    void findAllByUserId_userWithMultipleItems_returnsAllItems() {
        repository.saveAll(List.of(
                new CartItem(joshua, hobbit, 1),
                new CartItem(joshua, phone, 1)
        ));

        assertThat(repository.findAllByUserId(joshua.id())).hasSize(2);
    }

    @Test
    void findAllByUserId_userWithNoItems_returnsEmptyList() {
        assertThat(repository.findAllByUserId(joshua.id())).isEmpty();
    }

    @Test
    void findAllByUserId_multipleUsers_returnsOnlyMatchingUsersItems() {
        repository.saveAll(List.of(
                new CartItem(joshua, hobbit, 1),
                new CartItem(andre, phone, 1)
        ));

        final var result = repository.findAllByUserId(joshua.id());

        assertThat(result).hasSize(1)
                .extracting(CartItem::user)
                .extracting(User::id)
                .containsExactly(joshua.id());
    }

    @Test
    void findAllByUserId_existingCartItem_returnsItemWithCorrectFields() {
        final var cartItem = repository.save(new CartItem(joshua, hobbit, 1));

        final var result = repository.findAllByUserId(joshua.id());

        assertThat(result).hasSize(1);
        assertThat(result.getFirst()).satisfies(i -> {
            assertThat(i.id()).isEqualTo(cartItem.id());
            assertThat(i.user().id()).isEqualTo(cartItem.user().id());
            assertThat(i.product().id()).isEqualTo(cartItem.product().id());
            assertThat(i.quantity()).isEqualTo(cartItem.quantity());
        });
    }

    @Test
    void deleteAllByUserId_existingCartItem_deletesItem() {
        repository.saveAll(List.of(
                new CartItem(joshua, hobbit, 1),
                new CartItem(joshua, phone, 1),
                new CartItem(andre, hobbit, 1)
        ));

        repository.deleteAllByUserId(joshua.id());

        assertThat(repository.findAllByUserId(joshua.id())).isEmpty();
        assertThat(repository.findAllByUserId(andre.id())).hasSize(1);
    }
}
