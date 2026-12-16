package br.com.vovolinux.dominios.uf;

import module java.base;

/// Uma unidade federativa (UF), com os dados oficiais do IBGE.
///
/// @param id         identificador fixo e público da UF; não muda entre versões
/// @param codigoIbge código da UF no IBGE, de 11 a 53
/// @param sigla      sigla com duas letras maiúsculas
/// @param nome       nome da UF
public record Uf(UUID id, int codigoIbge, String sigla, String nome) {

    private static final int MENOR_CODIGO_IBGE = 11;
    private static final int MAIOR_CODIGO_IBGE = 53;
    private static final Pattern FORMATO_SIGLA = Pattern.compile("[A-Z]{2}");

    /// Valida os campos: todos são obrigatórios, o código IBGE fica entre 11 e 53,
    /// a sigla tem duas letras maiúsculas e o nome não pode ficar em branco.
    public Uf {
        Objects.requireNonNull(id, "id é obrigatório");
        Objects.requireNonNull(sigla, "sigla é obrigatória");
        Objects.requireNonNull(nome, "nome é obrigatório");
        if (codigoIbge < MENOR_CODIGO_IBGE || codigoIbge > MAIOR_CODIGO_IBGE) {
            throw new IllegalArgumentException("código IBGE fora da faixa de 11 a 53: " + codigoIbge);
        }
        if (!FORMATO_SIGLA.matcher(sigla).matches()) {
            throw new IllegalArgumentException("sigla deve ter duas letras maiúsculas: " + sigla);
        }
        if (nome.isBlank()) {
            throw new IllegalArgumentException("nome da UF não pode ficar em branco");
        }
    }

    /// Cria a UF a partir do id em texto, no formato canônico do UUID (minúsculo, com hífens).
    ///
    /// O texto é validado antes de delegar ao construtor canônico, porque `UUID.fromString`
    /// também aceita formas não canônicas (como `1-1-1-1-1`), que não podem entrar no catálogo.
    Uf(final String id, final int codigoIbge, final String sigla, final String nome) {
        final UUID uuid = UUID.fromString(Objects.requireNonNull(id, "id é obrigatório"));
        if (!uuid.toString().equals(id)) {
            throw new IllegalArgumentException("id fora do formato canônico: " + id);
        }
        this(uuid, codigoIbge, sigla, nome);
    }
}
