package crediya;

import crediya.model.user.gateways.UserRepository;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = MainApplication.class)
class UserRegistrationIntegrationTest {
    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    private RestTestClient client;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void shouldPersistUserAndRejectDuplicateEmail() {
        String email = "user-" + UUID.randomUUID() + "@example.com";
        String request = """
                {
                  "nombres": "Ana",
                  "apellidos": "Perez",
                  "fecha_nacimiento": "1990-05-20",
                  "direccion": "Calle 1",
                  "telefono": "3001234567",
                  "correo_electronico": "%s",
                  "salario_base": 2500000
                }
                """.formatted(email);

        client.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isCreated();

        assertTrue(userRepository.existsByCorreoElectronico(email));

        client.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isEqualTo(409);
    }

}
