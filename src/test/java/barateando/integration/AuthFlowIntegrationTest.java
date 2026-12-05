package barateando.integration;

import barateando.web.dto.LoginRequest;
import barateando.web.dto.UsuarioRequest;
import io.restassured.RestAssured;
import static io.restassured.RestAssured.given;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
public class AuthFlowIntegrationTest {
    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void prepararPuerto(){
        RestAssured.port = port;
    }

    @Test
    void flujoCompletoRegistroLoginYAccesoConToken(){
        UsuarioRequest usuarioFalso = new UsuarioRequest("Andres", "andres@gmail.com", "password123");
        String bodyJson = objectMapper.writeValueAsString(usuarioFalso);

        given()
                .contentType("application/json")
                .body(bodyJson)
                .when()
                .post("/barateando/usuarios")
                .then()
                .statusCode(200);

        LoginRequest loginFalso = new LoginRequest("andres@gmail.com", "password123");
        String bodyJsonLogin = objectMapper.writeValueAsString(loginFalso);

        String token =
        given()
                .contentType("application/json")
                .body(bodyJsonLogin)
                .when()
                .post("/barateando/login")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getString("token");

        given()
                .header("Authorization", "Bearer " + token)
                .accept("application/json")
        .when()
                .get("/barateando/viajes")
        .then()
                .statusCode(200);
    }








}
