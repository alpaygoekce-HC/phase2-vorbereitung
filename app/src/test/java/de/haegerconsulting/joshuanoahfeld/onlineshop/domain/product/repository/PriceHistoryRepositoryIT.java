package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.TestFixtures;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model.PriceHistoryEntry;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model.Product;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
class PriceHistoryRepositoryIT {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PriceHistoryRepository repository;

    private User joshua;

    private Product hobbit;

    private PriceHistoryEntry first;

    private PriceHistoryEntry second;

    @BeforeEach
    void setup() {
        joshua = entityManager.persist(TestFixtures.joshua().build());
        hobbit = entityManager.persist(TestFixtures.hobbit(joshua).build());
        entityManager.flush();
        first = repository.save(new PriceHistoryEntry(hobbit, new BigDecimal("20")));
        second = repository.save(new PriceHistoryEntry(hobbit, new BigDecimal("10")));
        entityManager.getEntityManager().createQuery("""
            update PriceHistoryEntry p
            set p.createdAt = :ts
            where p.id = :id
        """)
                .setParameter("ts", Instant.now().minus(30, ChronoUnit.DAYS))
                .setParameter("id", first.id()).executeUpdate();
        entityManager.clear();
    }

    @Test
    void findAll_noFilter_returnsAll() {
        final var spec = Specification.where(PriceHistorySpecifications.hasProductId(hobbit.id()));

        final var result = repository.findAll(spec);

        assertThat(result)
                .hasSize(2)
                .extracting(PriceHistoryEntry::id)
                .containsExactlyInAnyOrder(first.id(), second.id());
    }

    @Test
    void findAll_filterByDays_returnsOnlyMatchingEntries() {
        final var spec = Specification
                .where(PriceHistorySpecifications.hasProductId(hobbit.id())
                .and(PriceHistorySpecifications.wasCreatedWithinDays(10)));

        final var result = repository.findAll(spec);

        assertThat(result).hasSize(1).extracting(PriceHistoryEntry::id).containsExactly(second.id());
    }
}
