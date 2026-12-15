package barateando.integration;

import barateando.persistence.entity.ViajeEntity;
import barateando.web.dto.*;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
public class RequisitosFuncionalesIntegrationTest {
    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void prepararPuerto(){
        RestAssured.port = port;
    }

    @Test
    void registrarUsuarioSinAutenticarseFunciona() {
        UsuarioRequest usuarioFalso = new UsuarioRequest("IaN", "ianzulu@gmail.com", "admin1234");
        String bodyJson = objectMapper.writeValueAsString(usuarioFalso);

        given()
                .contentType("application/json")
                .body(bodyJson)
                .when()
                .post("/barateando/usuarios")
                .then()
                .statusCode(200);
    }
    @Test
    void loginConCredencialesCorrectasDevuelveToken(){
        UsuarioRequest usuarioFalso = new UsuarioRequest("IaN", "ianzulu97@gmail.com", "admin1234");
        String bodyJson = objectMapper.writeValueAsString(usuarioFalso);

        given()
                .contentType("application/json")
                .body(bodyJson)
                .when()
                .post("/barateando/usuarios")
                .then()
                .statusCode(200);

        LoginRequest loginFalso = new LoginRequest("ianzulu97@gmail.com", "admin1234");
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
        assertNotNull(token);

    }

    @Test
    void LoginPasswordIncorrectoStatus401(){
        UsuarioRequest usuarioFalso = new UsuarioRequest("IaN", "ianzulu16@gmail.com", "admin1234");
        String bodyJson = objectMapper.writeValueAsString(usuarioFalso);

        given()
                .contentType("application/json")
                .body(bodyJson)
                .when()
                .post("/barateando/usuarios")
                .then()
                .statusCode(200);

        LoginRequest loginFalso = new LoginRequest("ianzulu16@gmail.com", "admin1235");
        String bodyJsonLogin = objectMapper.writeValueAsString(loginFalso);


                    given()
                            .contentType("application/json")
                            .body(bodyJsonLogin)
                            .when()
                            .post("/barateando/login")
                            .then()
                            .statusCode(401);

    }

    @Test
    void loginConEmailInexistenteDevuelve401(){
        LoginRequest loginFalso = new LoginRequest("andresianzulu16@gmail.com", "admin1235");
        String bodyJsonLogin = objectMapper.writeValueAsString(loginFalso);


        given()
                .contentType("application/json")
                .body(bodyJsonLogin)
                .when()
                .post("/barateando/login")
                .then()
                .statusCode(401);
    }

    @Test
    void getViajesSinTokenDevuelve401(){
        given()
                .when()
                .get("/barateando/viajes")
                .then()
                .statusCode(401);

    }

    @Test
    void getViajesConTokenInvalidoDevuelve401(){
        given()
                .header("Authorization", "Bearer algoinventado123")
                .when()
                .get("/barateando/viajes")
                .then()
                .statusCode(401);

    }

    @Test
    void crearViajeAgregaUsuarioComoParticipante(){
        UsuarioRequest usuarioFalso = new UsuarioRequest("Emma", "emmazulu97@gmail.com", "admin1234");
        String bodyJson = objectMapper.writeValueAsString(usuarioFalso);

        given()
                .contentType("application/json")
                .body(bodyJson)
                .when()
                .post("/barateando/usuarios")
                .then()
                .statusCode(200);

        LoginRequest loginFalso = new LoginRequest("emmazulu97@gmail.com", "admin1234");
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

        ViajeRequest viajeFalso = new ViajeRequest("Portugal","Lisboa", LocalDate.now(),LocalDate.now().plusDays(7));
        String bodyJsonViaje = objectMapper.writeValueAsString(viajeFalso);

        given()
                .contentType("application/json").header("Authorization", "Bearer " + token)
                .body(bodyJsonViaje)
                .when()
                .post("/barateando/viajes")
                .then()
                .body("participantes[0].email", equalTo("emmazulu97@gmail.com"))
                .statusCode(200);

    }


