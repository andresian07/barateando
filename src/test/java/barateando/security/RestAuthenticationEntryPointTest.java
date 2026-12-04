package barateando.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.BadCredentialsException;

import java.io.PrintWriter;

import static org.mockito.Mockito.*;

class RestAuthenticationEntryPointTest {

    @Test
    void devuelve401YBodyJson() throws Exception {
        RestAuthenticationEntryPoint entryPoint = new RestAuthenticationEntryPoint();

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        AuthenticationException authException = new BadCredentialsException("credenciales invalidas");

        PrintWriter writer = mock(PrintWriter.class);
        when(response.getWriter()).thenReturn(writer);

        entryPoint.commence(request, response, authException);

        Mockito.verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        Mockito.verify(writer).write("{\"error\":\"No autenticado\"}");
    }
}