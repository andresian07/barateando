package barateando.service;

import barateando.security.AutenticacionUtil;
import barateando.web.exception.RecursoNoEncontradoException;

import barateando.persistence.entity.UsuarioEntity;
import barateando.persistence.repository.UsuarioRepository;
import barateando.web.dto.UsuarioDto;
import barateando.web.dto.UsuarioRequest;
import barateando.web.dto.UsuarioUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AutenticacionUtil autenticacionUtil;

    public UsuarioDto crear(UsuarioRequest usuario) {
        UsuarioEntity newUsuario = new UsuarioEntity();
        newUsuario.setNombre(usuario.nombre());
        newUsuario.setEmail(usuario.email());
        newUsuario.setPassword(passwordEncoder.encode(usuario.password()));
        this.usuarioRepository.save(newUsuario);
        return toDto(newUsuario);
    }

    public UsuarioDto buscarPorId(Long id) {
        UsuarioEntity usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + id));
        return toDto(usuario);
    }

    public List<UsuarioDto> listar() {
        return usuarioRepository.findAll().stream().map(this::toDto).toList();
    }

    public UsuarioDto update(Long id, UsuarioUpdate usuario) {
        UsuarioEntity existente = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + id));

        UsuarioEntity usuarioActual = autenticacionUtil.usuarioActual();

        if (!usuarioActual.getId().equals(existente.getId())){
            throw new RecursoNoEncontradoException("usuario no encontrado " + id);
        }

        if (usuario.nombre() != null) {
            existente.setNombre(usuario.nombre());
        }

        if (usuario.email() != null) {
            existente.setEmail(usuario.email());
        }

        if (usuario.password() != null){
            existente.setPassword(passwordEncoder.encode(usuario.password()));
        }

        this.usuarioRepository.save(existente);
        return toDto(existente);
    }

    public void eliminar(Long id) {
        UsuarioEntity existente = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + id));

        UsuarioEntity usuarioActual = autenticacionUtil.usuarioActual();
        if (!usuarioActual.getId().equals(existente.getId())){
            throw new RecursoNoEncontradoException("usuario no encontrado " + id);
        }

        usuarioRepository.deleteById(id);
    }

    private UsuarioDto toDto(UsuarioEntity usuario){
        return new UsuarioDto(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail()
        );
    }
}