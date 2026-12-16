package br.com.vovolinux.dominios.cor;

import module java.base;

import org.springframework.stereotype.Component;

/// Catálogo fixo de cores, em memória, ordenado por nome.
///
/// Os ids são públicos e estáveis: a API consumidora pode guardá-los.
/// Não altere um id já publicado.
@Component
public final class CatalogoCores {

    private final List<Cor> cores = Stream.of(
            new Cor("4ce18b6a-50fb-42c7-ae7d-b7d0546c437f", "Amarelo"),
            new Cor("8a135602-4d8d-4292-a26a-3ec4e125fe81", "Azul"),
            new Cor("e86af5fe-791a-4361-ae47-04131982c4e3", "Branco"),
            new Cor("6a98a121-102a-4b36-8606-323502d706b9", "Cinza"),
            new Cor("4f54e713-2093-41c0-8516-7f36adfdd323", "Laranja"),
            new Cor("dc32a688-22cf-403a-97f6-e7a197218b16", "Marrom"),
            new Cor("30478649-eb8f-4a76-ab8e-d52516c12d4d", "Preto"),
            new Cor("22be5b9d-1f04-409d-8616-6e1ed5192ff6", "Rosa"),
            new Cor("c7e28ef5-3f2d-4246-bbc8-dbbabd15ad6c", "Roxo"),
            new Cor("4fca9535-ae7b-460e-a3c7-7f68a396dfed", "Verde"),
            new Cor("863ff446-f249-4606-ba75-b45088ebcba9", "Vermelho"))
        .sorted(Comparator.comparing(Cor::nome))
        .toList();

    /// Todas as cores, em ordem alfabética de nome.
    ///
    /// @return lista imutável
    public List<Cor> listar() {
        return cores;
    }
}
