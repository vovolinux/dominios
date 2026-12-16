package br.com.vovolinux.dominios.uf;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// Consulta do domínio de unidades federativas.
@RestController
@RequestMapping("/api/v1/uf")
public final class UfController {

    private final CatalogoUfs catalogo;

    /// @param catalogo catálogo de UFs
    public UfController(final CatalogoUfs catalogo) {
        this.catalogo = catalogo;
    }

    /// Lista as UFs em ordem alfabética de sigla.
    ///
    /// @return UFs com id, código IBGE, sigla e nome
    @GetMapping
    public List<Uf> listar() {
        return catalogo.listar();
    }
}
