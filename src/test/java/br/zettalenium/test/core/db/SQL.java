package br.zettalenium.test.core.db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeSet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.zettalenium.test.core.Props;

public class SQL {
    private static Logger LOGGER = LoggerFactory.getLogger(SQL.class);
    
    private String sourceFileName;
    private String sql;
    private Map<String,Object> params = new HashMap<>();
    
    public SQL(String sqlOrFileName) {
        if (sqlOrFileName.endsWith(".sql")) {
            LOGGER.trace("Creating SQL from {}", sqlOrFileName);
            this.sourceFileName = sqlOrFileName;
            try {
                this.sql = new String(Files.readAllBytes(Paths.get(Props.resourceFolder(),"queries",sqlOrFileName))).trim();
            } catch (NoSuchFileException e){
                throw new AssertionError("Arquivo '" + sql + "' não existe.", e);
            } catch (IOException e) {
                throw new AssertionError("Erro ao ler arquivo '" + sql + "'", e);
            }
        }else {
            LOGGER.warn("Consulta não persistida em arquivo SQL. Favor utilizar: new SQL(\"nomeArquivo.sql\")");
            this.sql = sqlOrFileName.trim();
        }
        this.sql = sql.replaceAll("(?m)^--.*", "").replaceAll("\n", " ").replaceAll("\r", " ").replaceAll("\t", " ").replaceAll(" +", " ");
    }
    
    public SQL addParam(String key, Object value) {
        this.params.put(key, value);
        return this;
    }
    
    public String done() {
        String sqlDone = this.sql;
        
        /**
         * Como troca o parâmetro, pode ser que existam dois parametros: :param e :paramA.
         * Se eu substituir :param primeiro com '12' ele vai destruir o ":paramA" que ficará "12A".
         * Logo, ordeno a lista para substituir primeiro os maiores que evita isso. 
         */
        TreeSet<Entry<String,Object>> sortedParams = new TreeSet<>(new Comparator<Entry<String,Object>>() {
            @Override
            public int compare(Entry<String, Object> p1, Entry<String, Object> p2) {
                return p2.getKey().compareTo(p1.getKey());
            }
        });
        sortedParams.addAll(this.params.entrySet());
        
        for (Entry<String,Object> entry : sortedParams) {
            /*LOGGER.debug("Substituindo param '{}'", entry.getKey());*/
            if (entry.getValue() == null) {
                LOGGER.error("Parâmetro '{}' é nulo, portanto não foi substituído. Potencial erro!", entry.getKey());
                continue;
            }
            
            if (!(entry.getValue() instanceof Iterable<?>)) {
                sqlDone = sqlDone.replaceAll(":" + entry.getKey(), entry.getValue().toString());
            } else {
                /*Modificação feita por Terra*/
                final StringBuilder strBuilder = new StringBuilder();
                
                Iterable<?> iterable = (Iterable<?>) entry.getValue();
                iterable.forEach(el -> strBuilder.append((el instanceof String ? "'" + el + "'" : el) + ","));
                strBuilder.deleteCharAt(strBuilder.length()-1); //exclui a última vírgula
                
                sqlDone = sqlDone.replaceAll(":" + entry.getKey(), "(" + strBuilder + ")"); 
            }
            
        }
        return sqlDone;
    }
    
    public final String getSourceFileName() {
        return this.sourceFileName;
    }
    
    public Map<String,Object> getParams() {
        return params;
    }
}