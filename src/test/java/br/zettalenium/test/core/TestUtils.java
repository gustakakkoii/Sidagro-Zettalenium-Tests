package br.zettalenium.test.core;

import java.io.*;
import java.lang.reflect.Type;
import java.security.SecureRandom;
import java.text.Normalizer;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import br.ima.test.util.EstadoEnum;
import org.apache.commons.lang3.tuple.Pair;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.*;

/**
 * Classe que agrupa método utilitários que são usados em casos de testes.
 * 
 * @author Terra
 */
public class TestUtils {
    private static final Logger LOGGER = LoggerFactory.getLogger(TestUtils.class);
    public static final String RESOURCE_FOLDER = "src/test/resources";
    public static final String FORMATO_DATA_BR = "dd-MM-yyyy";
	private static final Pattern ARRAY_TOKEN_PATTERN = Pattern.compile("^(.+)\\[(\\d+)]$");

    private TestUtils() {}

    /**
     * Adapta o valor recebido para a máscara de números reais usada no front.
     *
     * @param number valor numérico a ser adaptado; pode ser null
     * @return valor adaptado ou null se a entrada for null
     * @author Joao
     */
    public static Double adaptToFloatMask(Double number) {
        if (number == null) {
            return null;
        }

        if (Math.abs(number) >= 100) {
            return number / 100.0;
        }

        return number;
    }

    /**
     * Converte o valor recebido em uma lista de strings.
     * Aceita List, array ou string (com itens separados por vírgula ou ponto e vírgula).
     *
     * @param value valor a ser normalizado.
     * @return lista de strings representando os itens a selecionar.
     */
    public static List<String> normalizeValues(Object value) {
        if (value instanceof List<?> list) {
            return list.stream().map(Object::toString).toList();
        }

        if (value instanceof Object[] array) {
            return Arrays.stream(array).map(Object::toString).toList();
        }

        return Arrays.stream(value.toString().split("[,;]"))
                .map(String::trim)
                .toList();
    }

    /**
	/**
	 * Gera uma String aleatória de tamanho pré-definido
	 *
	 * @param length tamanho da string desejada
	 * @return String aleatória com o tamanho do parâmetro passado
     * @author Joao
	 */
	public static String randomString(int length) {
		String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
		SecureRandom random = new SecureRandom();
		StringBuilder sb = new StringBuilder(length);

		for (int i = 0; i < length; i++) {
			int index = random.nextInt(chars.length());
			sb.append(chars.charAt(index));
		}

		return sb.toString();
	}

	/**
     * Gera um número de CPF válido (com os dígitos verificadores corretos).
     * @return String representando um CPF válido no formato "NNNNNNNNNDD"
     * @author Joao
     */
    public static String gerarCpfValido() {
        Random random = new Random();
        int[] numeros = new int[9];

        for (int i = 0; i < 9; i++) {
            numeros[i] = random.nextInt(10);
        }

        int soma = 0;
        for (int i = 0; i < 9; i++) {
            soma += numeros[i] * (10 - i);
        }
        int dv1 = 11 - (soma % 11);
        dv1 = (dv1 >= 10) ? 0 : dv1;

        soma = 0;
        for (int i = 0; i < 9; i++) {
            soma += numeros[i] * (11 - i);
        }
        soma += dv1 * 2;
        int dv2 = 11 - (soma % 11);
        dv2 = (dv2 >= 10) ? 0 : dv2;

        StringBuilder cpf = new StringBuilder();
        for (int num : numeros) {
            cpf.append(num);
        }
        cpf.append(dv1).append(dv2);

        return cpf.toString();
    }


    /**
     * Remove acentos de uma string e converte todos os caracteres para maiúsculo.
     * @param input A string de entrada a ser normalizada. Pode ser {@code null}.
     * @return A string sem acentos e em maiúsculo, ou {@code null} se a entrada for {@code null}.
     * @author Joao
     */
    public static String removeAccentsAndToUpper(String input) {
        if (input == null) {
            return null;
        }

        String normalizado = Normalizer.normalize(input, Normalizer.Form.NFD);

        String semAcentos = normalizado.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");

        return semAcentos.replace(" ","_").toUpperCase();
    }

