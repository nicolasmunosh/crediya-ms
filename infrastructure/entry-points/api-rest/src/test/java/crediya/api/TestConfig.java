package crediya.api;

import crediya.usecase.user.UserUseCase;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.mockito.Mockito;

@Configuration
@EnableAutoConfiguration
@EnableWebMvc
@Import({ApiRest.class, ApiExceptionHandler.class})
public class TestConfig {
    @Bean
    public UserUseCase userUseCase() {
        return Mockito.mock(UserUseCase.class);
    }
}