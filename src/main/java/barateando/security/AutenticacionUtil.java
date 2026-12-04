package barateando.security;

import barateando.persistence.entity.UsuarioEntity;
import barateando.persistence.repository.UsuarioRepository;
import barateando.web.exception.NoAutenticadoException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AutenticacionUtil {
    private UsuarioRepository usuarioRepository;

    public AutenticacionUtil(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public UsuarioEntity usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null){
            throw new NoAutenticadoException("No hay un usuario autenticado");
        }

        UserDetails userDetails = (UserDetails) auth.getPrincipal();

        String email = userDetails.getUsername();
        UsuarioEntity usuario = usuarioRepository.findByEmail(email).orElseThrow(() -> new NoAutenticadoException("No hay un usuario autenticado"));

        return usuario;
    }
}
