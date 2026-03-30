package br.zettalenium.test.core.db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.commons.dbcp2.BasicDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

import com.google.common.base.Strings;

import br.zettalenium.test.core.Props;
import br.zettalenium.test.core.TestRunnerException;

public class Database {
    private static Logger LOGGER = LoggerFactory.getLogger(Database.class);
    
    private static BasicDataSource dataSource;
    
    private static BasicDataSource getDataSource() {
        if (dataSource == null && !Props.databaseUrl().isBlank()) {
            BasicDataSource ds = new BasicDataSource();
            ds.setUrl(Props.databaseUrl());
            ds.setUsername(Props.databaseUser());
            ds.setPassword(Props.databasePassword());
            ds.setDefaultAutoCommit(false);
            dataSource = ds;
        }
        return dataSource;
    }
    
    private static final void runSqlStatement(List<SQL> sqls, final Connection conn) {
        Map<String,List<Object>> vars = new HashMap<>();
    	for (SQL sql : sqls) {
            LOGGER.debug("Running {} with {}", sql.getSourceFileName(), sql.getParams());

            String sqlMultipleDone = sql.done();
            
            for (String sqlLinha : sqlMultipleDone.split(";")) {
                sqlLinha = sqlLinha.trim();
                try(Statement st = conn.createStatement()){
                    if (sqlLinha.startsWith("var")) { //se for uma declaração de variável dentro do SQL
                        sqlLinha = sqlLinha.substring(4);
                        String varName = sqlLinha.substring(0,sqlLinha.indexOf("=")).trim();
                        sqlLinha = sqlLinha.substring(sqlLinha.indexOf("=")+1).trim();
                        vars.put(varName, new LinkedList<>());
                        try (ResultSet rs = st.executeQuery(sqlLinha)){
                            while (rs.next()) {
                                Object varValue = rs.getObject(1);
                                vars.get(varName).add(varValue);
                            }
                        }
                        if (!vars.get(varName).isEmpty()) {
                        	 LOGGER.debug("A variável {} recebeu o valor {}", varName, vars.get(varName));
                        }else {
                            LOGGER.debug("A variável {} não foi inicializada durante a execução do script SQL", varName);
                        }
                    } else if (sqlLinha.startsWith("execute")) { //se for uma declaração de variável dentro do SQL
                    	executeSql(conn, sqlLinha, vars);
                    } else {
                        if (!vars.isEmpty()) { // se tiver variáveis locais criadas no SQL
                            for (Entry<String, List<Object>> entry : vars.entrySet()) {
                            	if (!entry.getValue().isEmpty()) {
                            		sqlLinha = sqlLinha.replaceAll(":" + entry.getKey(), "(" + entry.getValue().stream().map(o -> o.toString()).collect(Collectors.joining(",")) + ")");
                            	} else {
                            		sqlLinha = sqlLinha.replaceAll(":" + entry.getKey(), "(-1)");
                            	}
                            }
                        }
                        int result = st.executeUpdate(sqlLinha);
                        LOGGER.debug("OK({}) [{}]", result, sqlLinha);
                    }
                } catch (SQLException e) {
                    LOGGER.error("ERROR({}) [{}]", e.getMessage(), sqlLinha,e);
                    throw new TestRunnerException(e);
                }
            }
        }
    }

    /**
     * Executa múltiplas instruções SQL.
     */ 
    public static final void runSqlStatement(List<SQL> sqls) {
    	final BasicDataSource ds = getDataSource();
    	if (ds == null) {
    	    LOGGER.warn("Verificação em Banco de Dados desativada");
    	    return;
    	}
    	
        try (final Connection conn = ds.getConnection()) {
        	runSqlStatement(sqls, conn);
            conn.commit();
            LOGGER.debug("COMMITTED");
        } catch (SQLException e) {
            LOGGER.error("Erro ao comitar e fechar conexão na execução de instruções ({})", e.getMessage(), e);
            throw new TestRunnerException(e);
        }
    }
    
