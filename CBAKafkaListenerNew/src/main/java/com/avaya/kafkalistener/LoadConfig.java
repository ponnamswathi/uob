/**
 * @author sponnam
 * @createdon 5-Apr-2022
 * @email sponnam@avaya.com
 */

package com.avaya.kafkalistener;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.HashMap;
import java.util.Properties;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.avaya.kafkalistener.session.SessionBean;
import com.avaya.kafkalistener.session.CBDetailBean;

public class LoadConfig {

	private final static Logger log = LoggerFactory.getLogger(LoadConfig.class);
	public static Properties kafkaProp = null;
	public static HashMap<String, SMSTemplateBean> SMSConfigMap = new HashMap<String, SMSTemplateBean>();
	public static String loadCountry = "";
	public static void load() {
		log.info("Loading cbakafka Config..!");
		try
		{
			
			FileInputStream inputStream = new FileInputStream("./cbakafka.properties");
			kafkaProp = new Properties();
			kafkaProp.load(inputStream);

			Set<String> keys = kafkaProp.stringPropertyNames();
			for (String key : keys) {
					//loadCountry = LoadConfig.kafkaProp.getProperty("LOAD_COUNTRY");
					
				if(key.startsWith("SESSION")){
					log.info("SESSION config Key :"+key+" Value :"+kafkaProp.getProperty(key));
				}else if(key.startsWith("OCMAPI") || key.startsWith("LOB") || key.startsWith("KAFKA")){
					log.info("OCMAPI config Key :"+key+" Value :"+kafkaProp.getProperty(key));
				}else { //Load SMS template config
					log.info("Key ="+key+" Value ="+kafkaProp.getProperty(key));
					String[] temp = kafkaProp.getProperty(key).split(",");
					SMSConfigMap.put(key.trim(), new SMSTemplateBean(temp[0].trim(),temp[1].trim(),temp[2].trim(),temp[3].trim(),temp[4].trim(),temp[5].trim(),temp[6].trim()));
					log.debug(key + " : " + kafkaProp.getProperty(key));
					System.out.println(key + " : " + kafkaProp.getProperty(key));
				}
			}
			log.info("SMS Config loaded successfully..!");
			log.info("Loading Session Map from file..!");
			//Read the session and keep in memory
			 String content = new String(Files.readAllBytes(Paths.get(KafkaListenerConstants.SESSION_MAP_FILE)));
			 if(content.length()>0) {
			    SessionMap.sessionMap = (HashMap<String, SessionBean>) fromString(content);
			    log.info("Session Map Loaded successfully from file..!");
			 }
			//Read the CB datail Map and keep in memory
			 String content1 = new String(Files.readAllBytes(Paths.get(KafkaListenerConstants.CALLBACK_MAP_FILE)));
			 if(content1.length()>0) {
			    SessionMap.cbDetails = (HashMap<String, CBDetailBean>) fromString(content1);
			    log.info("cbDetail Map Loaded successfully from file..!");
			 }
			 String content2 = new String(Files.readAllBytes(Paths.get(KafkaListenerConstants.CALLBACK_MAP_FILE2)));
			 if(content2.length()>0) {
			    SessionMap.cbDetails2 = (HashMap<String, CBDetailBean>) fromString(content2);
			    log.info("cbDetail 2 Map Loaded successfully from file..!");
			 }
		}catch (NoSuchFileException e) {
			log.info("Session backup file not found. Ignoring loading old sessions..!");
		}
		catch (Exception e) {
			log.error("Error on loading kafka properties :", e);
		}
	}
	
	 /** Read the object from Base64 string. */
	   private static Object fromString( String s ) throws IOException ,ClassNotFoundException {
	        byte [] data = Base64.getDecoder().decode( s );
	        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(  data ) );
	        Object o  = ois.readObject();
	        ois.close();
	        return o;
	   }
}