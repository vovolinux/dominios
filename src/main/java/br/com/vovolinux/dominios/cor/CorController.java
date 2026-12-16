package br.com.vovolinux.dominios.cor;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// Consulta do domínio de cores.
@RestController
@RequestMapping("/api/v1/cores")
public final class CorController {

    private final CatalogoCores catalogo;

    /// @param catalogo catálogo de cores
    public CorController(final CatalogoCores catalogo) {
        this.catalogo = catalogo;
    }

    /// Lista as cores em ordem alfabética de nome.
    ///
    /// @return cores com id e nome
    @GetMapping
    public List<Cor> listar() {
        return catalogo.listar();
    }
}
