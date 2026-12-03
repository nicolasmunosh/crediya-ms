package crediya.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import crediya.model.user.User;
import java.math.BigDecimal;
import java.time.LocalDate;

public record UsuarioResponse(
        Long id,
        String nombres,
        String apellidos,
        @JsonProperty("fecha_nacimiento") LocalDate fechaNacimiento,
        String direccion,
        String telefono,
        @JsonProperty("correo_electronico") String correoElectronico,
        @JsonProperty("salario_base") BigDecimal salarioBase
) {
    public static UsuarioResponse from(User user) {
        return new UsuarioResponse(
                user.getId(),
                user.getNombres(),
                user.getApellidos(),
                user.getFechaNacimiento(),
                user.getDireccion(),
                user.getTelefono(),
                user.getCorreoElectronico(),
                user.getSalarioBase()
        );
    }
}
