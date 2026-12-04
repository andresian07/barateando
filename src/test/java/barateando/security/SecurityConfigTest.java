package barateando.security;

import barateando.service.UsuarioService;
import barateando.service.ViajeService;
import barateando.web.controller.UsuarioController;
import barateando.web.controller.ViajeController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {UsuarioController.class, ViajeController.class})
@Import({SecurityConfig.class, RestAuthenticationEntryPoint.class})
public class SecurityConfigTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;

    @MockitoBean
    private ViajeService viajeService;

    @MockitoBean
    private UsuarioDetailsService usuarioDetailsService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void postUsuariosSinTokenNoDaUnauthorized() throws Exception {
        mockMvc.perform(post("/barateando/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().is(not(401)) );
    }

    @Test
    void GetIsUnauthorized() throws Exception {
        mockMvc.perform(get("/barateando/viajes"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void TokenValidoNoDaUnauthorized() throws Exception {
        when(jwtService.validarYObtenerEmail("algunToken")).thenReturn("algun@mail.com");

        UserDetails userDetails = mock(UserDetails.class);
        when(usuarioDetailsService.loadUserByUsername("algun@mail.com")).thenReturn(userDetails);
        mockMvc.perform(get("/barateando/viajes").header("Authorization", "Bearer algunToken"))
                .andExpect(status().is(not(401)));
    }
}













