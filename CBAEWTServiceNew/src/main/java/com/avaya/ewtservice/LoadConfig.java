package com.avaya.ewtservice;

import java.io.FileInputStream;
import java.nio.file.NoSuchFileException;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
/**
 * @author sponnam
 * @createdon Dec 12, 2022
 *
 */
public class LoadConfig {

	private final static Logger log = LoggerFactory.getLogger(LoadConfig.class);
	public static Properties ewtProp = null;
	public static ArrayList<String> loadCountryArr = new ArrayList<>();
	public static void load() {
		log.info("Loading ewt Config..!");
		try
		{
			FileInputStream inputStream = new FileInputStream("./ewtconfig.properties");
			ewtProp = new Properties();
			ewtProp.load(inputStream);
			/*
			 * Set<String> keys = ewtProp.stringPropertyNames(); for (String key : keys) {
			 * if(key.startsWith("CONFIG_")){
			 * log.info("EWT CONFIG_ :"+key+" Value :"+ewtProp.getProperty(key));
			 * loadCountryArr.add(key); } }
			 */
			log.info("EWT Config loaded successfully..!");
		}catch (NoSuchFileException e) {
			log.info("Error on loading :",e);
		}
		catch (Exception e) {
			log.error("Error on loading ewt properties :", e);
		}
	}
}