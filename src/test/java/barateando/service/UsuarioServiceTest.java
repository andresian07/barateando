package barateando.service;

import barateando.persistence.entity.UsuarioEntity;
import barateando.persistence.repository.UsuarioRepository;
import barateando.security.AutenticacionUtil;
import barateando.web.dto.UsuarioDto;
import barateando.web.dto.UsuarioRequest;
import barateando.web.dto.UsuarioUpdate;
import barateando.web.exception.RecursoNoEncontradoException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class UsuarioServiceTest {
   @Test
   void buscarPorIdDevuelveElUsuarioCuandoExiste(){
       UsuarioEntity usuarioFalso = new UsuarioEntity();
       usuarioFalso.setId(1L);
       usuarioFalso.setNombre("Andres");
       usuarioFalso.setEmail("andres@gmail.com");

       UsuarioRepository repoFalso = Mockito.mock(UsuarioRepository.class);
       Mockito.when(repoFalso.findById(1L)).thenReturn(Optional.of(usuarioFalso));
       PasswordEncoder encoderFalso = Mockito.mock(PasswordEncoder.class);
       AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);

       UsuarioService service = new UsuarioService(repoFalso, encoderFalso, autenticacionUtil);
       UsuarioDto resultado = service.buscarPorId(1L);
       assertEquals("Andres", resultado.nombre());
   }

   @Test
   void buscarPorIdTiraExcepcionCuandoNoExiste(){
       UsuarioRepository repoFalso = Mockito.mock(UsuarioRepository.class);
       PasswordEncoder encoderFalso = Mockito.mock(PasswordEncoder.class);
       AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);

       UsuarioService service = new UsuarioService(repoFalso, encoderFalso, autenticacionUtil);
       assertThrows(RecursoNoEncontradoException.class, () -> service.buscarPorId(1L));

   }

   @Test
   void crearUsuario(){
       UsuarioRequest newUsuario = new UsuarioRequest("Andres","andres@gmail.com", "password123");
       UsuarioRepository repoFalso = Mockito.mock(UsuarioRepository.class);
       PasswordEncoder encoderFalso = Mockito.mock(PasswordEncoder.class);
       AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
       Mockito.when(encoderFalso.encode(Mockito.anyString())).thenReturn("hashFalso");
       UsuarioService service = new UsuarioService(repoFalso, encoderFalso, autenticacionUtil);
       UsuarioDto resultado = service.crear(newUsuario);

       assertEquals("Andres", resultado.nombre());
       assertEquals("andres@gmail.com", resultado.email());
   }

   @Test
   void updateUsuarioPropioFunciona(){
       UsuarioUpdate usuarioUpdate = new UsuarioUpdate("Andres", null, null);
       UsuarioEntity usuarioExistente = new UsuarioEntity();
       usuarioExistente.setId(1L);
       usuarioExistente.setNombre("Pedro");
       usuarioExistente.setEmail("pedro@gmail.com");

       UsuarioEntity usuarioActual = new UsuarioEntity();
       usuarioActual.setId(1L);
       usuarioActual.setNombre("Juan");
       usuarioActual.setEmail("juan@gmail.com");

       AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
       Mockito.when(autenticacionUtil.usuarioActual()).thenReturn(usuarioActual);

       UsuarioRepository repoFalso = Mockito.mock(UsuarioRepository.class);
       Mockito.when(repoFalso.findById(1L)).thenReturn(Optional.of(usuarioExistente));
       PasswordEncoder encoderFalso = Mockito.mock(PasswordEncoder.class);
       UsuarioService service = new UsuarioService(repoFalso, encoderFalso, autenticacionUtil);
       UsuarioDto resultado = service.update(1L,usuarioUpdate);
       assertEquals("Andres",resultado.nombre());
       assertEquals("pedro@gmail.com",resultado.email());

   }

   @Test
   void updateSobreOtroUsuario(){
       UsuarioUpdate usuarioUpdate = new UsuarioUpdate("Andres", null, null);
       UsuarioEntity usuarioExistente = new UsuarioEntity();
       usuarioExistente.setId(1L);
       usuarioExistente.setNombre("Pedro");
       usuarioExistente.setEmail("pedro@gmail.com");

       UsuarioEntity usuarioActual = new UsuarioEntity();
       usuarioActual.setId(2L);
       usuarioActual.setNombre("Juan");
       usuarioActual.setEmail("juan@gmail.com");

       AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
       Mockito.when(autenticacionUtil.usuarioActual()).thenReturn(usuarioActual);

       UsuarioRepository repoFalso = Mockito.mock(UsuarioRepository.class);
       Mockito.when(repoFalso.findById(1L)).thenReturn(Optional.of(usuarioExistente));
       PasswordEncoder encoderFalso = Mockito.mock(PasswordEncoder.class);
       UsuarioService service = new UsuarioService(repoFalso, encoderFalso, autenticacionUtil);
       assertThrows(RecursoNoEncontradoException.class, () -> service.update(1L, usuarioUpdate) );

   }


   @Test
   void updateNotExist(){
       UsuarioUpdate usuarioUpdate = new UsuarioUpdate("Andres", null, null);
       UsuarioRepository repoFalso = Mockito.mock(UsuarioRepository.class);
       PasswordEncoder encoderFalso = Mockito.mock(PasswordEncoder.class);
       AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
       UsuarioService service = new UsuarioService(repoFalso, encoderFalso, autenticacionUtil);
       assertThrows(RecursoNoEncontradoException.class, () -> service.update(1L, usuarioUpdate) );
   }

   @Test
   void  eliminarUsuarioPropioFunciona(){
       UsuarioEntity usuarioExistente = new UsuarioEntity();
       usuarioExistente.setId(1L);
       usuarioExistente.setNombre("Pedro");
       usuarioExistente.setEmail("pedro@gmail.com");

       UsuarioEntity usuarioActual = new UsuarioEntity();
       usuarioActual.setId(1L);
       usuarioActual.setNombre("Juan");
       usuarioActual.setEmail("juan@gmail.com");

       AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
       Mockito.when(autenticacionUtil.usuarioActual()).thenReturn(usuarioActual);

       UsuarioRepository repoFalso = Mockito.mock(UsuarioRepository.class);
       Mockito.when(repoFalso.findById(1L)).thenReturn(Optional.of(usuarioExistente));
       PasswordEncoder encoderFalso = Mockito.mock(PasswordEncoder.class);
       UsuarioService service = new UsuarioService(repoFalso, encoderFalso, autenticacionUtil);
       service.eliminar(1L);
       Mockito.verify(repoFalso).deleteById(1L);
   }

   @Test
   void elimarUsuarioDiferente(){
       UsuarioEntity usuarioExistente = new UsuarioEntity();
       usuarioExistente.setId(1L);
       usuarioExistente.setNombre("Pedro");
       usuarioExistente.setEmail("pedro@gmail.com");

       UsuarioEntity usuarioActual = new UsuarioEntity();
       usuarioActual.setId(2L);
       usuarioActual.setNombre("Juan");
       usuarioActual.setEmail("juan@gmail.com");

       AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
       Mockito.when(autenticacionUtil.usuarioActual()).thenReturn(usuarioActual);

       UsuarioRepository repoFalso = Mockito.mock(UsuarioRepository.class);
       Mockito.when(repoFalso.findById(1L)).thenReturn(Optional.of(usuarioExistente));
       PasswordEncoder encoderFalso = Mockito.mock(PasswordEncoder.class);
       UsuarioService service = new UsuarioService(repoFalso, encoderFalso, autenticacionUtil);
       assertThrows(RecursoNoEncontradoException.class, () -> service.eliminar(1L) );
   }

    @Test
    void deleteTiraExcepcionCuandoNoExiste(){
        UsuarioRepository repoFalso = Mockito.mock(UsuarioRepository.class);
        PasswordEncoder encoderFalso = Mockito.mock(PasswordEncoder.class);
        AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
        UsuarioService service = new UsuarioService(repoFalso, encoderFalso, autenticacionUtil);

        assertThrows(RecursoNoEncontradoException.class, () -> service.eliminar(1L));

    }


}
