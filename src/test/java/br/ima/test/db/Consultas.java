package br.ima.test.db;

import br.zettalenium.test.core.db.Database;
import br.zettalenium.test.core.db.SQL;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Consultas {
    private static final Logger LOGGER = LogManager.getLogger(Consultas.class);

    /**
     * Executa uma consulta que retorna apenas uma linha e uma coluna.
     *
     * @param sql  consulta SQL a ser executada
     * @param tipo tipo esperado do retorno
     * @param <T>  tipo genérico do valor retornado
     * @return valor da primeira coluna da primeira linha ou {@code null}
     */
    private static <T> T obterValorUnico(SQL sql, Class<T> tipo) {
        Object[] row = Database.sqlSingle(sql);

        if (row == null || row.length == 0 || row[0] == null) {
            return null;
        }

        return tipo.cast(row[0]);
    }

    /**
     * Retorna o ID de um estabelecimento agropecuário a partir do nome informado.
     * Usa a consulta definida em {@code estabelecimento-id.sql}.
     *
     * @param nomeEstabelecimento nome do estabelecimento a ser buscado
     * @return ID encontrado ou {@code null}
     */
    public static Long obterIdEstabelecimentoAgropecuarioPeloCampoNome(String nomeEstabelecimento) {
        LOGGER.trace("Buscando o ID de um estabelecimento pelo nome.");
        SQL sql = new SQL("estabelecimento-id.sql").addParam("nomeEstabelecimento", nomeEstabelecimento);

        return obterValorUnico(sql, Long.class);
    }

    /**
     * Retorna o ID de um recinto/estabelecimento de eventos pecuários a partir do nome informado.
     * Usa a consulta definida em {@code recintoeventos-id.sql}.
     *
     * @param nomeRecinto nome do recinto a ser buscado
     * @return ID encontrado ou {@code null}
     */
    public static Long obterIdRecintoEventoPecuarioPeloCampoNome(String nomeRecinto) {
        LOGGER.trace("Buscando o ID de um recinto pelo nome.");
        SQL sql = new SQL("recintoeventos-id.sql").addParam("nomeRecinto", nomeRecinto);

        return obterValorUnico(sql, Long.class);
    }

    /**
     * Retorna o ID de uma exploração pecuária a partir do nome informado.
     * Usa a consulta definida em {@code exploracaopecuaria-id.sql}.
     *
     * @param codigoMapa código MAPA da espécie relacionada à exploração
     * @return ID encontrado ou {@code null}
     */
    public static Long obterIdExploracaoPecuariaPeloCampoMapa(String codigoMapa) {
        LOGGER.trace("Buscando o ID de uma exploração pecuária.");
        SQL sql = new SQL("exploracaopecuaria-id.sql").addParam("codigoMapa", codigoMapa);

        return obterValorUnico(sql, Long.class);
    }
}
