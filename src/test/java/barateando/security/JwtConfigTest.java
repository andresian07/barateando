package barateando.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class JwtConfigTest {
    @Value("${jwt.secret}") private String secret;
    @Value("${jwt.expiration-ms}")
    private Long expiration;


    @Test
    void elSecretoNoEstaVacio() {
        assertThat(secret).isNotBlank();

    }

    @Test
    void laExpiracionEsUnaHoraEnMilisegundos() {
        // TODO: comprobá que el valor inyectado sea exactamente
        // 1 hora expresada en milisegundos (no hardcodees "3600000",
        // calculalo: 60 * 60 * 1000, para que quede claro de dónde sale)
        assertThat(expiration).isEqualTo(60*60*1000);
    }
}
