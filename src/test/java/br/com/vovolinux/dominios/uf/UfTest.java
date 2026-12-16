package br.com.vovolinux.dominios.uf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Uf")
class UfTest {

    private static final String ID = "834d415e-10c2-4b6e-8eb8-108e82a6a419";

    @Test
    @DisplayName("cria a UF a partir do id canônico em texto")
    void criaComIdEmTexto() {
        assertThat(new Uf(ID, 52, "GO", "Goiás")).isEqualTo(new Uf(UUID.fromString(ID), 52, "GO", "Goiás"));
    }

    @Test
    @DisplayName("aceita os códigos IBGE dos extremos da faixa")
    void aceitaExtremosDaFaixa() {
        assertThat(new Uf(ID, 11, "RO", "Rondônia").codigoIbge()).isEqualTo(11);
        assertThat(new Uf(ID, 53, "DF", "Distrito Federal").codigoIbge()).isEqualTo(53);
    }

    @ParameterizedTest
    @ValueSource(strings = {"1-1-1-1-1", "834D415E-10C2-4B6E-8EB8-108E82A6A419"})
    @DisplayName("recusa id fora do formato canônico")
    void recusaIdNaoCanonico(final String id) {
        assertThatIllegalArgumentException().isThrownBy(() -> new Uf(id, 52, "GO", "Goiás"))
            .withMessageContaining("formato canônico");
    }

    @ParameterizedTest
    @ValueSource(ints = {10, 54})
    @DisplayName("recusa código IBGE fora da faixa de 11 a 53")
    void recusaCodigoForaDaFaixa(final int codigo) {
        assertThatIllegalArgumentException().isThrownBy(() -> new Uf(ID, codigo, "GO", "Goiás"))
            .withMessageContaining("faixa");
    }

    @ParameterizedTest
    @ValueSource(strings = {"go", "GOI", "G", "", "G1"})
    @DisplayName("recusa sigla que não tem duas letras maiúsculas")
    void recusaSiglaInvalida(final String sigla) {
        assertThatIllegalArgumentException().isThrownBy(() -> new Uf(ID, 52, sigla, "Goiás"))
            .withMessageContaining("sigla");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    @DisplayName("recusa nome em branco")
    void recusaNomeEmBranco(final String nome) {
        assertThatIllegalArgumentException().isThrownBy(() -> new Uf(ID, 52, "GO", nome))
            .withMessageContaining("em branco");
    }

    @Test
    @DisplayName("recusa campos nulos")
    void recusaNulos() {
        assertThatNullPointerException().isThrownBy(() -> new Uf((String) null, 52, "GO", "Goiás"));
        assertThatNullPointerException().isThrownBy(() -> new Uf((UUID) null, 52, "GO", "Goiás"));
        assertThatNullPointerException().isThrownBy(() -> new Uf(ID, 52, null, "Goiás"));
        assertThatNullPointerException().isThrownBy(() -> new Uf(ID, 52, "GO", null));
    }
}
