package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.TestFixtures;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model.Product;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Visibility;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
class ProductRepositoryIT {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ProductRepository repository;

    private User joshua;

    private Product hobbit;
    private Product phone;
    private Product hiddenPhone;

    @BeforeEach
    void setup() {
        joshua = entityManager.persist(TestFixtures.joshua().build());
        final var andre = entityManager.persist(TestFixtures.andre().build());
        entityManager.flush();
        hobbit = repository.save(TestFixtures.hobbit(joshua).build());
        hiddenPhone = repository.save(TestFixtures.phone(joshua).visibility(Visibility.HIDDEN)
                .build());
        phone = repository.save(TestFixtures.phone(andre).build());
    }

    @Test
    void findStockById_existingProduct_returnsStock() {
        final var result = repository.findStockById(hobbit.id());

        assertThat(result).isPresent().get().isEqualTo(hobbit.stock());
    }

    @Test
    void findStockById_nonExistingProduct_returnsEmptyOptional() {
        final var result = repository.findStockById(Long.MAX_VALUE);

        assertThat(result).isEmpty();
    }

    @Test
    void decrementStockById_validDecrement_reducesStockByGivenQuantity() {
        repository.decrementStockById(hobbit.id(), 3);

        entityManager.refresh(hobbit);
        assertThat(hobbit.stock()).isEqualTo(7);
    }

    @Test
    void detachUserByUserId_userWithOrders_detachesUser() {
        repository.detachUserAndArchiveByUserId(joshua.id());

        entityManager.refresh(hobbit);
        assertThat(hobbit.user()).isNull();
        assertThat(hobbit.visibility()).isEqualTo(Visibility.ARCHIVED);
    }

    @Test
    void findAll_filterByUserId_returnsOnlyUsersProducts() {
        final var spec = Specification.where(ProductSpecifications.hasUserId(joshua.id()));

        final var result = repository.findAll(spec);

        assertThat(result).hasSize(2)
                .extracting(Product::id)
                .containsExactlyInAnyOrder(hobbit.id(), hiddenPhone.id());
    }

    @Test
    void findAll_filterByCategory_returnsOnlyMatchingProducts() {
        final var spec = Specification.where(ProductSpecifications.hasCategory(hobbit.category()));

        final var result = repository.findAll(spec);

        assertThat(result).singleElement().extracting(Product::id).isEqualTo(hobbit.id());
    }

    @Test
    void findAll_filterByVisibility_returnsOnlyVisibleProducts() {
        final var spec = Specification.where(ProductSpecifications.hasVisibility(Visibility.VISIBLE));

        final var result = repository.findAll(spec);

        assertThat(result)
                .hasSize(2)
                .extracting(Product::id)
                .containsExactlyInAnyOrder(hobbit.id(), phone.id());
    }

    @Test
    void findAll_filterByDiscount_returnsOnlyDiscountedProducts() {
        hobbit.price(new BigDecimal("15"));
        final var spec = Specification.where(ProductSpecifications.hasDiscount(20));

        final var result = repository.findAll(spec);

        assertThat(result).singleElement().extracting(Product::id).isEqualTo(hobbit.id());
    }

    @Test
    void findAll_filterByUserIdAndVisibility_returnsIntersection() {
        final var spec = Specification
                .where(ProductSpecifications.hasUserId(joshua.id()))
                .and(ProductSpecifications.hasVisibility(Visibility.VISIBLE));

        final var result = repository.findAll(spec);

        assertThat(result).singleElement().extracting(Product::id).isEqualTo(hobbit.id());
    }

    @Test
    void findAll_nullFilters_areIgnored() {
        final var spec = Specification
                .where(ProductSpecifications.hasUserId(null))
                .and(ProductSpecifications.hasCategory(null))
                .and(ProductSpecifications.hasVisibility(null))
                .and(ProductSpecifications.hasDiscount(null));

        final var result = repository.findAll(spec);

        assertThat(result).hasSize(3);
    }
}