    /**
     * Executa uma instrução SQL. 
     * Na verdade, chama o SQL múltiplo com uma lista de tamanho 1.
     */
    public static final void runSqlStatement(SQL sql) {
        List<SQL> sqls = new ArrayList<>(1);
        sqls.add(sql);
        runSqlStatement(sqls);
    }

    
    /**
     * Retorna uma consulta em banco de dados que retorna múltiplas linhas.
     */
    public static List<Object[]> sqlMultiple(final SQL sql) {
    	final BasicDataSource ds = getDataSource();
    	if (ds == null) {
    	    LOGGER.warn("Verificação em Banco de Dados desativada");
    	    return null;
    	}
    	
        LOGGER.debug("Running {} with {}", sql.getSourceFileName(), sql.getParams());
        
        String sqlDone = sql.done();
        final List<Object[]> results = new LinkedList<Object[]>();
        
        try(Connection conn = ds.getConnection(); Statement st = conn.createStatement()){
            LOGGER.debug("QUERY [{}]", sqlDone);
            ResultSet rs = st.executeQuery(sqlDone);
            final int columnCount = rs.getMetaData().getColumnCount();
            
            while (rs.next()) {
                Object r[] = new Object[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    r[i] = rs.getObject(i+1);               
                }
                results.add(r);
            }
        }catch(SQLException e) {
            LOGGER.error("Erro ao comitar e fechar conexão na execução de uma consulta específica ({})", e.getMessage(), e);
            throw new TestRunnerException(e);
        }
        return results;
    }    
    
    
    /**
     * Retorna uma consulta em banco de dados que retorna apenas uma única linha.
     * Na verdade, chama o SQL múltiplo e retorna o único resultado.
     */
    public static Object[] sqlSingle(final SQL sql) {
        List<Object[]> l = sqlMultiple(sql);
        if (l != null && l.size() > 1) {
            StringBuilder originalResultsAsString = new StringBuilder();
            for (Object[] or : l) {
                originalResultsAsString.append(Arrays.toString(or));
            }
            Assert.assertEquals(1, l.size(), String.format(
                    "Consulta retornou mais de 1 único registro para teste. Resultado: %s",originalResultsAsString));   
        }
        return (l != null && l.size() > 0) ? l.get(0) : null;
    }    
    
    
    
    public static void cleanDatabase() {
        final List<Object[]> result = sqlMultiple(new SQL("cleanDatabase001.sql"));
        
        final String fileTablesWithoutMcid = "tables-without-mcid";
        
        final List<String> tables = result.stream().map(o -> o[0].toString().toUpperCase()).collect(Collectors.toList());
        
        try {
			String tablesWithouMcid[] = new String(Files.readAllBytes(Paths.get(Props.resourceFolder(),fileTablesWithoutMcid))).trim().replaceAll("\r", "").split("\n");

			LOGGER.trace("Serão ignoradas as seguintes {} tabelas: {}", tablesWithouMcid.length, Arrays.toString(tablesWithouMcid));
			tables.removeAll(Arrays.stream(tablesWithouMcid).collect(Collectors.toList()));
	        
	        List<SQL> sqls = new LinkedList<SQL>();
	        sqls.add(new SQL("fks.sql").addParam("enable", 0));
	        /*para cada tabela*/
	        for(String table : tables) {
	            sqls.add(new SQL("cleanDatabase002.sql").addParam("tableName", table));
	        }
	        sqls.add(new SQL("cleanDatabase003.sql"));
	        sqls.add(new SQL("cleanDatabase004.sql"));
	        sqls.add(new SQL("fks.sql").addParam("enable", 1));
	        
	        runSqlStatement(sqls);
        } catch (IOException e) {
        	throw new RuntimeException("Não foi possível ler o arquivo ", e);
		}
    }
    
    /**
     * Método criado para chamar um outro arquivo de clean usando
     * a lista de variáveis do arquivo de origem.
     * @author Terra
     */
    private static void executeSql(final Connection conn, final String sqlLine, Map<String, List<Object>> vars) throws SQLException {
    	String sqlFile = null;
    	String varName = null;
    	List<Object> idExternos = null;
    	Pattern pattern = Pattern.compile("execute(.*)using(.*)");
    	Matcher matcher = pattern.matcher(sqlLine);
    	if (matcher.find()) {
    	    sqlFile = matcher.group(1).trim();
    	    varName = matcher.group(2).trim();
    	}
    	
    	if (Strings.isNullOrEmpty(sqlFile) || Strings.isNullOrEmpty(varName)) {
    		LOGGER.warn("Não informou o nome do arquivo e/ou a variável de entrada para o SQL.\nUso: {}\nInformado: {}",
    				"execute [nome-arquivo] using [nome-variável]", sqlLine);
    		return;
    	}
    	
    	idExternos = vars.get(varName);
    	if (idExternos == null || idExternos.isEmpty()) {
    		LOGGER.warn("Não existe a variável {} informada como entrada de IDEXTERNO para o SQL {}. Informado: {}", varName, sqlFile, sqlLine);
    		return;
    	}
    	
    	List<SQL> sqls = new LinkedList<SQL>();
    	for (Object idExterno : idExternos) {
    		sqls.add(new SQL(sqlFile).addParam("idExterno", idExterno));
    	}
    	runSqlStatement(sqls, conn);
	}
    
}