    @Test
    void getViajeAjenoDevuelve404(){
      UsuarioRequest usuarioFalsoA = new UsuarioRequest("Juan", "juan@gmail.com", "admin1267");
      String bodyJsonA = objectMapper.writeValueAsString(usuarioFalsoA);

      given()
              .contentType("application/json")
              .body(bodyJsonA)
              .when()
              .post("/barateando/usuarios")
              .then()
              .statusCode(200);

      UsuarioRequest usuarioFalsoB = new UsuarioRequest("Lee", "lee@gmail.com", "admin3456");
      String bodyJsonB = objectMapper.writeValueAsString(usuarioFalsoB);

      given()
              .contentType("application/json")
              .body(bodyJsonB)
              .when()
              .post("/barateando/usuarios")
              .then()
              .statusCode(200);

      LoginRequest loginFalsoA = new LoginRequest("juan@gmail.com", "admin1267");
      String bodyLoginJsonA = objectMapper.writeValueAsString(loginFalsoA);

      String tokenA =
              given()
                      .contentType("application/json")
                      .body(bodyLoginJsonA)
                      .when()
                      .post("/barateando/login")
                      .then()
                      .statusCode(200)
                      .extract()
                      .jsonPath()
                      .getString("token");

      ViajeRequest viajeFalso = new ViajeRequest("Japon" ,"Tokio",LocalDate.now(),LocalDate.now().plusDays(10));
      String bodyJsonViajeA = objectMapper.writeValueAsString(viajeFalso);

      Long viajeId =
          given()
                  .contentType("application/json").header("Authorization", "Bearer " + tokenA)
                  .body(bodyJsonViajeA)
                  .when()
                  .post("/barateando/viajes")
                  .then()
                  .statusCode(200)
                  .extract()
                  .jsonPath()
                  .getLong("id");

      LoginRequest loginFalsoB = new LoginRequest("lee@gmail.com","admin3456");
      String bodyJsonLoginB = objectMapper.writeValueAsString(loginFalsoB);

      String tokenB =
              given()
                      .contentType("application/json")
                      .body(bodyJsonLoginB)
                      .when()
                      .post("/barateando/login")
                      .then()
                      .statusCode(200)
                      .extract()
                      .jsonPath()
                      .getString("token");

      given()
              .contentType("application/json").header("Authorization", "Bearer " + tokenB)
              .when()
              .get("/barateando/viajes/" + viajeId)
              .then()
              .statusCode(404);






    }

    @Test
    void tokenDeUsuarioEliminadoDevuelve401(){
        UsuarioRequest usuarioFalso = new UsuarioRequest("Emi", "emi@gmail.com", "emi12345");
        String bodyJson = objectMapper.writeValueAsString(usuarioFalso);

        Long usuarioId =
            given()
                    .contentType("application/json")
                    .body(bodyJson)
                    .when()
                    .post("/barateando/usuarios")
                    .then()
                    .statusCode(200)
                    .extract()
                    .jsonPath()
                    .getLong("id");

        LoginRequest loginFalso = new LoginRequest("emi@gmail.com","emi12345");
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
                .contentType("application/json").header("Authorization", "Bearer " + token)
                .when()
                .delete("/barateando/usuarios/" + usuarioId)
                .then()
                .statusCode(200);

        given()
                .contentType("application/json").header("Authorization", "Bearer " + token)
                .when()
                .get("/barateando/viajes")
                .then()
                .statusCode(401);


    }


    @Test
    void getGastoAjenoDevuelve404(){
        UsuarioRequest usuarioFalsoA = new UsuarioRequest("Andresian","andresian@gmail.com", "andres1234");
        String bodyJsonA = objectMapper.writeValueAsString(usuarioFalsoA);

        Long usuarioId =
                given()
                        .contentType("application/json")
                        .body(bodyJsonA)
                        .when()
                        .post("/barateando/usuarios")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getLong("id");

        LoginRequest loginFalsoA = new LoginRequest("andresian@gmail.com", "andres1234");
        String bodyJsonLoginA = objectMapper.writeValueAsString(loginFalsoA);

        String tokenA =
                given()
                        .contentType("application/json")
                        .body(bodyJsonLoginA)
                        .when()
                        .post("/barateando/login")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getString("token");

        ViajeRequest viajeFalso = new ViajeRequest("Suecia", "estocolmo",LocalDate.now(),LocalDate.now().plusDays(10));
        String bodyJsonViaje = objectMapper.writeValueAsString(viajeFalso);

        Long viajeId =
                given()
                        .contentType("application/json").header("Authorization", "Bearer " + tokenA)
                        .body(bodyJsonViaje)
                        .when()
                        .post("/barateando/viajes")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getLong("id");

        GastoRequest gastoFalso = new GastoRequest( BigDecimal.valueOf(200) ,"comida",LocalDate.now(), usuarioId, viajeId);
        String bodyJsonGasto = objectMapper.writeValueAsString(gastoFalso);

        Long gastoId =
               given()
                       .contentType("application/json").header("Authorization", "Bearer " + tokenA)
                       .body(bodyJsonGasto)
                       .when()
                       .post("/barateando/gastos")
                       .then()
                       .statusCode(200)
                       .extract()
                       .jsonPath()
                       .getLong("id");

        UsuarioRequest usuarioFalsoB = new UsuarioRequest("lili", "lili@gmail.com","admin1357");
        String bodyJsonB = objectMapper.writeValueAsString(usuarioFalsoB);

        given()
                .contentType("application/json")
                .body(bodyJsonB)
                .when()
                .post("/barateando/usuarios")
                .then()
                .statusCode(200);

        LoginRequest loginFalsoB = new LoginRequest("lili@gmail.com","admin1357");
        String bodyJsonLoginB = objectMapper.writeValueAsString(loginFalsoB);

        String tokenB =
                given()
                        .contentType("application/json")
                        .body(bodyJsonLoginB)
                        .when()
                        .post("/barateando/login")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getString("token");

        given()
                .contentType("application/json").header("Authorization", "Bearer " + tokenB)
                .when()
                .get("/barateando/gastos/" + gastoId)
                .then()
                .statusCode(404);

    }

