package barateando.service;

import barateando.persistence.entity.UsuarioEntity;
import barateando.security.AutenticacionUtil;
import barateando.web.exception.RecursoNoEncontradoException;

import barateando.persistence.entity.PresupuestoEntity;
import barateando.persistence.entity.ViajeEntity;
import barateando.persistence.repository.PresupuestoRepository;
import barateando.persistence.repository.ViajeRepository;
import barateando.web.dto.PresupuestoDto;
import barateando.web.dto.PresupuestoRequest;
import barateando.web.dto.PresupuestoUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PresupuestoService {
    private final PresupuestoRepository presupuestoRepository;
    private final ViajeRepository viajeRepository;
    private final AutenticacionUtil autenticacionUtil;

    public PresupuestoDto get(Long id){
        UsuarioEntity usuarioActual = autenticacionUtil.usuarioActual();
        PresupuestoEntity presupuesto = this.presupuestoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Presupuesto no encontrado: " + id));

        boolean esParticipante = presupuesto.getViaje().getParticipantes().stream()
                .anyMatch(p -> p.getId().equals(usuarioActual.getId()));

        if (!esParticipante) {
            throw new RecursoNoEncontradoException("Presupuesto no encontrado: " + id);
        }

        return toDto(presupuesto);
    }

    public List<PresupuestoDto> getAll(){
        UsuarioEntity usuarioActual = autenticacionUtil.usuarioActual();

        return this.presupuestoRepository.findAll().stream().filter(presupuesto -> presupuesto.getViaje().getParticipantes()
                .stream().anyMatch(p -> p.getId().equals(usuarioActual.getId())))
                .map(this::toDto).toList();
    }

    public PresupuestoDto crear(PresupuestoRequest request){
        ViajeEntity viaje = this.viajeRepository.findById(request.idViaje())
                .orElseThrow(() -> new RecursoNoEncontradoException("no se encontro el viaje: " + request.idViaje()));
        PresupuestoEntity newPresupuesto = new PresupuestoEntity();
        newPresupuesto.setMontoPresupuesto(request.montoPresupuesto());
        newPresupuesto.setViaje(viaje);
        this.presupuestoRepository.save(newPresupuesto);
        return toDto(newPresupuesto);

    }

    public PresupuestoDto update(Long id, PresupuestoUpdate presupuesto){
        PresupuestoEntity existente = presupuestoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("no se encontro el presupuesto: " + id));

        UsuarioEntity usuarioActual = autenticacionUtil.usuarioActual();

        boolean esParticipante = existente.getViaje().getParticipantes().stream()
                .anyMatch(p -> p.getId().equals(usuarioActual.getId()));

        if (!esParticipante) {
            throw new RecursoNoEncontradoException("Presupuesto no encontrado: " + id);
        }


        if (presupuesto.montoPresupuesto() != null){
            existente.setMontoPresupuesto(presupuesto.montoPresupuesto());
        }
        this.presupuestoRepository.save(existente);
        return toDto(existente);


    }

    public void delete(Long id){
        PresupuestoEntity presupuesto = this.presupuestoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Presupuesto no encontrado " + id));

        UsuarioEntity usuarioActual = autenticacionUtil.usuarioActual();

        boolean esParticipante = presupuesto.getViaje().getParticipantes().stream()
                .anyMatch(p -> p.getId().equals(usuarioActual.getId()));

        if (!esParticipante) {
            throw new RecursoNoEncontradoException("Presupuesto no encontrado: " + id);
        }

        this.presupuestoRepository.deleteById(id);
    }

    public PresupuestoDto toDto(PresupuestoEntity presupuesto){
        return new PresupuestoDto(
                presupuesto.getId(),
                presupuesto.getMontoPresupuesto(),
                presupuesto.getViaje().getId()
        );
    }

}
