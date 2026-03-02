/**
 * @author sponnam
 * @createdon 5-Apr-2022
 * @email sponnam@avaya.com
 */

package com.avaya.kafkalistener;

import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.Map.Entry;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.avaya.kafkalistener.session.CBDetailBean;
import com.avaya.kafkalistener.session.SessionBean;

@Component
public class CleanupThread{

	private int sessionAge = 10;
	private int cbsessionAge = 30;
	public static Properties cProp = null;
	private long expiringvalue = 3600;
	private static final Logger log = LogManager.getLogger(CleanupThread.class);
	{
		if(cProp!=null) {
			log.debug("Property already loaded ... ");
		}else {
			readProperty();
			sessionAge = Integer.parseInt(cProp.getProperty("SESSION_SESSIONAGE"));
			cbsessionAge = Integer.parseInt(cProp.getProperty("SESSION_CALLBACKAGE"));
			//sessionMapClear = Integer.valueOf(cProp.getProperty("SESSIONAGE"));
		}
		log.debug("session age : "+sessionAge+" Days.");
		log.debug("cbsession age : "+cbsessionAge+" Days.");
	}

	@Scheduled(fixedDelay=300000)
	public void insertReport() {
		
		try{
			ArrayList<String> removelist  = new ArrayList<String>();
			log.debug("Clean up job triggered");
			for (Entry<String, SessionBean> entry : SessionMap.sessionMap.entrySet()) {
				String key = entry.getKey();
				SessionBean sb = entry.getValue();
				if(sb.getDateTime()!=null && !sb.getDateTime().equals("")) {
					Date storedDate=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(sb.getDateTime());
	
					Calendar date = Calendar.getInstance();
					date.add(Calendar.DATE, -(sessionAge));
					Date tendaysback = date.getTime();
	
					if(storedDate.before(tendaysback)) {
						removelist.add(key);
					}
				}
			}
			if(!removelist.isEmpty()) {
				log.debug("SessionMap removed from Session : "+removelist);
				Iterator<String> it = removelist.iterator(); 
				while (it.hasNext()) { 
					SessionMap.sessionMap.remove(it.next());
				} 
			}
			removelist.clear();
			//Session Map to clear last defined seconds
			/* long currentTime = new Date().getTime();
			 log.debug("SessionMap Triggered currentTime : "+currentTime);
			for (Entry<String, SessionBean> entry : SessionMap.sessionMap.entrySet()) {
				String key = entry.getKey();
				SessionBean sb = entry.getValue();
				if(sb.getDateTime()!=null && !sb.getDateTime().equals("")) {
				long storedDate=new SimpleDateFormat("HH:mm:ss").parse(sb.getDateTime()).getTime();
				log.debug("SessionMap stored date : "+storedDate +"-"+ expiringvalue);
				 if (currentTime > (storedDate + expiringvalue)) {
					 removelist.add(key);
				 }				
				}
			}
			if(!removelist.isEmpty()) {
				log.debug("SessionMap removed from Session : "+removelist);
				Iterator<String> it = removelist.iterator(); 
				while (it.hasNext()) { 
					SessionMap.sessionMap.remove(it.next());
				} 
			}
			removelist.clear();*/
			//Check cleanup for CBDetail Map
			for (Entry<String, CBDetailBean> entry : SessionMap.cbDetails.entrySet()) {
				String key = entry.getKey();
				CBDetailBean cbb = entry.getValue();
				Date storedDate=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(cbb.getDateTime());

				Calendar date = Calendar.getInstance();
				date.add(Calendar.DATE, -(cbsessionAge));
				Date tenminback = date.getTime();

				if(storedDate.before(tenminback)) {
					removelist.add(key);
				}
			}
			if(!removelist.isEmpty()) {
				log.debug("CallBack Details removed from Session : "+removelist);
				Iterator<String> it = removelist.iterator(); 
				while (it.hasNext()) { 
					SessionMap.cbDetails.remove(it.next());
				} 
			}
		}catch(Exception ex){
			log.error("Exception while cleaning up Session and CBDetails Map.", ex);
		}

		//Write the latest session in to File
		try {
			log.info("Writing Session Map in to file..!");
			BufferedWriter writer = new BufferedWriter(new FileWriter(KafkaListenerConstants.SESSION_MAP_FILE));
			writer.write(tobackup(SessionMap.sessionMap));
			writer.close();
			log.info("Session Map written successfully in to file..!");
		} catch (IOException e) {
			log.error("Error while writing Session Map in to file.",e);
		}
		//Write the latest CBDetail in to File
		try {
			log.info("Writing CB Map in to file..!");
			BufferedWriter writer = new BufferedWriter(new FileWriter(KafkaListenerConstants.CALLBACK_MAP_FILE));
			writer.write(tobackup(SessionMap.cbDetails));
			writer.close();
			log.info("CB Map Map written successfully in to file..!");
		} catch (IOException e) {
			log.error("Error while writing CB Map in to file.",e);
		}

	}
	
	private static Properties readProperty() {
		FileInputStream inputStream = null;
		try {
			 inputStream = new FileInputStream("./cbakafka.properties");
			 cProp =  new Properties();
			cProp.load(inputStream);
			
		} catch (IOException e) {
			
		} finally {
			if (inputStream != null) {
				try {
					inputStream.close();
				} catch (IOException ex) {
					
				}
			}
		}
		return cProp;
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
