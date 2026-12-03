package crediya.api;

import crediya.api.dto.UsuarioRequest;
import crediya.api.dto.UsuarioResponse;
import crediya.usecase.user.UserUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class ApiRest {

    private final UserUseCase userUseCase;

    @GetMapping(path = {"/v1/usuarios/{id}", "/v1/usuario/{id}"})
    public ResponseEntity<UsuarioResponse> getUserById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(UsuarioResponse.from(userUseCase.findById(id)));
    }

    @PostMapping(path = "/v1/usuarios", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UsuarioResponse> registerUser(@Valid @RequestBody UsuarioRequest request) {
        UsuarioResponse response = UsuarioResponse.from(userUseCase.register(request.toDomain()));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

}
