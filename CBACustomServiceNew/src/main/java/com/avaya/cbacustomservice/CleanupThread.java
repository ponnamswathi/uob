/**
 * @author sponnam
 * @createdon 5-Apr-2022
 * @email sponnam@avaya.com
 */

package com.avaya.cbacustomservice;

import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.HashMap;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CleanupThread{

	public static String LAST_LOGIN_FILE= null;
			//"/opt/AvayaCustom/CBACustomService/Data/LastLogin.dat";

	private static final Logger log = LogManager.getLogger(CleanupThread.class);

	static {
		try {
			log.info("config : "+LoadConfig.LAST_LOGIN_FILE);
			LAST_LOGIN_FILE=LoadConfig.LAST_LOGIN_FILE;
			//To be executed once when class loaded
			log.info("Loading last login data from memory to cache..!");
			String content1 = new String(Files.readAllBytes(Paths.get(CleanupThread.LAST_LOGIN_FILE)));
			if(content1.length()>0) {
				LocalMemory.LastLogin = (HashMap<String, String>) fromString(content1);
				log.info("last login data Map Loaded successfully from file..!");
			}
		}catch (NoSuchFileException e) {
			log.warn("Login data Map file not found. Ignoring loading file..!");
		} catch (IOException e) {
			log.error("Error : ",e);
		} catch (ClassNotFoundException e) {
			log.error("Error : ",e);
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
	
	@Scheduled(fixedDelay=300000)
	public void insertReport() {

		//Write the latest session in to File
		try {
			log.info("Writing LastLogin map in to file..!");
			BufferedWriter writer = new BufferedWriter(new FileWriter(LAST_LOGIN_FILE));
			writer.write(tobackup(LocalMemory.LastLogin));
			writer.close();
			log.info("LocalMemory LastLogin map written successfully in to file..!");
		} catch (IOException e) {
			log.error("Error while writing LocalMemory LastLogin in to file.",e);
		}
	}

	/** Write the object to a Base64 string. */
	private static String tobackup( Serializable o) throws IOException {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ObjectOutputStream oos = new ObjectOutputStream( baos );
		oos.writeObject( o );
		oos.close();
		return Base64.getEncoder().encodeToString(baos.toByteArray()); 
	}


}
