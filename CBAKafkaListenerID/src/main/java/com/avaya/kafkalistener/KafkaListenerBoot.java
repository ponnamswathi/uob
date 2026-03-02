/**
 * @author Swathi
 * @createdon 5-Apr-2022
 * @email sponnam@avaya.com
 */

package com.avaya.kafkalistener;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Properties;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.PropertySource;
import org.springframework.scheduling.annotation.EnableScheduling;



@SpringBootApplication
@EnableScheduling
/*@PropertySource("file:./application.properties")*/
public class KafkaListenerBoot extends SpringBootServletInitializer{
	private static String keystorePass = "";
	private static String trustStorePass = "";
    public static void main(String[] args) throws Exception {
    	
    	//SrinivasanIsKingOfSpartA
    	
    	Properties props = getProps();
    	//TripleDes td;
		try {
			//td = new TripleDes();
			org.apache.kafka.clients.consumer.KafkaConsumer<String, String> consumer = new org.apache.kafka.clients.consumer.KafkaConsumer<>(props);
	    	
	    	System.setProperty("spring.kafka.ssl.key-store-password", "password");
	    	System.setProperty("spring.kafka.ssl.trust-store-password", "password"); 
	    	System.setProperty("spring.kafka.properties.sasl.jaas.config", "org.apache.kafka.common.security.scram.ScramLoginModule required username="+"kafka"+" password="+"callback"+";");
	        SpringApplication.run(KafkaListenerBoot.class, args);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    	
    }
    private static Properties getProps() {
    	FileInputStream inputStream;
    	Properties cbaProp = new Properties();
    	String encryptedPass="";
		try {
			inputStream = new FileInputStream("./application.properties");			
			cbaProp.load(inputStream);
			//System.out.println(cbaProp.getProperty("KeyStorePass"));
			//TripleDes td = new TripleDes();
			//encryptedPass = td.decrypt(cbaProp.getProperty("SSLPASS"));
			//System.out.println(cbaProp.getProperty("KeyStorePass"));
			//System.out.println(cbaProp.getProperty("KeyStorePass"));
			//TripleDes td = new TripleDes();
			//keystorePass = td.decrypt(cbaProp.getProperty("KeyStorePass"));
			//trustStorePass = td.decrypt(cbaProp.getProperty("TrustStorePass"));
			cbaProp.put("spring.kafka.ssl.key-store-password", "password");
			cbaProp.put("spring.kafka.ssl.trust-store-password", "password");
			cbaProp.put("spring.kafka.properties.sasl.jaas.config", "org.apache.kafka.common.security.scram.ScramLoginModule required username="+"kafka"+" password="+"callback"+";");
			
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
		
		return cbaProp;
	}
   /* @Autowired
    private KafkaProperties kafkaProperties;
    
    @Value("${pom.kafka.ssl.truststore.password:changeit}")
	private String truststorePassword;
    
    @Value("${pom.kafka.ssl.keystore.password:changeit}")
	private String keyStorePassword;
	*/
}
