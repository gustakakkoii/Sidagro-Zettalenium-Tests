package br.ima.test.util;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum EstadoEnum {
    ACRE("AC", "Acre"),
    ALAGOAS("AL", "Alagoas"),
    AMAPA("AP", "Amapá"),
    AMAZONAS("AM", "Amazonas"),
    BAHIA("BA", "Bahia"),
    CEARA("CE", "Ceará"),
    DISTRITO_FEDERAL("DF", "Distrito Federal"),
    ESPIRITO_SANTO("ES", "Espírito Santo"),
    GOIAS("GO", "Goiás"),
    MARANHAO("MA", "Maranhão"),
    MATO_GROSSO("MT", "Mato Grosso"),
    MATO_GROSSO_DO_SUL("MS", "Mato Grosso do Sul"),
    MINAS_GERAIS("MG", "Minas Gerais"),
    PARA("PA", "Pará"),
    PARAIBA("PB", "Paraíba"),
    PARANA("PR", "Paraná"),
    PERNAMBUCO("PE", "Pernambuco"),
    PIAUI("PI", "Piauí"),
    RIO_DE_JANEIRO("RJ", "Rio de Janeiro"),
    RIO_GRANDE_DO_NORTE("RN", "Rio Grande do Norte"),
    RIO_GRANDE_DO_SUL("RS", "Rio Grande do Sul"),
    RONDONIA("RO", "Rondônia"),
    RORAIMA("RR", "Roraima"),
    SANTA_CATARINA("SC", "Santa Catarina"),
    SAO_PAULO("SP", "São Paulo"),
    SERGIPE("SE", "Sergipe"),
    TOCANTINS("TO", "Tocantins");

    private final String sigla;
    private final String extenso;

    EstadoEnum(String sigla, String extenso) {
        this.sigla = sigla;
        this.extenso = extenso;
    }

    /**
     * Converte um texto para {@link EstadoEnum}.
     *
     * @param valor sigla, nome por extenso ou nome do enum
     * @return {@link EstadoEnum} correspondente ou {@code null} se inválido
     *
     * @author João Victor de Morais
     */
    public static EstadoEnum fromExtenso(String valor) {
        return Arrays.stream(values())
                .filter(e -> e.extenso.equals(valor))
                .findFirst()
                .orElse(null);
    }
}