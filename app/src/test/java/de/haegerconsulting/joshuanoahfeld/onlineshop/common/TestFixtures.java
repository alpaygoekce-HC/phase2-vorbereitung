package de.haegerconsulting.joshuanoahfeld.onlineshop.common;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Category;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.model.Product;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.shared.Visibility;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.shared.Gender;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.model.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;

public final class TestFixtures {

    public static ProductBuilder hobbit() {
        return hobbit(null);
    }

    public static ProductBuilder hobbit(final User user) {
        return new ProductBuilder(user)
                .name("The Hobbit")
                .category(Category.BOOKS)
                .price(new BigDecimal("20"))
                .stock(10);
    }

    public static ProductBuilder phone() {
        return phone(null);
    }

    public static ProductBuilder phone(final User user) {
        return new ProductBuilder(user)
                .name("iPhone 17")
                .category(Category.ELECTRONICS)
                .price(new BigDecimal("949"))
                .stock(5);
    }

    public static UserBuilder joshua() {
        return new UserBuilder()
                .firstName("Joshua")
                .lastName("Feld")
                .dateOfBirth(LocalDate.of(2001, Month.NOVEMBER, 20))
                .gender(Gender.MAN)
                .country("DE")
                .job("IT-Consultant");
    }

    public static UserBuilder andre() {
        return new UserBuilder()
                .firstName("André")
                .lastName("Feld")
                .dateOfBirth(LocalDate.of(1970, Month.DECEMBER, 26))
                .gender(Gender.MAN)
                .country("DE")
                .job("Cloud Architect");
    }

    public static final class ProductBuilder {

        private Long id;
        private final User user;
        private String name = "The Hobbit";
        private Category category = Category.BOOKS;
        private BigDecimal price = new BigDecimal("20");
        private Integer stock = 10;
        private Visibility visibility = Visibility.VISIBLE;

        public ProductBuilder(final User user) {
            this.user = user;
        }

        public ProductBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        public ProductBuilder name(final String name) {
            this.name = name;
            return this;
        }

        public ProductBuilder category(final Category category) {
            this.category = category;
            return this;
        }

        public ProductBuilder price(final BigDecimal price) {
            this.price = price;
            return this;
        }

        public ProductBuilder stock(final Integer stock) {
            this.stock = stock;
            return this;
        }

        public ProductBuilder visibility(final Visibility visibility) {
            this.visibility = visibility;
            return this;
        }

        public Product build() {
            final var result = new Product(user, name, category, price, stock, visibility);
            if (id != null) {
                result.id(id);
            }
            return result;
        }
    }

    public static final class UserBuilder {

        private Long id;
        private String firstName = "Joshua";
        private String lastName = "Feld";
        private LocalDate dateOfBirth = LocalDate.of(2001, Month.NOVEMBER, 20);
        private Gender gender = Gender.MAN;
        private String country = "DE";
        private String job = "IT-Consultant";

        public UserBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        public UserBuilder firstName(final String firstName) {
            this.firstName = firstName;
            return this;
        }

        public UserBuilder lastName(final String lastName) {
            this.lastName = lastName;
            return this;
        }

        public UserBuilder dateOfBirth(final LocalDate dateOfBirth) {
            this.dateOfBirth = dateOfBirth;
            return this;
        }

        public UserBuilder gender(final Gender gender) {
            this.gender = gender;
            return this;
        }

        public UserBuilder country(final String country) {
            this.country = country;
            return this;
        }

        public UserBuilder job(final String job) {
            this.job = job;
            return this;
        }

        public User build() {
            final var result = new User(firstName, lastName, dateOfBirth, gender, country, job);
            if (id != null) {
                result.id(id);
            }
            return result;
        }
    }
}
