package com.avaya.cbacustomservice;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Logger;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@Configuration

public class InterceptorConfiguration implements WebMvcConfigurer {
	private static final Logger logger = (Logger) LogManager.getLogger(InterceptorConfiguration.class);
	
/*private final Environment environment;

	    @Autowired
	    public InterceptorConfiguration(Environment environment) {
	        this.environment = environment;
	    }
	    @Bean
	    @Primary
	    public ServerProperties serverProperties() {
	        final ServerProperties serverProperties = new ServerProperties();
	        final Ssl ssl = new Ssl();
	        final String keystorePassword = getKeystorePassword();
	        ssl.setKeyPassword(keystorePassword);
	        System.setProperty("server.ssl.key-store-password", keystorePassword);
	        serverProperties.setSsl(ssl);
	        return serverProperties;
	    }
	    private String getKeystorePassword() {
	    	FileInputStream inputStream;
	    	String encryptedPass="aplacprstsg02";
			try {
				inputStream = new FileInputStream("/opt/AvayaCustom/CBACustomServiceID/CBACustom.properties");
				Properties cbaProp = new Properties();
				cbaProp.load(inputStream);
				TripleDes td = new TripleDes();
				encryptedPass = td.decrypt(cbaProp.getProperty("SSLPASS"));
			} catch (FileNotFoundException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			return encryptedPass;
		}
*/
	
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new MethodInterceptor());
    }
}