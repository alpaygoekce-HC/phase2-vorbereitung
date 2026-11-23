package de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.controller;

import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.CreateUserCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.DeleteUserCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.GetAllUsersCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.GetUserCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.ReplaceUserCommand;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.command.UserResult;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.dto.CreateUserDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.dto.ReplaceUserDto;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.shared.Gender;
import de.haegerconsulting.joshuanoahfeld.onlineshop.domain.user.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@WebMvcTest(UserController.class)
@AutoConfigureRestTestClient
class UserControllerTest {

    @Autowired
    private RestTestClient client;

    @MockitoBean
    private UserService service;

    @AfterEach
    void teardown() {
        verifyNoMoreInteractions(service);
    }

    @Test
    void post_returnsCreatedWithLocationHeader() {
        when(service.create(any())).thenReturn(1L);

        final var dto = new CreateUserDto(
                "Joshua",
                "Feld",
                LocalDate.of(2001, Month.NOVEMBER, 20),
                Gender.MAN,
                "DE",
                "IT-Consultant"
        );
        client.post()
                .uri("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().location("http://localhost/users/1")
                .expectBody().isEmpty();

        final var captor = ArgumentCaptor.forClass(CreateUserCommand.class);
        verify(service).create(captor.capture());
        final var command = captor.getValue();
        assertThat(command.firstName()).isEqualTo(dto.firstName());
        assertThat(command.lastName()).isEqualTo(dto.lastName());
        assertThat(command.dateOfBirth()).isEqualTo(dto.dateOfBirth());
        assertThat(command.gender()).isEqualTo(dto.gender());
        assertThat(command.country()).isEqualTo(dto.country());
        assertThat(command.job()).isEqualTo(dto.job());
    }

    @Test
    void getAll_returnsOkWithPageBody() {
        when(service.getAll(any())).thenReturn(new PageImpl<>(List.of(new UserResult(
                1L,
                "Joshua",
                "Feld",
                LocalDate.of(2001, Month.NOVEMBER, 20),
                Gender.MAN,
                "DE",
                "IT-Consultant"
        ))));

        client.get()
                .uri("/users")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                        .jsonPath("$.content[0].id").isEqualTo(1L)
                        .jsonPath("$.content.length()").isEqualTo(1)
                        .jsonPath("$.totalElements").isEqualTo(1);

        final var captor = ArgumentCaptor.forClass(GetAllUsersCommand.class);
        verify(service).getAll(captor.capture());
        assertThat(captor.getValue().pageable()).isNotNull();
    }

    @Test
    void get_returnsOkWithUserBody() {
        when(service.get(any())).thenReturn(new UserResult(
                1L,
                "Joshua",
                "Feld",
                LocalDate.of(2001, Month.NOVEMBER, 20),
                Gender.MAN,
                "DE",
                "IT-Consultant"
        ));

        client.get()
                .uri("/users/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.id").isEqualTo(1L);

        final var captor = ArgumentCaptor.forClass(GetUserCommand.class);
        verify(service).get(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(1L);
    }

    @Test
    void replace_returnsNoContentWithLocationHeader() {
        when(service.replace(any())).thenReturn(1L);

        final var dto = new ReplaceUserDto(
                "Joshua",
                "Feld",
                LocalDate.of(2001, Month.NOVEMBER, 20),
                Gender.MAN,
                "DE",
                "IT-Consultant"
        );
        client.put()
                .uri("/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .exchange()
                .expectStatus().isNoContent()
                .expectHeader().location("http://localhost/users/1")
                .expectBody().isEmpty();

        final var captor = ArgumentCaptor.forClass(ReplaceUserCommand.class);
        verify(service).replace(captor.capture());
        final var command = captor.getValue();
        assertThat(command.firstName()).isEqualTo(dto.firstName());
        assertThat(command.lastName()).isEqualTo(dto.lastName());
        assertThat(command.dateOfBirth()).isEqualTo(dto.dateOfBirth());
        assertThat(command.gender()).isEqualTo(dto.gender());
        assertThat(command.country()).isEqualTo(dto.country());
        assertThat(command.job()).isEqualTo(dto.job());
    }

    @Test
    void delete_returnsNoContent() {
        doNothing().when(service).delete(any());

        client.delete()
                .uri("/users/1")
                .exchange()
                .expectStatus().isNoContent();

        final var captor = ArgumentCaptor.forClass(DeleteUserCommand.class);
        verify(service).delete(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(1L);
    }
}