    @Test
    void getPresupuestoAjenoDevuelve404(){
        UsuarioRequest usuarioFalsoA = new UsuarioRequest("Juanes","juanes@gmail.com", "juanes1234");
        String bodyJsonA = objectMapper.writeValueAsString(usuarioFalsoA);

                given()
                        .contentType("application/json")
                        .body(bodyJsonA)
                        .when()
                        .post("/barateando/usuarios")
                        .then()
                        .statusCode(200);

        LoginRequest loginFalsoA = new LoginRequest("juanes@gmail.com", "juanes1234");
        String bodyJsonLoginA = objectMapper.writeValueAsString(loginFalsoA);

        String tokenA =
                given()
                        .contentType("application/json")
                        .body(bodyJsonLoginA)
                        .when()
                        .post("/barateando/login")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getString("token");

        ViajeRequest viajeFalso = new ViajeRequest("China", "beijin",LocalDate.now(),LocalDate.now().plusDays(10));
        String bodyJsonViaje = objectMapper.writeValueAsString(viajeFalso);

        Long viajeId =
                given()
                        .contentType("application/json").header("Authorization", "Bearer " + tokenA)
                        .body(bodyJsonViaje)
                        .when()
                        .post("/barateando/viajes")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getLong("id");

        PresupuestoRequest presupuestoFalso = new PresupuestoRequest(BigDecimal.valueOf(500), viajeId );
        String bodyJsonPresupuesto = objectMapper.writeValueAsString(presupuestoFalso);

        Long presupuestoId =
                given()
                        .contentType("application/json").header("Authorization", "Bearer " + tokenA)
                        .body(bodyJsonPresupuesto)
                        .when()
                        .post("/barateando/presupuestos")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getLong("id");

        UsuarioRequest usuarioFalsoB = new UsuarioRequest("liliana", "liliana@gmail.com","liliana1357");
        String bodyJsonB = objectMapper.writeValueAsString(usuarioFalsoB);

        given()
                .contentType("application/json")
                .body(bodyJsonB)
                .when()
                .post("/barateando/usuarios")
                .then()
                .statusCode(200);

        LoginRequest loginFalsoB = new LoginRequest("liliana@gmail.com","liliana1357");
        String bodyJsonLoginB = objectMapper.writeValueAsString(loginFalsoB);

        String tokenB =
                given()
                        .contentType("application/json")
                        .body(bodyJsonLoginB)
                        .when()
                        .post("/barateando/login")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getString("token");

        given()
                .contentType("application/json").header("Authorization", "Bearer " + tokenB)
                .when()
                .get("/barateando/presupuestos/" + presupuestoId)
                .then()
                .statusCode(404);


    }

    @Test
    void deleteUsuarioAjenoDevuelve404(){
        UsuarioRequest usuarioFalsoA = new UsuarioRequest("Martin","martin@gmail.com", "martin1234");
        String bodyJsonA = objectMapper.writeValueAsString(usuarioFalsoA);

        Long usuarioId =
                given()
                        .contentType("application/json")
                        .body(bodyJsonA)
                        .when()
                        .post("/barateando/usuarios")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getLong("id");

        UsuarioRequest usuarioFalsoB = new UsuarioRequest("jhoe", "jhoe@gmail.com","jhoe1357");
        String bodyJsonB = objectMapper.writeValueAsString(usuarioFalsoB);

        given()
                .contentType("application/json")
                .body(bodyJsonB)
                .when()
                .post("/barateando/usuarios")
                .then()
                .statusCode(200);

        LoginRequest loginFalsoB = new LoginRequest("jhoe@gmail.com","jhoe1357");
        String bodyJsonLoginB = objectMapper.writeValueAsString(loginFalsoB);

        String tokenB =
                given()
                        .contentType("application/json")
                        .body(bodyJsonLoginB)
                        .when()
                        .post("/barateando/login")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getString("token");

        given()
                .contentType("application/json").header("Authorization", "Bearer " + tokenB)
                .when()
                .delete("/barateando/usuarios/" + usuarioId)
                .then()
                .statusCode(404);


    }

