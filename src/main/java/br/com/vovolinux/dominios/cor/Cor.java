package br.com.vovolinux.dominios.cor;

import module java.base;

/// Uma cor do domínio de cores.
///
/// @param id   identificador fixo e público da cor; não muda entre versões
/// @param nome nome da cor
public record Cor(UUID id, String nome) {

    /// Valida os campos: id e nome são obrigatórios, e o nome não pode ficar em branco.
    public Cor {
        Objects.requireNonNull(id, "id é obrigatório");
        Objects.requireNonNull(nome, "nome é obrigatório");
        if (nome.isBlank()) {
            throw new IllegalArgumentException("nome da cor não pode ficar em branco");
        }
    }

    /// Cria a cor a partir do id em texto, no formato canônico do UUID (minúsculo, com hífens).
    ///
    /// O texto é validado antes de delegar ao construtor canônico, porque `UUID.fromString`
    /// também aceita formas não canônicas (como `1-1-1-1-1`), que não podem entrar no catálogo.
    Cor(final String id, final String nome) {
        final UUID uuid = UUID.fromString(Objects.requireNonNull(id, "id é obrigatório"));
        if (!uuid.toString().equals(id)) {
            throw new IllegalArgumentException("id fora do formato canônico: " + id);
        }
        this(uuid, nome);
    }
}
