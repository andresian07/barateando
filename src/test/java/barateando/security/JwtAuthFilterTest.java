package barateando.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class JwtAuthFilterTest  {

    @BeforeEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }


    @Test
    void noAuth() throws Exception   {
        FilterChain filter = mock(FilterChain.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);

        when(request.getHeader("Authorization")).thenReturn(null);

        JwtService jwtService = mock(JwtService.class);
        UsuarioDetailsService usuarioDetailsService = mock(UsuarioDetailsService.class);

        JwtAuthFilter jwtAuthFilter = new JwtAuthFilter(jwtService, usuarioDetailsService);
        jwtAuthFilter.doFilterInternal(request, response, filter);

        Mockito.verify(filter).doFilter(request, response);
    }

    @Test
    void TokenValido() throws Exception {
        FilterChain filter = mock(FilterChain.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);

        when(request.getHeader("Authorization")).thenReturn("Bearer tokenFalso");

        JwtService jwtService = mock(JwtService.class);
        when(jwtService.validarYObtenerEmail("tokenFalso")).thenReturn("test@mail.com");

        UsuarioDetailsService usuarioDetailsService = mock(UsuarioDetailsService.class);
        UserDetails userDetails = mock(UserDetails.class);
        when(usuarioDetailsService.loadUserByUsername("test@mail.com")).thenReturn(userDetails);

        JwtAuthFilter jwtAuthFilter = new JwtAuthFilter(jwtService, usuarioDetailsService);
        jwtAuthFilter.doFilterInternal(request, response, filter);

        var authentication = SecurityContextHolder.getContext().getAuthentication();
        assertEquals(userDetails, authentication.getPrincipal());

    }

    @Test
    void TokenInvalido() throws Exception{
        FilterChain filter = mock(FilterChain.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);

        when(request.getHeader("Authorization")).thenReturn("Bearer tokenFalso");

        JwtService jwtService = mock(JwtService.class);
        when(jwtService.validarYObtenerEmail("tokenFalso")).thenThrow(new JwtException("invalido"));

        JwtAuthFilter jwtAuthFilter = new JwtAuthFilter(jwtService, mock(UsuarioDetailsService.class));
        jwtAuthFilter.doFilterInternal(request, response, filter);

        var authentication = SecurityContextHolder.getContext().getAuthentication();
        assertNull(authentication);
    }

}