    @Test
    void actualizarUsuarioAjenoDevuelve404(){
        UsuarioRequest usuarioFalsoA = new UsuarioRequest("Erika","erika@gmail.com", "erika1234");
        String bodyJsonA = objectMapper.writeValueAsString(usuarioFalsoA);

        Long usuarioId =
                given()
                        .contentType("application/json")
                        .body(bodyJsonA)
                        .when()
                        .post("/barateando/usuarios")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getLong("id");

        UsuarioRequest usuarioFalsoB = new UsuarioRequest("Chloe", "chloe@gmail.com","chloe1357");
        String bodyJsonB = objectMapper.writeValueAsString(usuarioFalsoB);

        given()
                .contentType("application/json")
                .body(bodyJsonB)
                .when()
                .post("/barateando/usuarios")
                .then()
                .statusCode(200);

        LoginRequest loginFalsoB = new LoginRequest("chloe@gmail.com","chloe1357");
        String bodyJsonLoginB = objectMapper.writeValueAsString(loginFalsoB);

        String tokenB =
                given()
                        .contentType("application/json")
                        .body(bodyJsonLoginB)
                        .when()
                        .post("/barateando/login")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getString("token");

        UsuarioUpdate usuarioUpdateFalso = new UsuarioUpdate("Lorena" , "lorena@gmail.com","lorena1234");
        String bodyJsonUpdate = objectMapper.writeValueAsString(usuarioUpdateFalso);

        given()
                .contentType("application/json").header("Authorization", "Bearer " + tokenB)
                .body(bodyJsonUpdate)
                .when()
                .put("/barateando/usuarios/" + usuarioId)
                .then()
                .statusCode(404);

    }

    @Test
    void getViajesSoloDevuelveLosPropios (){
        UsuarioRequest usuarioFalsoA = new UsuarioRequest("emy","emy@gmail.com","admin1234");
        String bodyJsonA = objectMapper.writeValueAsString(usuarioFalsoA);

        given()
                .contentType("application/json")
                .body(bodyJsonA)
                .when()
                .post("/barateando/usuarios")
                .then()
                .statusCode(200);

        LoginRequest loginFalsoA = new LoginRequest("emy@gmail.com", "admin1234");
        String bodyJsonLoginA = objectMapper.writeValueAsString(loginFalsoA);

        String tokenA =
                given()
                        .contentType("application/json")
                        .body(bodyJsonLoginA)
                        .when()
                        .post("/barateando/login")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getString("token");

        UsuarioRequest usuarioFalsoB = new UsuarioRequest("tatiana", "tatiana@gmail.com", "tatiana1234");
        String bodyJsonB = objectMapper.writeValueAsString(usuarioFalsoB);

        given()
                .contentType("application/json")
                .body(bodyJsonB)
                .when()
                .post("/barateando/usuarios")
                .then()
                .statusCode(200);

        LoginRequest loginFalsoB = new LoginRequest("tatiana@gmail.com", "tatiana1234");
        String bodyJsonLoginB = objectMapper.writeValueAsString(loginFalsoB);


        String tokenB =
                given()
                        .contentType("application/json")
                        .body(bodyJsonLoginB)
                        .when()
                        .post("/barateando/login")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getString("token");

        ViajeRequest viajeFalsoA = new ViajeRequest("Albania" , "tirana", LocalDate.now(),LocalDate.now().plusDays(7));
        String bodyJsonViajeA = objectMapper.writeValueAsString(viajeFalsoA);

                given()
                        .contentType("application/json").header("Authorization", "Bearer " + tokenA)
                        .body(bodyJsonViajeA)
                        .when()
                        .post("/barateando/viajes")
                        .then()
                        .statusCode(200);

        ViajeRequest viajeFalsoB = new ViajeRequest("Kenia","tour cafe", LocalDate.now(),LocalDate.now().plusDays(6));
        String bodyJsonViajeB = objectMapper.writeValueAsString(viajeFalsoB);

        given()
                .contentType("application/json").header("Authorization", "Bearer " + tokenB)
                .body(bodyJsonViajeB)
                .when()
                .post("/barateando/viajes")
                .then()
                .statusCode(200);



        given()
                .contentType("application/json").header("Authorization", "Bearer " + tokenB)
                .when()
                .get("/barateando/viajes")
                .then()
                .body("[0].participantes[0].email", equalTo("tatiana@gmail.com"))
                .body("size()",equalTo(1))
                .statusCode(200);


    }

