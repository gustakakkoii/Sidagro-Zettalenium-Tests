package br.zettalenium.test.core;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.testng.util.Strings;

/**
 * Classe baseada no arquivo application.properties para carregar as
 * configurações básicas, tais como url da aplicação, usuário, senha, etc.
 * 
 * @author Terra
 */
public class Props {
    private final static Properties props;
    
    private static final String RESOURCE_FOLDER = "src/test/resources";
    private static final String APPLICATION_FILE = "application.properties";
    
    static {
        props = new Properties();
        try {
            File f = new File(RESOURCE_FOLDER + File.separator + APPLICATION_FILE);
            props.load(new InputStreamReader(new FileInputStream(f),"UTF-8"));
        } catch (FileNotFoundException e) {
            System.out.printf("Arquivo %s não encontrado na pasta %s", APPLICATION_FILE, RESOURCE_FOLDER);
        } catch (IOException e) {
            System.out.printf("Erro na leitura do arquivo de propridades. Mensagem: %s", e.getMessage());
        } 
    }
    
    public static final String resourceFolder() {
        return RESOURCE_FOLDER;
    }
    
    public static final String applicationFile() {
        return APPLICATION_FILE;
    }
    
    public static final String ambiente() {
        return props.getProperty("ambiente");
    }
    
    public static final String appUrl() {
        return props.getProperty("app.url." + ambiente());
    }
    
    public static final String appApi() {
        return props.getProperty("app.rest." + ambiente());
    }
        
    public static final String appUser() {
        String envVar = StringUtils.defaultIfBlank(System.getProperty("appuser"), System.getenv("appuser"));
        return Strings.isNotNullAndNotEmpty(envVar) ? envVar : props.getProperty("app.user." + ambiente());
    }
    
    public static final String appUserPassword() {
        String envVar = StringUtils.defaultIfBlank(System.getProperty("appuserpassword"), System.getenv("appuserpassword"));
        return Strings.isNotNullAndNotEmpty(envVar) ? envVar : props.getProperty("app.user.password." + ambiente());
    }
    
    public static final String appUserName() {
        String envVar = StringUtils.defaultIfBlank(System.getProperty("appusername"), System.getenv("appusername"));
        return Strings.isNotNullAndNotEmpty(envVar) ? envVar : props.getProperty("app.user.name." + ambiente());
    }
    
    public static final String appToken() {
        String envVar = StringUtils.defaultIfBlank(System.getProperty("apptoken"), System.getenv("apptoken"));
        return Strings.isNotNullAndNotEmpty(envVar) ? envVar : props.getProperty("app.user.token." + ambiente());
    }
    
    public static final String databaseUrl() {
        return props.getProperty("db.url." + ambiente());
    }
    
    public static final String databaseUser() {
        return props.getProperty("db.user." + ambiente());
    }
    
    public static final String databasePassword() {
        return props.getProperty("db.password." + ambiente());
    }

    public static final String chromeDriverLocation() {
        return props.getProperty("webdriver.chrome.driver");
    }
    
    public static final boolean isBackgroundExecution() {
        return Boolean.parseBoolean(props.getProperty("background.execution"));
    }
    
    public static final double delay() {
        return Double.parseDouble(props.getProperty("delay"));
    }

    public static final String minioUrl() {
        return props.getProperty("app.minio.url");
    }

    public static final String userCpf() {
        return props.getProperty("user.cpf.login");
    }

    public static final String userPassword() {
        return props.getProperty("user.password.login");
    }
}
