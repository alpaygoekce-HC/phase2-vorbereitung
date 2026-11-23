package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.service;

import de.haegerconsulting.joshuanoahfeld.onlineshop.common.TestFixtures;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.cart.repository.CartItemRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.order.repository.OrderRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.product.repository.ProductRepository;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.CreateUserCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.DeleteUserCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.GetAllUsersCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.GetUserCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.ReplaceUserCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.exception.UserNotFoundException;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.shared.Gender;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.model.User;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private UserService service;

    private User user;

    @BeforeEach
    void setup() {
        user = TestFixtures.joshua().id(1L).build();
    }

    @Test
    void create_validCommand_returnsCreatedUserId() {
        when(repository.save(any(User.class))).thenReturn(user);

        assertThat(service.create(new CreateUserCommand(
                user.firstName(),
                user.lastName(),
                user.dateOfBirth(),
                user.gender(),
                user.country(),
                user.job()
        ))).isEqualTo(user.id());
    }

    @Test
    void getAll_existingUsers_returnsAllUserResults() {
        when(repository.findAll(Pageable.unpaged())).thenReturn(new PageImpl<>(List.of(user)));

        final var result = service.getAll(new GetAllUsersCommand(Pageable.unpaged())).getContent();

        assertThat(result).hasSize(1);
        final var item = result.getFirst();
        assertThat(item.id()).isEqualTo(user.id());
        assertThat(item.firstName()).isEqualTo(user.firstName());
        assertThat(item.lastName()).isEqualTo(user.lastName());
        assertThat(item.dateOfBirth()).isEqualTo(user.dateOfBirth());
        assertThat(item.gender()).isEqualTo(user.gender());
        assertThat(item.country()).isEqualTo(user.country());
        assertThat(item.job()).isEqualTo(user.job());
    }

    @Test
    void getAll_noUsers_returnsEmptyList() {
        when(repository.findAll(Pageable.unpaged())).thenReturn(new PageImpl<>(List.of()));

        assertThat(service.getAll(new GetAllUsersCommand(Pageable.unpaged()))).isEmpty();
    }

    @Test
    void get_existingUser_returnsUserResult() {
        when(repository.findById(user.id())).thenReturn(Optional.of(user));

        final var result = service.get(new GetUserCommand(user.id()));
        assertThat(result.id()).isEqualTo(user.id());
        assertThat(result.firstName()).isEqualTo(user.firstName());
        assertThat(result.lastName()).isEqualTo(user.lastName());
        assertThat(result.dateOfBirth()).isEqualTo(user.dateOfBirth());
        assertThat(result.gender()).isEqualTo(user.gender());
        assertThat(result.country()).isEqualTo(user.country());
        assertThat(result.job()).isEqualTo(user.job());
    }

    @Test
    void get_userNotFound_throwsUserNotFoundException() {
        when(repository.findById(user.id())).thenReturn(Optional.empty());

        final var command = new GetUserCommand(user.id());
        assertThatExceptionOfType(UserNotFoundException.class)
                .isThrownBy(() -> service.get(command));
    }

    @Test
    void replace_existingUser_returnsReplacedUserId() {
        when(repository.findById(user.id())).thenReturn(Optional.of(user));

        final var command = new ReplaceUserCommand(
                user.id(),
                "André",
                "Feld",
                LocalDate.of(1970, Month.DECEMBER, 26),
                Gender.MAN,
                "DE",
                "Cloud Architect"
        );
        final var result = service.replace(command);

        assertThat(result).isEqualTo(user.id());
        assertThat(user.firstName()).isEqualTo(command.firstName());
        assertThat(user.lastName()).isEqualTo(command.lastName());
        assertThat(user.dateOfBirth()).isEqualTo(command.dateOfBirth());
        assertThat(user.gender()).isEqualTo(command.gender());
        assertThat(user.country()).isEqualTo(command.country());
        assertThat(user.job()).isEqualTo(command.job());
    }

    @Test
    void replace_userNotFound_throwsUserNotFoundException() {
        when(repository.findById(user.id())).thenReturn(Optional.empty());

        final var command = new ReplaceUserCommand(
                user.id(),
                user.firstName(),
                user.lastName(),
                user.dateOfBirth(),
                user.gender(),
                user.country(),
                user.job()
        );
        assertThatExceptionOfType(UserNotFoundException.class)
                .isThrownBy(() -> service.replace(command));
    }

    @Test
    void delete_existingUser_deletesUser() {
        final var id = user.id();
        when(repository.existsById(id)).thenReturn(true);

        service.delete(new DeleteUserCommand(id));

        verify(cartItemRepository).deleteAllByUserId(id);
        verify(orderRepository).detachUserByUserId(id);
        verify(productRepository).detachUserAndArchiveByUserId(id);
        verify(repository).deleteById(id);
    }

    @Test
    void delete_userNotFound_throwsUserNotFoundException() {
        when(repository.existsById(user.id())).thenReturn(false);

        final var command = new DeleteUserCommand(user.id());
        assertThatExceptionOfType(UserNotFoundException.class)
                .isThrownBy(() -> service.delete(command));
    }
}