    @Test
    void getGastosViajeSoloDevuelveLosPropios(){
        UsuarioRequest usuarioFalsoA = new UsuarioRequest("jaime","jaime@gmail.com","admin1234");
        String bodyJsonA = objectMapper.writeValueAsString(usuarioFalsoA);

        Long usuadioIdA =
            given()
                    .contentType("application/json")
                    .body(bodyJsonA)
                    .when()
                    .post("/barateando/usuarios")
                    .then()
                    .statusCode(200)
                    .extract()
                    .jsonPath()
                    .getLong("id");

        LoginRequest loginFalsoA = new LoginRequest("jaime@gmail.com", "admin1234");
        String bodyJsonLoginA = objectMapper.writeValueAsString(loginFalsoA);

        String tokenA =
                given()
                        .contentType("application/json")
                        .body(bodyJsonLoginA)
                        .when()
                        .post("/barateando/login")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getString("token");

        UsuarioRequest usuarioFalsoB = new UsuarioRequest("viviana", "viviana@gmail.com", "viviana1234");
        String bodyJsonB = objectMapper.writeValueAsString(usuarioFalsoB);

        Long usuarioIdB =
            given()
                    .contentType("application/json")
                    .body(bodyJsonB)
                    .when()
                    .post("/barateando/usuarios")
                    .then()
                    .statusCode(200)
                    .extract()
                    .jsonPath()
                    .getLong("id");

        LoginRequest loginFalsoB = new LoginRequest("viviana@gmail.com", "viviana1234");
        String bodyJsonLoginB = objectMapper.writeValueAsString(loginFalsoB);


        String tokenB =
                given()
                        .contentType("application/json")
                        .body(bodyJsonLoginB)
                        .when()
                        .post("/barateando/login")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getString("token");

        ViajeRequest viajeFalsoA = new ViajeRequest("Grecia" , "atenas", LocalDate.now(),LocalDate.now().plusDays(7));
        String bodyJsonViajeA = objectMapper.writeValueAsString(viajeFalsoA);

        Long viajeIdA =
            given()
                    .contentType("application/json").header("Authorization", "Bearer " + tokenA)
                    .body(bodyJsonViajeA)
                    .when()
                    .post("/barateando/viajes")
                    .then()
                    .statusCode(200)
                    .extract()
                    .jsonPath()
                    .getLong("id");

        GastoRequest gastoFalsoA = new GastoRequest(BigDecimal.valueOf(300), "hoteles", LocalDate.now(), usuadioIdA, viajeIdA
        );
        String bodyJsonGastoA = objectMapper.writeValueAsString(gastoFalsoA);

        given()



                .contentType("application/json").header("Authorization", "Bearer " + tokenA)
                .body(bodyJsonGastoA)
                .when()
                .post("/barateando/gastos")
                .then()
                .statusCode(200);



        ViajeRequest viajeFalsoB = new ViajeRequest("Marruecos","tour sahara", LocalDate.now(),LocalDate.now().plusDays(6));
        String bodyJsonViajeB = objectMapper.writeValueAsString(viajeFalsoB);

        Long viajeIdB =
            given()
                    .contentType("application/json").header("Authorization", "Bearer " + tokenB)
                    .body(bodyJsonViajeB)
                    .when()
                    .post("/barateando/viajes")
                    .then()
                    .statusCode(200)
                    .extract()
                    .jsonPath()
                    .getLong("id");

        GastoRequest gastoFalsoB = new GastoRequest(BigDecimal.valueOf(350), "comida", LocalDate.now(), usuarioIdB, viajeIdB
        );
        String bodyJsonGastoB = objectMapper.writeValueAsString(gastoFalsoB);

        given()
                .contentType("application/json").header("Authorization", "Bearer " + tokenB)
                .body(bodyJsonGastoB)
                .when()
                .post("/barateando/gastos")
                .then()
                .statusCode(200);

        given()
                .contentType("application/json").header("Authorization", "Bearer " + tokenB)
                .when()
                .get("/barateando/gastos")
                .then()
                .body("[0].descripcion",equalTo("comida"))
                .body("size()",equalTo(1))
                .statusCode(200);

    }
}
