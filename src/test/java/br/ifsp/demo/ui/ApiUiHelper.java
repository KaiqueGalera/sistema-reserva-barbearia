package br.ifsp.demo.ui;

import br.ifsp.demo.controller.AgendarAtendimentoRequest;
import br.ifsp.demo.security.auth.AuthRequest;
import br.ifsp.demo.ui.UsuarioUiHelper.Credenciais;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static br.ifsp.demo.ui.ConfiguracaoUi.URL_API;
import static io.restassured.RestAssured.given;

public final class ApiUiHelper {

    private static final UUID SERVICO_CORTE_ID = UUID.fromString("11111111-1111-1111-1111-111111111111"); //corte
    private static final int DURACAO_CORTE_EM_MINUTOS = 30;
    private static final UUID BARBEIRO_ID = UUID.fromString("aaaaaaaa-0000-4000-8000-000000000001"); //Almir
    private static final int PASSO_EM_MINUTOS = 15;
    private static final int ANTECEDENCIA_SEGURA_EM_MINUTOS = 65;

    private ApiUiHelper() {
    }

    public static String autenticar(Credenciais c) {
        Response res = given()
                .baseUri(URL_API)
                .contentType(ContentType.JSON)
                .body(new AuthRequest(c.email(), c.senha()))
                .when()
                .post("/api/v1/authenticate")
                .then()
                .statusCode(200)
                .extract()
                .response();

        String token = res.jsonPath().getString("token");
        if (token == null) {
            token = res.jsonPath().getString("accessToken");
        }
        return token;
    }

    public static Response agendarCorte(String token, int diasAFrente) {
        final LocalDate data = LocalDate.now().plusDays(diasAFrente);
        final LocalDateTime inicio = primeiroInicioMarcavel(token, data, LocalDateTime.MAX)
                .orElseThrow(() -> new IllegalStateException("Nenhum horário livre em " + data));
        return agendarCorteEm(token, inicio);
    }

    public static Response agendarCorteDentroDaJanelaDeConfirmacao(String token) {
        final LocalDateTime limite = LocalDateTime.now().plusHours(24).minusMinutes(10);

        final LocalDateTime inicio = primeiroInicioMarcavel(token, LocalDate.now(), limite)
                .or(() -> primeiroInicioMarcavel(token, LocalDate.now().plusDays(1), limite))
                .orElseThrow(() -> new IllegalStateException("Nenhum horário livre nas próximas 24h"));
        return agendarCorteEm(token, inicio);
    }

    public static String criarAtendimentoRealizado(String token) {
        final String id = agendarCorte(token, 1).jsonPath().getString("id");

        final LocalDateTime inicio = LocalDate.now().minusDays(1).atTime(10, 0);
        BancoUiHelper.tornarAtendimentoRealizado(id, inicio, inicio.plusMinutes(DURACAO_CORTE_EM_MINUTOS));
        return id;
    }

    public static void cancelar(String token, Response agendamentoCriado) {
        cancelar(token, agendamentoCriado.jsonPath().getString("id"));
    }

    public static void cancelar(String token, String agendamentoId) {
        given()
                .baseUri(URL_API)
                .header("Authorization", "Bearer " + token)
                .when()
                .post("/api/v1/agendamentos/{id}/cancelamento", agendamentoId)
                .then()
                .statusCode(204);
    }

    private static Response agendarCorteEm(String token, LocalDateTime inicio) {
        AgendarAtendimentoRequest request = new AgendarAtendimentoRequest(
                BARBEIRO_ID,
                "Cliente Teste",
                "16999998888",
                inicio,
                List.of(SERVICO_CORTE_ID)
        );

        return given()
                .baseUri(URL_API)
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/v1/agendamentos")
                .then()
                .statusCode(201)
                .extract()
                .response();
    }

    private static Optional<LocalDateTime> primeiroInicioMarcavel(String token, LocalDate data, LocalDateTime naoDepoisDe) {
        final JsonPath livres = given()
                .baseUri(URL_API)
                .header("Authorization", "Bearer " + token)
                .queryParam("data", data.toString())
                .queryParam("servicos", SERVICO_CORTE_ID)
                .when()
                .get("/api/v1/barbeiros/{id}/horarios-disponiveis", BARBEIRO_ID)
                .then()
                .statusCode(200)
                .extract()
                .jsonPath();

        final List<String> inicios = livres.getList("inicio", String.class);
        final List<String> fins = livres.getList("fim", String.class);
        final LocalDateTime naoAntesDe = LocalDateTime.now().plusMinutes(ANTECEDENCIA_SEGURA_EM_MINUTOS);

        for (int i = 0; i < inicios.size(); i++) {
            final LocalDateTime inicioDoIntervalo = LocalDateTime.parse(inicios.get(i));
            final LocalDateTime fimDoIntervalo = LocalDateTime.parse(fins.get(i));

            final LocalDateTime candidato = arredondarParaOPasso(
                    inicioDoIntervalo.isAfter(naoAntesDe) ? inicioDoIntervalo : naoAntesDe);

            final boolean cabe = !candidato.plusMinutes(DURACAO_CORTE_EM_MINUTOS).isAfter(fimDoIntervalo);
            if (cabe && !candidato.isAfter(naoDepoisDe)) {
                return Optional.of(candidato);
            }
        }
        return Optional.empty();
    }

    private static LocalDateTime arredondarParaOPasso(LocalDateTime instante) {
        final LocalDateTime minuto = instante.truncatedTo(ChronoUnit.MINUTES);
        final LocalDateTime base = minuto.equals(instante) ? minuto : minuto.plusMinutes(1);
        final int resto = base.getMinute() % PASSO_EM_MINUTOS;
        return resto == 0 ? base : base.plusMinutes(PASSO_EM_MINUTOS - resto);
    }
}