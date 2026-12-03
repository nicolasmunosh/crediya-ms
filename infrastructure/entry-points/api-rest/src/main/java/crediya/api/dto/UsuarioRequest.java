package crediya.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import crediya.model.user.User;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuarioRequest {
    @NotBlank
    private String nombres;

    @NotBlank
    private String apellidos;

    @JsonProperty("fecha_nacimiento")
    private LocalDate fechaNacimiento;

    private String direccion;

    private String telefono;

    @NotBlank
    @Email
    @JsonProperty("correo_electronico")
    private String correoElectronico;

    @NotNull
    @DecimalMin("0")
    @DecimalMax("15000000")
    @JsonProperty("salario_base")
    private BigDecimal salarioBase;

    public User toDomain() {
        return User.builder()
                .nombres(nombres)
                .apellidos(apellidos)
                .fechaNacimiento(fechaNacimiento)
                .direccion(direccion)
                .telefono(telefono)
                .correoElectronico(correoElectronico)
                .salarioBase(salarioBase)
                .build();
    }
}
