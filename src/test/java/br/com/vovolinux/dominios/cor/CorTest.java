package br.com.vovolinux.dominios.cor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Cor")
class CorTest {

    private static final String ID = "8a135602-4d8d-4292-a26a-3ec4e125fe81";

    @Test
    @DisplayName("cria a cor a partir do id canônico em texto")
    void criaComIdEmTexto() {
        assertThat(new Cor(ID, "Azul")).isEqualTo(new Cor(UUID.fromString(ID), "Azul"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1-1-1-1-1", "8A135602-4D8D-4292-A26A-3EC4E125FE81"})
    @DisplayName("recusa id fora do formato canônico")
    void recusaIdNaoCanonico(final String id) {
        assertThatIllegalArgumentException().isThrownBy(() -> new Cor(id, "Azul"))
            .withMessageContaining("formato canônico");
    }

    @Test
    @DisplayName("recusa id que não é UUID")
    void recusaIdInvalido() {
        assertThatIllegalArgumentException().isThrownBy(() -> new Cor("azul", "Azul"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    @DisplayName("recusa nome em branco")
    void recusaNomeEmBranco(final String nome) {
        assertThatIllegalArgumentException().isThrownBy(() -> new Cor(ID, nome))
            .withMessageContaining("em branco");
    }

    @Test
    @DisplayName("recusa id e nome nulos")
    void recusaNulos() {
        assertThatNullPointerException().isThrownBy(() -> new Cor((String) null, "Azul"));
        assertThatNullPointerException().isThrownBy(() -> new Cor((UUID) null, "Azul"));
        assertThatNullPointerException().isThrownBy(() -> new Cor(ID, null));
    }
}
