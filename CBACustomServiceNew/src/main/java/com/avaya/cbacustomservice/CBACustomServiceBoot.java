package com.avaya.cbacustomservice;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Properties;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.PropertySource;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.dd.edjar.TripleDes;
import com.ulisesbocchio.jasyptspringboot.annotation.EnableEncryptableProperties;

@EnableEncryptableProperties
@SpringBootApplication
@EnableScheduling
@ComponentScan (basePackages = {"com.avaya.cbacustomservice"})
@PropertySource("file:./application.properties")
public class CBACustomServiceBoot extends SpringBootServletInitializer{
	{LoadConfig.getProps();}
    public static void main(String[] args) {
    	//String pass=getKeystorePassword();
    	//System.out.println(" SSL Pass : "+pass);
    	
    	//System.setProperty("server.ssl.key-store-password", pass);
    	 //KeyStoreUtil.setKeyStoreParams();
    	//new Params();
    	
        SpringApplication.run(CBACustomServiceBoot.class, args);
    }
   
    private static String getKeystorePassword() {
    	FileInputStream inputStream;
    	String encryptedPass="";
		try {
			inputStream = new FileInputStream("./CBACustom.properties");
			Properties cbaProp = new Properties();
			cbaProp.load(inputStream);
			//System.out.println(cbaProp.getProperty("SSLPASS"));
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

}
