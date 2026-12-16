package br.com.vovolinux.dominios;

import static org.assertj.core.api.Assertions.assertThatNoException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Aplicação")
class DominiosApplicationTest {

    @Test
    @DisplayName("sobe pelo main sem erros")
    void sobePeloMain() {
        assertThatNoException().isThrownBy(() -> DominiosApplication.main(new String[] {"--spring.main.web-application-type=none"}));
    }
}
