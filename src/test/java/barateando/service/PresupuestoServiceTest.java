package barateando.service;

import barateando.persistence.entity.PresupuestoEntity;
import barateando.persistence.entity.UsuarioEntity;
import barateando.persistence.entity.ViajeEntity;
import barateando.persistence.repository.PresupuestoRepository;
import barateando.persistence.repository.UsuarioRepository;
import barateando.persistence.repository.ViajeRepository;
import barateando.security.AutenticacionUtil;
import barateando.web.dto.PresupuestoDto;
import barateando.web.dto.PresupuestoRequest;
import barateando.web.dto.PresupuestoUpdate;
import barateando.web.exception.RecursoNoEncontradoException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PresupuestoServiceTest {

    @Test
    void getDevuelveElPresupuestoCuandoExiste() {
        UsuarioEntity usuarioFalso = new UsuarioEntity();
        usuarioFalso.setId(1L);
        usuarioFalso.setNombre("Andres");

        ViajeEntity viajeFalso = new ViajeEntity();
        viajeFalso.setId(1L);
        viajeFalso.getParticipantes().add(usuarioFalso);

        PresupuestoEntity presupuestoFalso = new PresupuestoEntity();
        presupuestoFalso.setId(1L);
        presupuestoFalso.setMontoPresupuesto(new BigDecimal("1000"));
        presupuestoFalso.setViaje(viajeFalso);

        PresupuestoRepository presupuestoRepoFalso = Mockito.mock(PresupuestoRepository.class);
        Mockito.when(presupuestoRepoFalso.findById(1L)).thenReturn(Optional.of(presupuestoFalso));
        AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
        Mockito.when(autenticacionUtil.usuarioActual()).thenReturn(usuarioFalso);

        PresupuestoService service = new PresupuestoService(presupuestoRepoFalso, null, autenticacionUtil);

        PresupuestoDto resultado = service.get(1L);
        assertEquals(new BigDecimal("1000"), resultado.montoPresupuesto());
    }

    @Test
    void getTiraExcepcionCuandoNoExiste() {
        AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
        PresupuestoRepository presupuestoRepoFalso = Mockito.mock(PresupuestoRepository.class);
        PresupuestoService service = new PresupuestoService(presupuestoRepoFalso, null, autenticacionUtil);

        assertThrows(RecursoNoEncontradoException.class, () -> service.get(1L));
    }

    @Test
    void getAllDevuelveSoloLosPresupuestosDelUsuarioActual(){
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

        PresupuestoEntity presupuestoFalso = new PresupuestoEntity();
        presupuestoFalso.setId(1L);
        presupuestoFalso.setMontoPresupuesto(new BigDecimal("1000"));
        presupuestoFalso.setViaje(viajeFalso);

        PresupuestoEntity presupuestoFalso2 = new PresupuestoEntity();
        presupuestoFalso2.setId(2L);
        presupuestoFalso2.setMontoPresupuesto(new BigDecimal("2000"));
        presupuestoFalso2.setViaje(viajeFalso2);

        AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
        Mockito.when(autenticacionUtil.usuarioActual()).thenReturn(usuarioActual);

        PresupuestoRepository repoFalso = Mockito.mock(PresupuestoRepository.class);
        Mockito.when(repoFalso.findAll()).thenReturn(List.of(presupuestoFalso,presupuestoFalso2));

        PresupuestoService service = new PresupuestoService(repoFalso, null, autenticacionUtil);

        List<PresupuestoDto> resultado = service.getAll();

        assertEquals(1, resultado.size());
        assertEquals(2L, resultado.get(0).id());



    }

    @Test
    void updateNotChangeWhenMontoIsNull() {
        PresupuestoUpdate update = new PresupuestoUpdate(null);

        UsuarioEntity usuarioFalso = new UsuarioEntity();
        usuarioFalso.setId(1L);
        usuarioFalso.setNombre("Emma");

        ViajeEntity viajeFalso = new ViajeEntity();
        viajeFalso.setId(1L);
        viajeFalso.getParticipantes().add(usuarioFalso);

        PresupuestoEntity presupuestoExistente = new PresupuestoEntity();
        presupuestoExistente.setId(1L);
        presupuestoExistente.setMontoPresupuesto(new BigDecimal("1000"));
        presupuestoExistente.setViaje(viajeFalso);

        PresupuestoRepository presupuestoRepoFalso = Mockito.mock(PresupuestoRepository.class);
        Mockito.when(presupuestoRepoFalso.findById(1L)).thenReturn(Optional.of(presupuestoExistente));
        AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
        Mockito.when(autenticacionUtil.usuarioActual()).thenReturn(usuarioFalso);

        PresupuestoService service = new PresupuestoService(presupuestoRepoFalso, null,autenticacionUtil);

        PresupuestoDto resultado = service.update(1L, update);
        assertEquals(new BigDecimal("1000"), resultado.montoPresupuesto());
    }

    @Test
    void updateTiraExcepcionCuandoNoExiste() {
        AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
        PresupuestoUpdate update = new PresupuestoUpdate(new BigDecimal("500"));
        PresupuestoRepository presupuestoRepoFalso = Mockito.mock(PresupuestoRepository.class);
        PresupuestoService service = new PresupuestoService(presupuestoRepoFalso, null, autenticacionUtil);

        assertThrows(RecursoNoEncontradoException.class, () -> service.update(1L, update));
    }

    @Test
    void deletePresupuesto() {
        UsuarioEntity usuarioFalso = new UsuarioEntity();
        usuarioFalso.setId(1L);
        usuarioFalso.setNombre("Pedro");

        ViajeEntity viajeFalso = new ViajeEntity();
        viajeFalso.setId(1L);
        viajeFalso.setNombre("Escocia");
        viajeFalso.getParticipantes().add(usuarioFalso);

        PresupuestoEntity presupuestoFalso = new PresupuestoEntity();
        presupuestoFalso.setId(1L);
        presupuestoFalso.setMontoPresupuesto(new BigDecimal("1000"));
        presupuestoFalso.setViaje(viajeFalso);

        AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
        Mockito.when(autenticacionUtil.usuarioActual()).thenReturn(usuarioFalso);
        PresupuestoRepository repoFalso = Mockito.mock(PresupuestoRepository.class);
        Mockito.when(repoFalso.findById(1L)).thenReturn(Optional.of(presupuestoFalso));

        PresupuestoService service = new PresupuestoService(repoFalso, null, autenticacionUtil);
        service.delete(1L);

        Mockito.verify(repoFalso).deleteById(1L);
    }

    @Test
    void deleteTiraExcepcionCuandoNoExiste() {
        UsuarioEntity usuarioFalso = new UsuarioEntity();
        usuarioFalso.setId(1L);
        usuarioFalso.setNombre("Pedro");

        ViajeEntity viajeFalso = new ViajeEntity();
        viajeFalso.setId(1L);
        viajeFalso.setNombre("Escocia");
        viajeFalso.getParticipantes().add(usuarioFalso);

        AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
        Mockito.when(autenticacionUtil.usuarioActual()).thenReturn(usuarioFalso);
        PresupuestoRepository presupuestoRepoFalso = Mockito.mock(PresupuestoRepository.class);
        PresupuestoService service = new PresupuestoService(presupuestoRepoFalso, null, autenticacionUtil);

        assertThrows(RecursoNoEncontradoException.class, () -> service.delete(1L));
    }

    // TODO: crearPresupuesto()
    @Test
    void crearPresupuesto(){
        ViajeEntity viajeFalso = new ViajeEntity();
        viajeFalso.setId(1L);
        PresupuestoRequest newPresupuesto = new PresupuestoRequest(new BigDecimal(1000),1L);
        PresupuestoRepository repoFalso = Mockito.mock(PresupuestoRepository.class);
        ViajeRepository viajeRepoFalso = Mockito.mock(ViajeRepository.class);
        Mockito.when(viajeRepoFalso.findById(1L)).thenReturn(Optional.of(viajeFalso));
        AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
        PresupuestoService service = new PresupuestoService(repoFalso,viajeRepoFalso,autenticacionUtil);
        PresupuestoDto resultado = service.crear(newPresupuesto);
        assertEquals(new BigDecimal(1000), resultado.montoPresupuesto());

    }

    @Test
    void crearTiraExcepcionCuandoViajeNoExiste(){
        AutenticacionUtil autenticacionUtil = Mockito.mock(AutenticacionUtil.class);
        PresupuestoRequest newPresupuesto = new PresupuestoRequest(new BigDecimal(1000),1L);
        ViajeRepository viajeFalso = Mockito.mock(ViajeRepository.class);
        PresupuestoRepository presupuestoFalso = Mockito.mock(PresupuestoRepository.class);
        PresupuestoService service = new PresupuestoService(presupuestoFalso, viajeFalso,autenticacionUtil);
        assertThrows(RecursoNoEncontradoException.class, () -> service.crear(newPresupuesto));

    }

}
