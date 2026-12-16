package br.com.vovolinux.dominios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/// Ponto de entrada da API de Domínios.
///
/// Publica, somente para leitura, os domínios de cores (`/api/v1/cores`)
/// e de unidades federativas (`/api/v1/uf`).
@SpringBootApplication
public class DominiosApplication {

    /// Sobe a aplicação.
    ///
    /// @param args argumentos de linha de comando repassados ao Spring Boot
    public static void main(final String[] args) {
        SpringApplication.run(DominiosApplication.class, args);
    }
}
