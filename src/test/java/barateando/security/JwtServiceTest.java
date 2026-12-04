package barateando.security;

import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.Test;

import io.jsonwebtoken.security.SignatureException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class JwtServiceTest {

    @Test
    void generaTokenYExtraeElEmailCorrecto() {
        JwtService jwtService = new JwtService("un-secreto-de-prueba-bien-largo-para-hs256", 3600000L);

        String token = jwtService.generarToken("juan@mail.com");

        assertThat(jwtService.validarYObtenerEmail(token)).isEqualTo("juan@mail.com");
    }

    @Test
    void exceptionCuandoExpiroToken() {
        JwtService jwtService = new JwtService("un-secreto-de-prueba-bien-largo-para-hs256", -1000L);
        String token = jwtService.generarToken("juan@mail.com");
        assertThatThrownBy(() -> jwtService.validarYObtenerEmail(token)).isInstanceOf(ExpiredJwtException.class);

    }

    @Test
    void exceptionCuandoFirmaEsInvalida(){
        JwtService jwtService = new JwtService("un-secreto-de-prueba-bien-largo-para-hs256", 3600000L);
        String token = jwtService.generarToken("juan@mail.com");
        JwtService jwtService1 = new JwtService("un-secreto-de-prueb0-buen-largo-para-hs255", 3600000L);
        assertThatThrownBy(() -> jwtService1.validarYObtenerEmail(token)).isInstanceOf(SignatureException.class);


    }
}
