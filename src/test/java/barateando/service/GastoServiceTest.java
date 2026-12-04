package barateando.service;

import barateando.persistence.entity.GastoEntity;
import barateando.persistence.entity.UsuarioEntity;
import barateando.persistence.entity.ViajeEntity;
import barateando.persistence.repository.GastoRepository;
import barateando.persistence.repository.UsuarioRepository;
import barateando.persistence.repository.ViajeRepository;
import barateando.security.AutenticacionUtil;
import barateando.web.dto.GastoDto;
import barateando.web.dto.GastoRequest;
import barateando.web.dto.GastoUpdate;
import barateando.web.exception.RecursoNoEncontradoException;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GastoServiceTest {
    @Test
    void getAllDevuelveSoloLosGastosDelUsuarioActual(){
       UsuarioEntity usuarioFalso = new UsuarioEntity();
       usuarioFalso.setId(1L);
       usuarioFalso.setNombre("Andres");

       UsuarioEntity usuarioActual = new UsuarioEntity();
       usuarioActual.setId(2L);
       usuarioActual.setNombre("Monica");

       ViajeEntity viajeFalso = new ViajeEntity();
       viajeFalso.setId(1L);
       viajeFalso.setNombre("Mexico");
       viajeFalso.getParticipantes().add(usuarioFalso);

       ViajeEntity viajeFalso2 = new ViajeEntity();
       viajeFalso2.setId(2L);
       viajeFalso2.setNombre("Honduras");
       viajeFalso2.getParticipantes().add(usuarioActual);

       GastoEntity gastoFalso = new GastoEntity();
       gastoFalso.setId(1L);
       gastoFalso.setViaje(viajeFalso);
       gastoFalso.setUsuario(usuarioFalso);

       GastoEntity gastoFalso2 = new GastoEntity();
       gastoFalso2.setId(2L);

       gastoFalso2.setViaje(viajeFalso2);
       gastoFalso2.setUsuario(usuarioActual);

       AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
       Mockito.when(autenticacionUtil.usuarioActual()).thenReturn(usuarioActual);

       GastoRepository repoFalso = Mockito.mock(GastoRepository.class);
       Mockito.when(repoFalso.findAll()).thenReturn(List.of(gastoFalso,gastoFalso2));

       GastoService service = new GastoService(repoFalso, null, null, autenticacionUtil);

       List<GastoDto> resultado = service.getAll();

       assertEquals(1, resultado.size());
       assertEquals(2L, resultado.get(0).id());



    }

    @Test
    void getDevuelveElGastoCuandoExiste() {
        UsuarioEntity usuarioFalso = new UsuarioEntity();
        usuarioFalso.setId(1L);
        usuarioFalso.setNombre("Ana");

        ViajeEntity viajeFalso = new ViajeEntity();
        viajeFalso.setId(1L);
        viajeFalso.setNombre("Colombia");
        viajeFalso.getParticipantes().add(usuarioFalso);

        GastoEntity gastoFalso = new GastoEntity();
        gastoFalso.setId(1L);
        gastoFalso.setMonto(new BigDecimal("100"));
        gastoFalso.setDescripcion("Cena");
        gastoFalso.setFechaGasto(LocalDate.now());
        gastoFalso.setUsuario(usuarioFalso);
        gastoFalso.setViaje(viajeFalso);

        AutenticacionUtil autenticacionFalso = Mockito.mock(AutenticacionUtil.class);
        Mockito.when(autenticacionFalso.usuarioActual()).thenReturn(usuarioFalso);


        GastoRepository repoFalso = Mockito.mock(GastoRepository.class);
        Mockito.when(repoFalso.findById(1L)).thenReturn(Optional.of(gastoFalso));

        GastoService service = new GastoService(repoFalso, null, null, autenticacionFalso);

        GastoDto resultado = service.get(1L);
        assertEquals("Ana", resultado.nombreUsuario());
    }

    @Test
    void getTiraExcepcionCuandoNoExiste() {
        GastoRepository repoFalso = Mockito.mock(GastoRepository.class);
        GastoService service = new GastoService(repoFalso, null, null, null);

        assertThrows(RecursoNoEncontradoException.class, () -> service.get(1L));

    }

    @Test
    void updateNotChangeWhenDescriptionIsNull(){
        GastoUpdate gasto = new GastoUpdate(
            new BigDecimal(200),
            null,
            null

        );

        GastoEntity gastoExistente = new GastoEntity();
        gastoExistente.setId(1L);
        gastoExistente.setMonto(new BigDecimal("100"));
        gastoExistente.setDescripcion("Cena");

        UsuarioEntity usuarioFalso = new UsuarioEntity();
        usuarioFalso.setId(1L);
        usuarioFalso.setNombre("Ana");
        gastoExistente.setUsuario(usuarioFalso);

        ViajeEntity viajeFalso = new ViajeEntity();
        viajeFalso.setId(1L);
        viajeFalso.setNombre("Alemania");
        viajeFalso.getParticipantes().add(usuarioFalso);

        gastoExistente.setViaje(viajeFalso);



        GastoRepository repoFalso = Mockito.mock(GastoRepository.class);
        Mockito.when(repoFalso.findById(1L)).thenReturn(Optional.of(gastoExistente));

        AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
        Mockito.when(autenticacionUtil.usuarioActual()).thenReturn(usuarioFalso);

        GastoService service = new GastoService(repoFalso, null, null, autenticacionUtil);

        GastoDto resultado = service.update(1L, gasto);
        assertEquals(new BigDecimal(200), resultado.monto());
        assertEquals("Cena", resultado.descripcion());



    }

    @Test
    void updateNotExist() {
        GastoUpdate gasto = new GastoUpdate(
                new BigDecimal(200),
                null,
                null

        );
        GastoRepository repoFalso = Mockito.mock(GastoRepository.class);
        GastoService service = new GastoService(repoFalso, null, null, null);

        assertThrows(RecursoNoEncontradoException.class, () -> service.update(1L, gasto));
    }

    @Test
    void updateTiraExcepcionCuandoUsuarioNoParticipa(){
        UsuarioEntity usuarioFalso = new UsuarioEntity();
        usuarioFalso.setId(1L);
        usuarioFalso.setNombre("Ana");

        UsuarioEntity usuarioActual = new UsuarioEntity();
        usuarioActual.setId(2L);
        usuarioActual.setNombre("Pedro");

        ViajeEntity viajeFalso = new ViajeEntity();
        viajeFalso.setId(1L);
        viajeFalso.setNombre("Colombia");
        viajeFalso.getParticipantes().add(usuarioFalso);

        GastoEntity gastoFalso = new GastoEntity();
        gastoFalso.setId(1L);
        gastoFalso.setMonto(new BigDecimal("100"));
        gastoFalso.setDescripcion("Cena");
        gastoFalso.setFechaGasto(LocalDate.now());
        gastoFalso.setUsuario(usuarioFalso);
        gastoFalso.setViaje(viajeFalso);

        GastoUpdate gastoUpdate = new GastoUpdate(
                new BigDecimal(200),
                null,
                null

        );

        GastoRepository repoFalso = Mockito.mock(GastoRepository.class);
        Mockito.when(repoFalso.findById(1L)).thenReturn(Optional.of(gastoFalso));

        AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
        Mockito.when(autenticacionUtil.usuarioActual()).thenReturn(usuarioActual);

        GastoService service = new GastoService(repoFalso, null, null, autenticacionUtil);

        assertThrows(RecursoNoEncontradoException.class, () -> service.update(1L, gastoUpdate));



    }

    @Test
    void crearGasto(){

        UsuarioEntity usuarioFalso = new UsuarioEntity();
        usuarioFalso.setId(1L);
        usuarioFalso.setNombre("Ana");

        ViajeEntity viajeFalso = new ViajeEntity();
        viajeFalso.setId(1L);
        viajeFalso.setNombre("noruega");

        GastoRequest newGasto = new GastoRequest(
                new BigDecimal(200),
                new String("viaje a noruega"),
                null,
                usuarioFalso.getId(),
                viajeFalso.getId()

        );

        GastoRepository repoFalso = Mockito.mock(GastoRepository.class);
        UsuarioRepository usuarioRepoFalso = Mockito.mock(UsuarioRepository.class);
        Mockito.when(usuarioRepoFalso.findById(1L)).thenReturn(Optional.of(usuarioFalso));
        ViajeRepository viajeRepoFalso = Mockito.mock(ViajeRepository.class);
        Mockito.when(viajeRepoFalso.findById(1L)).thenReturn(Optional.of(viajeFalso));
        GastoService service = new GastoService(repoFalso, usuarioRepoFalso, viajeRepoFalso, null);

        GastoDto resultado = service.create(newGasto);
        assertEquals(new BigDecimal(200), resultado.monto());
        assertEquals("Ana", resultado.nombreUsuario());



    }

    @Test
    void deleteGasto(){
        UsuarioEntity usuarioFalso = new UsuarioEntity();
        usuarioFalso.setId(1L);
        usuarioFalso.setNombre("Ana");

        ViajeEntity viajeFalso = new ViajeEntity();
        viajeFalso.setId(1L);
        viajeFalso.setNombre("España");
        viajeFalso.getParticipantes().add(usuarioFalso);

        GastoEntity gastoFalso = new GastoEntity();
        gastoFalso.setId(1L);
        gastoFalso.setMonto(new BigDecimal("100"));
        gastoFalso.setDescripcion("Cena");
        gastoFalso.setFechaGasto(LocalDate.now());
        gastoFalso.setUsuario(usuarioFalso);
        gastoFalso.setViaje(viajeFalso);

        GastoRepository repoFalso = Mockito.mock(GastoRepository.class);
        Mockito.when(repoFalso.findById(1L)).thenReturn(Optional.of(gastoFalso));

        AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
        Mockito.when(autenticacionUtil.usuarioActual()).thenReturn(usuarioFalso);

        GastoService service = new GastoService(repoFalso, null, null, autenticacionUtil);
        service.delete(1L);
        Mockito.verify(repoFalso).deleteById(1L);




    }


    @Test
    void deleteTiraExcepcionCuandoNoExiste(){
        GastoRepository repoFalso = Mockito.mock(GastoRepository.class);
        GastoService service = new GastoService(repoFalso, null, null, null);

        assertThrows(RecursoNoEncontradoException.class, () -> service.delete(1L));

    }

    @Test
    void deleteTiraExcepcionCuandoUsuarioNoParticipa(){
       UsuarioEntity usuarioFalso = new UsuarioEntity();
       usuarioFalso.setId(1L);
       usuarioFalso.setNombre("Ian");

       UsuarioEntity usuarioActual = new UsuarioEntity();
       usuarioActual.setId(2L);
       usuarioActual.setNombre("Ema");

       ViajeEntity viajeFalso = new ViajeEntity();
       viajeFalso.setId(1L);
       viajeFalso.setNombre("Dinamarca");
       viajeFalso.getParticipantes().add(usuarioFalso);

       GastoEntity gastoFalso = new GastoEntity();
       gastoFalso.setId(1L);
       gastoFalso.setViaje(viajeFalso);

       GastoRepository repoFalso = Mockito.mock(GastoRepository.class);
       Mockito.when(repoFalso.findById(1L)).thenReturn(Optional.of(gastoFalso));

       AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
       Mockito.when(autenticacionUtil.usuarioActual()).thenReturn(usuarioActual);

        GastoService service = new GastoService(repoFalso, null, null, autenticacionUtil);

        assertThrows(RecursoNoEncontradoException.class, () -> service.delete(1L));


    }

    @Test
    void getTiraExcepcionCuandoUsuarioNoParticipaDelGasto() {
        UsuarioEntity usuarioFalso = new UsuarioEntity();
        usuarioFalso.setId(1L);
        usuarioFalso.setNombre("Andres");

        UsuarioEntity usuarioActual = new UsuarioEntity();
        usuarioActual.setId(2L);
        usuarioActual.setNombre("Ana");

        ViajeEntity viajeFalso = new ViajeEntity();
        viajeFalso.setId(1L);
        viajeFalso.setNombre("islandia");
        viajeFalso.getParticipantes().add(usuarioFalso);

        GastoEntity gastoFalso = new GastoEntity();
        gastoFalso.setId(1L);
        gastoFalso.setViaje(viajeFalso);

        GastoRepository repoFalso = Mockito.mock(GastoRepository.class);
        Mockito.when(repoFalso.findById(1L)).thenReturn(Optional.of(gastoFalso));

        AutenticacionUtil autenticacionFalso = Mockito.mock(AutenticacionUtil.class);
        Mockito.when(autenticacionFalso.usuarioActual()).thenReturn(usuarioActual);

        GastoService service = new GastoService(repoFalso, null, null, autenticacionFalso);

        assertThrows(RecursoNoEncontradoException.class, () -> service.get(1L));



    }

}


