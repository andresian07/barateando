package barateando.web.controller;

import barateando.security.JwtService;
import barateando.security.UsuarioDetailsService;
import barateando.web.dto.LoginRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
public class AuthControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;


    @MockitoBean
    private AuthenticationManager authenticationManager;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsuarioDetailsService usuarioDetailsService;

    @WithMockUser
    @Test
    void loginDevuelveTokenCuandoCredencialesSonCorrectas() throws Exception {
        Mockito.when(jwtService.generarToken("andres@gmail.com")).thenReturn("token-falso");
        LoginRequest requestFalso = new LoginRequest("andres@gmail.com", "password123");
        mockMvc.perform(post("/barateando/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestFalso)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token-falso"));

    }

    @WithMockUser
    @Test
    void loginDevuelveNoAutorizadoCuandoPasswordEsIncorrecta() throws Exception {
        Mockito.when(authenticationManager.authenticate(Mockito.any())).thenThrow(new BadCredentialsException("credenciales incorrectas"));
        LoginRequest requestFalso = new LoginRequest("andres@gmail.com", "password123");
        mockMvc.perform(post("/barateando/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestFalso)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Credenciales Invalidas"));


    }

    @WithMockUser
    @Test
    void loginDevuelveNoAutorizadoCuandoEmailNoExiste() throws Exception {
        Mockito.when(authenticationManager.authenticate(Mockito.any())).thenThrow(new BadCredentialsException("credenciales incorrectas"));
        LoginRequest requestFalso = new LoginRequest("noexiste@gmail.com", "password123");
        mockMvc.perform(post("/barateando/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestFalso)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Credenciales Invalidas"));


    }

}
