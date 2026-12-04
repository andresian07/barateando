package barateando.security;

import barateando.persistence.entity.UsuarioEntity;
import barateando.persistence.repository.UsuarioRepository;
import barateando.web.exception.NoAutenticadoException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AutenticacionUtilTest {

    @AfterEach
    void limpiarContexto() {
            SecurityContextHolder.clearContext();
    }

    @Test
    void conUsuarioAutenticado_devuelveElUsuarioEntityCorrecto() {
        UsuarioRepository repoFalso = Mockito.mock(UsuarioRepository.class);
        UserDetails userDetailsFalso = User.builder()
                .username("andresian@gmail.com")
                .password("admin1234")
                .authorities(Collections.emptyList()
                )
                .build();
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                userDetailsFalso, null, userDetailsFalso.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UsuarioEntity usuarioEsperado = new UsuarioEntity();
        usuarioEsperado.setEmail("andresian@gmail.com");
        Mockito.when(repoFalso.findByEmail(userDetailsFalso.getUsername())).thenReturn(Optional.of(usuarioEsperado));

        AutenticacionUtil autenticacionUtil = new AutenticacionUtil(repoFalso);
        UsuarioEntity resultado = autenticacionUtil.usuarioActual();
        assertEquals(usuarioEsperado, resultado);
    }

    @Test
    void sinUsuarioAutenticado_lanzaExcepcion() {
        UsuarioRepository repoFalso = Mockito.mock(UsuarioRepository.class);
        AutenticacionUtil autenticacionUtil = new AutenticacionUtil(repoFalso);
        assertThrows(NoAutenticadoException.class, () ->  autenticacionUtil.usuarioActual());
    }
}
