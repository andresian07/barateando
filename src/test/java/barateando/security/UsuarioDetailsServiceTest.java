package barateando.security;

import barateando.persistence.entity.UsuarioEntity;
import barateando.persistence.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class UsuarioDetailsServiceTest {
    @Test
    void loadUserByUsernameDevuelveUserDetailsCuandoElEmailExiste() {
        UsuarioEntity usuarioFalso = new UsuarioEntity();
        usuarioFalso.setEmail("andresian@gmail.com");
        usuarioFalso.setPassword("hash-falso-123");

        UsuarioRepository repoFalso = Mockito.mock(UsuarioRepository.class);
        Mockito.when(repoFalso.findByEmail("andresian@gmail.com")).thenReturn(Optional.of(usuarioFalso));

        UsuarioDetailsService service = new UsuarioDetailsService(repoFalso);
        UserDetails resultado = service.loadUserByUsername(usuarioFalso.getEmail());

        assertEquals("andresian@gmail.com",resultado.getUsername());
        assertEquals("hash-falso-123",resultado.getPassword());


    }

    @Test
    void loadUserByUsernameTiraExcepcionCuandoElEmailNoExiste(){
        UsuarioRepository repoFalso = Mockito.mock(UsuarioRepository.class);
        UsuarioDetailsService service = new UsuarioDetailsService(repoFalso);
        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("noexiste@gmail.com"));


    }
}

