package br.zettalenium.test.core.db;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.zettalenium.test.core.BaseTestCase;
import br.zettalenium.test.core.Props;

public class Cleaner {
	private static Logger LOGGER = LoggerFactory.getLogger(BaseTestCase.class);
	
	private static Map<String,Integer> PRECEDENCE_ANALYSIS = new HashMap<>(); 
	
	/**
	 * Configura a precedência. Por exemplo:
	 * Cenário: Em Departamento e funcionário, onde funcionário está vinculado a uma departamento. 
	 * Cleaner.setup(Pair.of("funcionario", 1), Pair.of("departamento", 0));
	 * Isto é, primeiro faz o clean de funcionário para depois fazer o clean de departamento.
	 * @author Terra
	 */
	public static void setup(@SuppressWarnings("unchecked") Pair<String,Integer>... pairs) {
		for (Pair<String,Integer> pair : pairs) {
			PRECEDENCE_ANALYSIS.put(pair.getLeft(), pair.getRight());
		}
	}
	
	
	public static final void clean(Method m) throws SecurityException {
	    if (m.getAnnotation(Clean.class) == null && 
	    		m.getAnnotation(CleanIgnored.class) == null &&
	    		m.getDeclaringClass().getAnnotation(CleanIgnored.class) == null) {
	        LOGGER.warn("MÉTODO SEM CLEAN. Mesmo se não tiver nada a limpar, utilizar @CleanIgnored.");
	    }
	    
	    if (!"local".equals(Props.ambiente()) && 
	            (m.getAnnotation(NoCleanBefore.class) != null ||
	             m.getAnnotation(NoCleanAfter.class) != null)) {
            LOGGER.warn("MÉTODOS NÃO PERMITIDOS FORA DE LOCAL. As anotações 'NoCleanBefore' e 'NoCleanAfter' não devem ser utilizadas fora do ambiente de desenvolvimento.");
        }
	    
        Clean c = m.getAnnotation(Clean.class);
        if (c != null) {
            runClean(c.value());
        }
        
    }

	private static void runClean(String... cleans) {
		List<SQL> sqls = new LinkedList<>();
		for (String aClean : cleans) {
		    String pair[] = aClean.split(":");
		    SQL sqlClean = new SQL(pair[0].toLowerCase() + "-clean.sql"); 
		    if (pair[1].contains(",")) {
		        String ids[] = pair[1].split(",");
		        for (int i=0; i<ids.length; i++) {
		            sqlClean.addParam("id" + (i+1), ids[i]);
		        }
		    } else {
		        sqlClean.addParam("id", pair[1]);
		        sqlClean.addParam("id1", pair[1]);
		    }
		    
		    sqls.add(sqlClean);
		}
		
		Collections.sort(sqls, new Comparator<SQL>() {
		    @Override
		    public int compare(SQL sql1, SQL sql2) {
		        return PRECEDENCE_ANALYSIS.getOrDefault(sql2.getSourceFileName(), 0)
		                .compareTo(PRECEDENCE_ANALYSIS.getOrDefault(sql1.getSourceFileName(), 0));
		    }
		});
		
		Database.runSqlStatement(sqls);
	}
	
}
