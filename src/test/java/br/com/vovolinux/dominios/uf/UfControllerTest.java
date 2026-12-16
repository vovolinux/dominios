package br.com.vovolinux.dominios.uf;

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
@DisplayName("GET /api/v1/uf")
class UfControllerTest {

    /// Contrato publicado no TDD (seção 5, "Dados de UF"): id;codigoIbge;sigla;nome.
    private static final List<UfJson> UFS_DO_TDD = """
            39529d0d-fd75-40f7-b898-a22328e00010;11;RO;Rondônia
            a4bcc6ea-f477-469e-9151-1571f2df8b38;12;AC;Acre
            1bac5c19-118d-4894-b16c-0f76ac804522;13;AM;Amazonas
            36615e9a-1d64-4040-b9b2-836b98c1c652;14;RR;Roraima
            45471fd0-8d75-40b2-8e7d-f47ff86268f7;15;PA;Pará
            cec3cfdf-b082-41d6-adfa-674da4baae8c;16;AP;Amapá
            77f399c5-4103-4c4f-b832-3578e48841cb;17;TO;Tocantins
            1e27e9da-df37-4373-97e7-fb939397c877;21;MA;Maranhão
            825d320a-b712-485d-a636-d4f118a0aa6a;22;PI;Piauí
            8ba78fe8-1dfb-4d7f-8d85-64376cc3643e;23;CE;Ceará
            d90c5340-b72f-4f76-9fde-a846b616d781;24;RN;Rio Grande do Norte
            14e339fa-ca89-4068-beb0-5595ed93fe36;25;PB;Paraíba
            1429df4f-532b-42d0-b87a-445bd3b731a2;26;PE;Pernambuco
            ea4b4a37-84cc-4691-8fdf-7a32d008dbe7;27;AL;Alagoas
            ceef13a0-bb6a-4f9a-835d-2b8280208d37;28;SE;Sergipe
            642ff769-7d47-4903-96c7-bd686a79f75f;29;BA;Bahia
            745281fc-10be-4d4d-8cfd-c571fe15f126;31;MG;Minas Gerais
            9604102a-9753-43aa-83f0-e7cd9a2b0acc;32;ES;Espírito Santo
            b6a2308b-f332-4bd8-8e6f-84734f428b8b;33;RJ;Rio de Janeiro
            ab1e732f-62ea-4d14-ab1d-28b8129d64ce;35;SP;São Paulo
            7d9e026b-bb76-4c9d-95ae-440c7e6748a6;41;PR;Paraná
            d3ec6e12-5039-475d-b0cf-bb3834c90de2;42;SC;Santa Catarina
            608383b3-811d-4714-a79d-998d0b50571b;43;RS;Rio Grande do Sul
            646e1ed2-dcfe-4d66-873f-790bfb8b4ff0;50;MS;Mato Grosso do Sul
            b5ce5256-870d-4cb0-844b-3319f2ae2222;51;MT;Mato Grosso
            834d415e-10c2-4b6e-8eb8-108e82a6a419;52;GO;Goiás
            767b0dc1-89fb-4195-9403-d293807932ae;53;DF;Distrito Federal
            """.lines()
        .map(linha -> linha.split(";"))
        .map(campos -> new UfJson(campos[0], Integer.parseInt(campos[1]), campos[2], campos[3]))
        .toList();

    /// Representação JSON de uma UF, como a API consumidora a recebe.
    record UfJson(String id, int codigoIbge, String sigla, String nome) {
    }

    @Autowired
    private MockMvcTester mvc;

    private List<UfJson> consultarUfs() {
        final var resposta = mvc.get().uri("/api/v1/uf").exchange();
        assertThat(resposta).hasStatusOk().hasContentTypeCompatibleWith(MediaType.APPLICATION_JSON);
        final var ufs = new ArrayList<UfJson>();
        assertThat(resposta).bodyJson().convertTo(list(UfJson.class)).satisfies(ufs::addAll);
        return ufs;
    }

    @Test
    @DisplayName("@spec:AC-004 a lista traz as 27 UFs com id, código IBGE, sigla e nome do IBGE")
    void listaAsVinteESeteUfs() {
        assertThat(consultarUfs()).hasSize(27).containsExactlyInAnyOrderElementsOf(UFS_DO_TDD);
    }

    @Test
    @DisplayName("@spec:AC-005 as UFs vêm em ordem alfabética de sigla, de AC a TO")
    void ufsEmOrdemDeSigla() {
        final List<String> siglas = consultarUfs().stream().map(UfJson::sigla).toList();

        final List<List<String>> paresForaDeOrdem = siglas.stream()
            .gather(Gatherers.windowSliding(2))
            .filter(par -> par.getFirst().compareTo(par.getLast()) > 0)
            .toList();

        assertThat(paresForaDeOrdem).isEmpty();
        assertThat(siglas.getFirst()).isEqualTo("AC");
        assertThat(siglas.getLast()).isEqualTo("TO");
    }

    @Test
    @DisplayName("@spec:AC-006 cada UF mantém o id publicado no TDD")
    void cadaUfMantemSeuId() {
        final Map<String, String> idPorSigla = consultarUfs().stream()
            .collect(Collectors.toMap(UfJson::sigla, UfJson::id));

        assertThat(idPorSigla)
            .containsEntry("GO", "834d415e-10c2-4b6e-8eb8-108e82a6a419")
            .containsExactlyInAnyOrderEntriesOf(UFS_DO_TDD.stream()
                .collect(Collectors.toMap(UfJson::sigla, UfJson::id)));
    }
}
