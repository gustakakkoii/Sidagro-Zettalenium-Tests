package br.zettalenium.util;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

import br.zettalenium.test.core.Props;
import br.zettalenium.test.core.db.Database;
import br.zettalenium.test.core.db.SQL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;

import br.zettalenium.test.core.BaseTestCase;
import br.zettalenium.test.core.TestRunnerException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ZettaUtils {
    private static Logger LOGGER = LoggerFactory.getLogger(ZettaUtils.class);
    private static final String FORMATO_DATA_INPUT_DATE = "MMddyyyy";
    private static final String FORMATO_DATA_BR = "dd/MM/yyyy";
    private static final String FORMATO_DATA_HORA_MINUTO_BR = "dd/MM/yyyy HH:mm";
    private static final DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("pt","BR"));
    private static final Gson gson = new Gson();

    /**
	 * Formata data na formato padrão no Brasil
	 * @param data
	 * @return data no formato ou null, caso data seja null
	 */
	public static String formatarDataBr(final LocalDate data) {
		if (data == null) {
			return null;
		}
		return data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	}
	
	
	/**
	 * Verifica se um dado método está no stack trace da chamada atual.
	 * 
	 * @author Terra
	 */
	public static boolean isMethodInStackTrace(String methodName) {
	    final StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
	    for (int i = 3; i < stackTrace.length; i++) {
	    	if (stackTrace[i].getMethodName().equals(methodName)) {
	            return true;
	        }
	    }
	    return false;
	}
	
	
	
	/*Acima está sendo usado*/
   
	
	
	
	
	
	
	
	
	
	
	
	
    
    
	public static boolean isMacOS() {
		return System.getProperty("os.name").toLowerCase().contains("mac");
	}
	
	public static boolean isWindowsOS() {
		return System.getProperty("os.name").toLowerCase().contains("windows");
	}
	
	public static String formatarDataBrParaInputDate(Date data) {
		if (data == null) {
			return null;
		}
		return new SimpleDateFormat(FORMATO_DATA_INPUT_DATE).format(data);
	}
	
	/**
	 * Formata data na formato padrão no Brasil
	 * @param data
	 * @return data no formato ou null, caso data seja null
	 */
	public static String formatarDataBr(final Date data) {
		if (data == null) {
			return null;
		}
		return new SimpleDateFormat(FORMATO_DATA_BR).format(data);
	}
	
	
	
	public static Date obterData(final String strData) {
		try {
			return new SimpleDateFormat(FORMATO_DATA_BR).parse(strData);
		} catch (ParseException e) {
			LOGGER.error("Erro ao formatar data {} com formato {}", strData, FORMATO_DATA_BR);
		}
		return null;
	}
	
	public static java.sql.Date obterDataSQL(final String strData) {
		try {
			return new java.sql.Date(new SimpleDateFormat(FORMATO_DATA_BR).parse(strData).getTime());
		} catch (ParseException e) {
			LOGGER.error("Erro ao formatar data {} com formato {}", strData, FORMATO_DATA_BR);
		}
		return null;
	}
	
	@SuppressWarnings("unchecked")
	public static Map<String,Object> getPairAttributeValue(Object o){
		return gson.fromJson(gson.toJson(o), Map.class);
	}
	
    public static String formatarDataHoraBr(final Date data) {
        if (data == null) {
            return null;
        }
        return new SimpleDateFormat(FORMATO_DATA_HORA_MINUTO_BR).format(data);
    }
    
    public static String formatarDataHoraBrTZGMTSP(final Date data) {
        if (data == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_DATA_HORA_MINUTO_BR);
        sdf.setTimeZone(TimeZone.getTimeZone("GMT-3"));
        return sdf.format(data);
    }
    
    public static String formatarDataBrTZGMTSP(final Date data) {
        if (data == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_DATA_BR);
        sdf.setTimeZone(TimeZone.getTimeZone("GMT-3"));
        return sdf.format(data);
    }
    
	
    public static String getHojeComoData() {
        return formatarDataBr(new Date());
    }
    
    public static String getHojeComoDataHora() {
        return formatarDataHoraBr(new Date());
    }
    
    public static String getHojeMaisDiasComoDataHora(int dias) {
        return formatarDataHoraBr(new Date(System.currentTimeMillis() + (long)(dias * 8.64e+7)));
    }
    
    public static String getHojeMaisDiasComoDataHoraTZGMTSP(int dias) {
        return formatarDataHoraBrTZGMTSP(new Date(System.currentTimeMillis() + (long)(dias * 8.64e+7)));
    }
    
    public static LocalDateTime getHojeMaisDiasComoDateTZGMTSP(int dias) {
        return new Date(System.currentTimeMillis() + (long)(dias * 8.64e+7)).toInstant().atOffset(ZoneOffset.ofHours(-3)).toLocalDateTime();
    }
    
    public static Date getHojeMaisDias(int dias) {
        return new Date(System.currentTimeMillis() + (long)(dias * 8.64e+7));
    }
    
    public static String getQuantidadeAsBrString(final Object str) {
    	if (str == null) {
    		return null;
    	}
        Double d = Double.parseDouble(str.toString());
        return getQuantidadeAsBrString(d);
    }
    
    public static String getQuantidadeAsBrString(final Number n) {
        return new DecimalFormat("##.###",symbols).format(n).replaceAll("\\.", ",");
    }
    
    public static String readTextFile(final String fileName) {
        StringBuilder strBuilder = new StringBuilder();
        try(FileReader fr = new FileReader(fileName)){
            while (fr.ready()) {
                strBuilder.append((char)fr.read());
            }
        } catch (FileNotFoundException e) {
            LOGGER.error("Arquivo {} não encontrado.", fileName);
            throw new TestRunnerException(e);
        } catch (IOException e) {
            LOGGER.error("Arquivo {} teve problemas em sua leitura.", fileName);
            throw new TestRunnerException(e);
        }
        return strBuilder.toString();
    }
    
    public static Throwable getTheThrowableYouWant(Throwable t, Class<?> clazz) {
        if (t != null && !clazz.isInstance(t)) {
            do {
                t = t.getCause();
            } while (t != null && !clazz.isInstance(t));
        }
        return t;
    }
    
    public static BaseTestCase novaInstancia(Class<? extends BaseTestCase> clazz) {
        try {
            return clazz.getDeclaredConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException | NoSuchMethodException | SecurityException e) {
            LOGGER.error("Não foi possível instanciar a classe {}", clazz.getName());
            throw new TestRunnerException(e);
        }
    }
    
    public static String removerTudoNaoNumerico(String str) {
        if (str == null) {
            return null;
        }
        return str.replaceAll("[^\\d]", "");
    }
    
    public static String removerTudoNaoNumericoEZerosAEsqueda(String str) {
        if (str == null) {
            return null;
        }
        return str.replaceAll("[^\\d]", "");
    }
    
    /**
     * Converte String para Long desconsiderando qualquer caractere não numérico.
     * @author Terra
     */
    public static Long convertToLongRemovingNonNumericCharacters(String str) {
        if (str == null) {
            return null;
        }
        return Long.valueOf(str.replaceAll("[^\\d]", ""));
    }   
    
    public static void delay(double seconds) {
        try {
            Thread.sleep((int)(seconds * 1000));
        } catch (InterruptedException e) {
            //noops
        }
    }	
    
    
    /**
     * Tira n elementos da lista 'list' e coloca 'n' elementos da 'otherList' no lugar
     * @param <T> Tipo da Lista
     * @param list Lista original que terá elementos trocados
     * @param otherList Lista que possui outros elemento
     * @param numberOfElements Quantidade de elementos a trocar.
     * @author Terra
     */
    public static <T> void swapElements(final List<T> list, final List<T> otherList, int numberOfElements) {
    	otherList.removeAll(list);
        for (int i = 0; i< numberOfElements; i++) {
        	list.remove(0); //tiro 1 da lista original
        }
        for (int i = 0; i< numberOfElements; i++) {
        	list.add((T)otherList.remove(0)); //coloco 1 da outra lista	
        }
        
    }
    
    
    @SafeVarargs
	public static <T> T getFirstNotNull(T... values) {
    	for (T t : values) {
    		if (t != null) {
    			return t;
    		}
    	}
    	return null;
    }
    
    
    
    
}
