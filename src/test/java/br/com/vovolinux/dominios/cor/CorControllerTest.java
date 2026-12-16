package br.com.vovolinux.dominios.cor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.list;

import module java.base;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("GET /api/v1/cores")
class CorControllerTest {

    /// Contrato publicado no TDD (seção 5, "Dados de cores"): id;nome.
    private static final List<CorJson> CORES_DO_TDD = """
            4ce18b6a-50fb-42c7-ae7d-b7d0546c437f;Amarelo
            8a135602-4d8d-4292-a26a-3ec4e125fe81;Azul
            e86af5fe-791a-4361-ae47-04131982c4e3;Branco
            6a98a121-102a-4b36-8606-323502d706b9;Cinza
            4f54e713-2093-41c0-8516-7f36adfdd323;Laranja
            dc32a688-22cf-403a-97f6-e7a197218b16;Marrom
            30478649-eb8f-4a76-ab8e-d52516c12d4d;Preto
            22be5b9d-1f04-409d-8616-6e1ed5192ff6;Rosa
            c7e28ef5-3f2d-4246-bbc8-dbbabd15ad6c;Roxo
            4fca9535-ae7b-460e-a3c7-7f68a396dfed;Verde
            863ff446-f249-4606-ba75-b45088ebcba9;Vermelho
            """.lines()
        .map(linha -> linha.split(";"))
        .map(campos -> new CorJson(campos[0], campos[1]))
        .toList();

    /// Representação JSON de uma cor, como a API consumidora a recebe.
    record CorJson(String id, String nome) {
    }

    @Autowired
    private MockMvcTester mvc;

    private List<CorJson> consultarCores() {
        final var resposta = mvc.get().uri("/api/v1/cores").exchange();
        assertThat(resposta).hasStatusOk().hasContentTypeCompatibleWith(MediaType.APPLICATION_JSON);
        final var cores = new ArrayList<CorJson>();
        assertThat(resposta).bodyJson().convertTo(list(CorJson.class)).satisfies(cores::addAll);
        return cores;
    }

    @Test
    @DisplayName("@spec:AC-001 a lista traz as 11 cores cadastradas, com id e nome")
    void listaTodasAsCores() {
        assertThat(consultarCores()).containsExactlyInAnyOrderElementsOf(CORES_DO_TDD);
    }

    @Test
    @DisplayName("@spec:AC-002 as cores vêm em ordem alfabética, de Amarelo a Vermelho")
    void coresEmOrdemAlfabetica() {
        final List<String> nomes = consultarCores().stream().map(CorJson::nome).toList();

        final List<List<String>> paresForaDeOrdem = nomes.stream()
            .gather(Gatherers.windowSliding(2))
            .filter(par -> par.getFirst().compareTo(par.getLast()) > 0)
            .toList();

        assertThat(paresForaDeOrdem).isEmpty();
        assertThat(nomes.getFirst()).isEqualTo("Amarelo");
        assertThat(nomes.getLast()).isEqualTo("Vermelho");
    }

    @Test
    @DisplayName("@spec:AC-003 cada cor mantém o id publicado no TDD")
    void cadaCorMantemSeuId() {
        final Map<String, String> idPorNome = consultarCores().stream()
            .collect(Collectors.toMap(CorJson::nome, CorJson::id));

        assertThat(idPorNome)
            .containsEntry("Azul", "8a135602-4d8d-4292-a26a-3ec4e125fe81")
            .containsExactlyInAnyOrderEntriesOf(CORES_DO_TDD.stream()
                .collect(Collectors.toMap(CorJson::nome, CorJson::id)));
    }
}
