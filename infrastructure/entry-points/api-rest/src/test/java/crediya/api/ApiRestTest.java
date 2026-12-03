package crediya.api;

import crediya.model.user.User;
import crediya.model.user.exceptions.EmailAlreadyRegisteredException;
import crediya.model.user.exceptions.UserNotFoundException;
import crediya.usecase.user.UserUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = TestConfig.class)
class ApiRestTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserUseCase userUseCase;

    private RestTestClient client;

    @BeforeEach
    void setup() {
        reset(userUseCase);
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void shouldReturnValueFromUseCaseVersion1() {
        client.get()
                .uri("/api/usecase/path")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(String.class)
                .isEqualTo("Value from use case v1");
    }

    @Test
    void shouldRegisterUser() {
        User user = User.builder()
                .id(1L)
                .nombres("Ana María")
                .apellidos("Pérez López")
                .fechaNacimiento(LocalDate.of(1990, 5, 20))
                .direccion("Calle 1")
                .telefono("3001234567")
                .correoElectronico("ana@example.com")
                .salarioBase(new BigDecimal("2500000"))
                .build();
        when(userUseCase.register(any(User.class))).thenReturn(user);

        client.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                          "nombres": "Ana María",
                          "apellidos": "Pérez López",
                          "fecha_nacimiento": "1990-05-20",
                          "direccion": "Calle 1",
                          "telefono": "3001234567",
                          "correo_electronico": "ana@example.com",
                          "salario_base": 2500000
                        }
                        """)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(String.class)
                .value(body -> {
                    assertTrue(body.contains("\"nombres\":\"Ana María\""));
                    assertTrue(body.contains("\"apellidos\":\"Pérez López\""));
                    assertTrue(body.contains("\"fecha_nacimiento\":\"1990-05-20\""));
                    assertTrue(body.contains("\"correo_electronico\":\"ana@example.com\""));
                    assertTrue(body.contains("\"salario_base\":2500000"));
                });
    }

    @Test
    void shouldGetUserById() {
        User user = User.builder()
                .id(2L)
                .nombres("Ana María")
                .apellidos("Pérez López")
                .fechaNacimiento(LocalDate.of(1990, 5, 20))
                .direccion("Calle 1")
                .telefono("3001234567")
                .correoElectronico("ana@example.com")
                .salarioBase(new BigDecimal("2500000"))
                .build();
        when(userUseCase.findById(2L)).thenReturn(user);

        client.get()
                .uri("/api/v1/usuario/2")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(String.class)
                .value(body -> {
                    assertTrue(body.contains("\"id\":2"));
                    assertTrue(body.contains("\"nombres\":\"Ana María\""));
                });
    }

    @Test
    void shouldReturnNotFoundWhenUserIdDoesNotExist() {
        when(userUseCase.findById(2L)).thenThrow(new UserNotFoundException(2L));

        client.get()
                .uri("/api/v1/usuarios/2")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void shouldRejectInvalidUserData() {
        client.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                          "nombres": "",
                          "apellidos": "Pérez",
                          "correo_electronico": "correo-invalido",
                          "salario_base": 15000001
                        }
                        """)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void shouldRejectMissingRequiredData() {
        client.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{}")
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void shouldRejectNonNumericSalary() {
        client.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                          "nombres": "Ana",
                          "apellidos": "Pérez",
                          "correo_electronico": "ana@example.com",
                          "salario_base": "no es un número"
                        }
                        """)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void shouldReturnConflictWhenEmailIsAlreadyRegistered() {
        when(userUseCase.register(any(User.class)))
                .thenThrow(new EmailAlreadyRegisteredException());

        client.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                          "nombres": "Ana",
                          "apellidos": "Pérez",
                          "correo_electronico": "ana@example.com",
                          "salario_base": 2500000
                        }
                        """)
                .exchange()
                .expectStatus().isEqualTo(409);
    }

    @Test
    void shouldReturnNotFoundForInvalidPath() {
        client.get()
                .uri("/api/usecase/invalid")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isNotFound();
    }
}