    /**
     * Método que formata um cpf para adicionar máscara
     * @param cpf CPF completo.
     * @return CPF formatado
     * @author Joao
     */
    public static String formatCpfWithMask(String cpf) {
        String digitsOnly = removerTudoNaoNumerico(cpf);
        if (digitsOnly == null || digitsOnly.length() != 11) {
            throw new IllegalArgumentException("CPF must contain exactly 11 digits");
        }
        return digitsOnly.replaceFirst("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
    }


	/**
	 * Método que formata um CNPJ para adicionar máscara
	 * @param cnpj CNPJ completo.
	 * @return CNPJ formatado
	 * @author Marcos
	 */
	public static String formatCnpjWithMask(String cnpj) {
		String digitsOnly = removerTudoNaoNumerico(cnpj);
		if (digitsOnly == null || digitsOnly.length() != 14) {
			throw new IllegalArgumentException("CNPJ must contain exactly 14 digits");
		}
		return digitsOnly.replaceFirst("(\\d{2})(\\d{3})(\\d{3})(\\d{4})(\\d{2})", "$1.$2.$3/$4-$5");
	}


	/**
     * Converte uma String "Sim"/"Não" para booleano.
     *
     * @param valorTexto A string a ser convertida ("Sim" ou "Não", sem diferenciar maiúsculas/minúsculas).
     * @return true se for "Sim", false se for "Não".
     * @throws IllegalArgumentException se o valor não for reconhecido.
     */
    public static boolean converterSimNaoParaBooleano(String valorTexto) {
        if (valorTexto == null) {
            throw new IllegalArgumentException("O valor não pode ser nulo.");
        }

        switch (valorTexto.trim().toLowerCase()) {
            case "sim":
                return true;
            case "não":
            case "nao":
                return false;
            default:
                throw new IllegalArgumentException(
                        "Valor inválido: " + valorTexto + ". Esperado: 'Sim' ou 'Não'."
                );
        }
    }


    /**
     * Converte um Booleano para "Sim"/"Não".
     *
     * @param valorBoolean O Boolean a ser convertido
     * @return Sim se for "true", Não se for "false".
     * @throws IllegalArgumentException se o valor não for reconhecido.
     */
    public static String toSimNao(Boolean valorBoolean) {
        if (valorBoolean == null) {
            throw new IllegalArgumentException("O valor não pode ser nulo.");
        }

        return valorBoolean ? "Sim" : "Não";
    }


    /**
     * Método privado que verifica se um 'text' contém tudo dentro de um 'expectedFragment'  
     * @param text Texto completo.
     * @param expectedTextFragmentOrRE Fragmento a ser verificado ou uma expressão regular.
     * @return Está contido?
     * @author Terra
     */
    public static boolean ourContains(final String text, final String expectedTextFragmentOrRE) {
    	final String adjustedText = text.trim().toUpperCase().replaceAll("\"", "").replaceAll("\\*", "").replaceAll(":", "");
    	final String adjustedTextFragmentOrRE = expectedTextFragmentOrRE.trim().toUpperCase().replaceAll("\"", "").replaceAll("\\*", "").replaceAll(":", "");
    	
    	return adjustedText.contains(adjustedTextFragmentOrRE) || Pattern.compile(expectedTextFragmentOrRE,Pattern.CASE_INSENSITIVE).matcher(adjustedText).matches();
    }

    /**
     * Verifica se uma data em formato ISO 8601 com nanosegundos é igual a uma data no formato dd/MM/yyyy HH:mm:ss.
     *
     * @param isoDateTime      Data em formato ISO 8601 com nanosegundos (ex: "2025-08-05T13:49:16.269956749")
     * @param formattedDateStr Data no formato brasileiro "dd/MM/yyyy HH:mm:ss" (ex: "05/08/2025 13:49:16")
     * @return true se as datas forem iguais (até segundos), false caso contrário
     */
    public static boolean compararDatas(String isoDateTime, String formattedDateStr) {
        try {
            LocalDateTime date1 = LocalDateTime.parse(isoDateTime).truncatedTo(ChronoUnit.SECONDS);

            DateTimeFormatter brazilianFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            LocalDateTime date2 = LocalDateTime.parse(formattedDateStr, brazilianFormatter);

            return date1.equals(date2);
        } catch (Exception e) {
            return false;
        }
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

    /**
     * Converte milissegundos desde o Epoch para data no formato padrão brasileiro
     * @return Data no formato br
     * @author João Victor
     */
    public static String formatarDataBr(long millis) {
        // Cria um objeto Date a partir do timestamp em milissegundos
        Date date = new Date(millis);
        return new SimpleDateFormat(FORMATO_DATA_BR).format(date);
	}
	
	
	public static Date obterDataBr(final String strData) {
		try {
			return new SimpleDateFormat(FORMATO_DATA_BR).parse(strData);
		} catch (ParseException e) {
			LOGGER.error("Erro ao formatar data {} com formato {}", strData, FORMATO_DATA_BR);
		}
		return null;
	}
	
	
	/**
	 * Retorna o conteúdo textual de um arquivo texto.
	 * @param fileName Nome do arquivo.
	 * @return String com todo o conteúdo textual do arquivo.
	 * @author Terra
	 */
    public static String readTextFile(final String fileName) {
        StringBuilder strBuilder = new StringBuilder();
        try (FileReader fr = new FileReader(fileName)){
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
    
    /**
     * Escreve o conteúdo de 'text' no arquivo 'fileName'
     * @param fileName Nome do arquivo a escrever
     * @param text Conteúdo do arquivo
     * @author Terra
     */
    public static void writeTextFile(final String fileName, final String text) {
        try (FileWriter fr = new FileWriter(fileName)){
            fr.write(text);
        } catch (IOException e) {
            LOGGER.error("Arquivo {} teve problemas em sua escrita.", fileName);
            throw new TestRunnerException(e);
        }
    }
    
    /**
     * Retorna o JSONObject a partir do nome do arquivo.
     * @param jsonFileName Nome do arquivo JSON
     * @return JSONObject
     * @author Terra
     */
    public static JSONObject jsonFromFile(final String jsonFileName) {
        return new JSONObject(TestUtils.readTextFile(RESOURCE_FOLDER + "/rest/" + jsonFileName));
    }
    
    /**
     * Dada uma exceção 't', retorna uma exceção interna que seja do tipo 'clazz'.
     * @param t Exceção ativada.
     * @param clazz Classe da exceção desejada.
     * @return Exceção do tipo 'clazz' ou nulo.
     * @author Terra
     */
    public static Throwable getTheThrowableYouWant(Throwable t, Class<?> clazz) {
        if (t != null && !clazz.isInstance(t)) {
            do {
                t = t.getCause();
            } while (t != null && !clazz.isInstance(t));
        }
        return t;
    }    
    
    /**
     * Método que remove tudo não numérico de uma string 'str'.
     * @param str Texto.
     * @return Texto contendo apenas os caracteres numéricos
     * @author Terra
     */
    public static String removerTudoNaoNumerico(String str) {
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
    
    /**
     * Realiza um delay na aplicação de 'seconds' segundos.
     * @param seconds
     * @author Terra
     */
    public static void delay(double seconds) {
        try {
            Thread.sleep((int)(seconds * 1000));
        } catch (InterruptedException e) {
            //noops
        }
    }	
    
    /**
     * Retorna o primeiro valor não nulo de um arranjo de objetos de um certo tipo
     * @param <T> Tipo do arranjo
     * @param values Arranjo de objetos
     * @return Primeiro objeto não nulo.
     * @author Terra
     */
    @SafeVarargs
	public static <T> T getFirstNotNull(T... values) {
    	for (T t : values) {
    		if (t != null) {
    			return t;
    		}
    	}
    	return null;
    }

    /**
     * Converte a data atual para milissegundos
     * @return Data atual em milissegundos
     * @author João Victor
     */
    public static long getCurrentTimestampInMillis() {
        Date currentDate = new Date();
        long currentTimestamp = currentDate.getTime();
        
        return currentTimestamp;
    }

    public static JSONObject removeFields(JSONObject jsonObject) {
        // Remover os campos específicos do objeto JSON
        jsonObject.remove("createdDate");
        jsonObject.remove("createdBy");
        jsonObject.remove("lastModifiedDate");
        jsonObject.remove("lastModifiedBy");

        // Recursivamente remover campos de objetos aninhados
        for (String key : jsonObject.keySet()) {
            Object value = jsonObject.get(key);
            if (value instanceof JSONObject nestedObject) {
                removeFields(nestedObject);
            } else if (value instanceof JSONArray nestedArray) {
                removeFields(nestedArray);
            }
        }

        return jsonObject;
    }

    public static JSONArray removeFields(JSONArray jsonArray) {
        for (int i = 0; i < jsonArray.length(); i++) {
            Object value = jsonArray.get(i);
            if (value instanceof JSONObject nestedObject) {
                removeFields(nestedObject);
            } else if (value instanceof JSONArray nestedArray) {
                removeFields(nestedArray);
            }
        }

        return jsonArray;
    }
    
    
    public static File getMultiPartFile(final String filename) {
    	return new File(RESOURCE_FOLDER + "/multipartfiles/" + filename);
    }

    public static <T> T fromJson(final Class<T> clazz, final String jsonFileName) {
        final GsonBuilder gsonBuilder = new GsonBuilder();

        gsonBuilder.registerTypeAdapter(LocalDate.class, new JsonDeserializer<LocalDate>() {
            @Override
            public LocalDate deserialize(JsonElement jsonElement, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
                String dateStr = jsonElement.getAsString();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                return LocalDate.parse(dateStr, formatter);
            }
        });

        gsonBuilder.registerTypeAdapter(EstadoEnum.class, new JsonDeserializer<EstadoEnum>() {
            @Override
            public EstadoEnum deserialize(JsonElement jsonElement, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
                if (jsonElement == null || jsonElement.isJsonNull()) {
                    return null;
                }
                return EstadoEnum.fromExtenso(jsonElement.getAsString());
            }
        });

        final Gson gson = gsonBuilder.setPrettyPrinting().create();
        return gson.fromJson(TestUtils.readTextFile(RESOURCE_FOLDER + "/json/" + jsonFileName), clazz);
    }

    public static String formatListWithAnd(List<String> items) {
        if (items == null || items.isEmpty()) {
            return "";
        } else if (items.size() == 1) {
            return items.get(0);
        } else if (items.size() == 2) {
            return items.get(0) + " e " + items.get(1);
        } else {
            return String.join(", ", items.subList(0, items.size() - 1))
                 + " e " + items.get(items.size() - 1);
        }
    }

	/**
	 * Aplica sobrescritas no JSON informado a partir de uma lista de pares campo/valor.
	 *
	 * @param json objeto JSON que será modificado.
	 * @param pairs pares contendo caminho do campo e novo valor.
	 *
	 * @author João
	 */
	@SafeVarargs
	public static void applyOverrides(JSONObject json, Pair<String, Object>... pairs) {
		if (pairs == null) {
			return;
		}
		for (Pair<String, Object> pair : pairs) {
			apply(json, pair.getLeft(), pair.getRight());
		}
	}

	/**
	 * Aplica um valor em um caminho específico dentro do JSON.
	 * Caso estruturas intermediárias não existam, serão criadas automaticamente.
	 *  Suporta:
	 *  <ul>
	 *      <li>Campos simples (ex: "nome")</li>
	 *      <li>Objetos aninhados (ex: "endereco.logradouro")</li>
	 *      <li>Arrays (ex: "telefones[0].numero")</li>
	 *  </ul>
	 *
	 * @param current objeto atual de navegação.
	 * @param path caminho do campo a ser sobrescrito.
	 * @param value valor a ser atribuído.
	 *
	 * @author João
	 */
	private static void apply(JSONObject current, String path, Object value) {
		String[] tokens = path.split("\\.");
		Object cursor = current;

		for (int i = 0; i < tokens.length; i++) {
			String token = tokens[i];
			boolean isLast = (i == tokens.length - 1);
			Matcher matcher = ARRAY_TOKEN_PATTERN.matcher(token);

			if (matcher.matches()) {
				String field = matcher.group(1);
				int index = Integer.parseInt(matcher.group(2));
				if (index < 0) {
					throw new IndexOutOfBoundsException(String.format("Índice negativo %s no caminho: %s ", index, path));
				}

				JSONObject parent = (JSONObject) cursor;
				JSONArray array = parent.optJSONArray(field);

				if (array == null) {
					array = new JSONArray();
					parent.put(field, array);
				}

				if (index > array.length()) {
					throw new IndexOutOfBoundsException(String.format("Índice %s inválido para o array %s .", index, field));
				}

				if (isLast) {
					if (index == array.length()) {
						array.put(wrap(value));
					} else {
						array.put(index, wrap(value));
					}
				} else {
					JSONObject next;
					if (index == array.length()) {
						next = new JSONObject();
						array.put(next);
					} else {
						Object existing = array.get(index);

						if (!(existing instanceof JSONObject)) {
							throw new IllegalStateException(String.format("Elemento na posição %s do array %s não é um JSONObject.", index, field));
						}
						next = (JSONObject) existing;
					}
					cursor = next;
				}
			} else {
				JSONObject obj = (JSONObject) cursor;
				if (isLast) {
					obj.put(token, wrap(value));
				} else {
					if (!obj.has(token) || obj.get(token) == JSONObject.NULL) {
						obj.put(token, new JSONObject());
					}
					Object next = obj.get(token);
					if (!(next instanceof JSONObject)) {
						throw new IllegalStateException(String.format("Campo '%s' no caminho '%s' não é um JSONObject.", token, path));
					}

					cursor = next;
				}
			}
		}
	}

	/**
	 * Garante que o valor informado seja compatível com os tipos aceitos por {@link JSONObject}.
	 * Caso o objeto não seja um tipo JSON válido, será convertido para {@link JSONObject}.
	 *
	 * @param value valor a ser adaptado.
	 * @return valor compatível com JSONObject.
	 *
	 * @author João
	 */
	private static Object wrap(Object value) {
		if (value == null) {
			return JSONObject.NULL;
		}

		if (value instanceof JSONObject ||
				value instanceof JSONArray ||
				value instanceof String ||
				value instanceof Number ||
				value instanceof Boolean) {
			return value;
		}

		return new JSONObject(value);
	}

	/**
	 * Registra no log o conteúdo de um objeto no formato JSON formatado (pretty print).
	 * Caso o conteúdo não seja um JSON válido, registra apenas o resultado de {@code toString()}.
	 *
	 * @param obj objeto contendo JSON (JSONObject, JSONArray ou String) a ser registrado no log.
	 *
	 * @author João
	 */
	public static void logJson(Object obj) {
		if (obj == null) {
			return;
		}

		Object parsed = new JSONTokener(obj.toString()).nextValue();
		if (parsed instanceof JSONObject json) {
			LOGGER.debug(json.toString(4));
		} else if (parsed instanceof JSONArray arr) {
			LOGGER.debug(arr.toString(4));
		} else {
			LOGGER.debug(obj.toString());
		}
	}
}
