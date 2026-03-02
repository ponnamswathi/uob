package com.avaya.ewtservice;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

/**
 * @author sponnam
 * @createdon Dec 12, 2022
 *
 */
@Configuration
public class LoadonStartup {
	private final static Logger log = LoggerFactory.getLogger(LoadonStartup.class);
	public static String loadCountry = "";
	public static String shellScript = "";
	@EventListener(ApplicationReadyEvent.class)
	public void doSomethingAfterStartup() {
		
		try {
			//Load the ewt configuration file
			log.info("Loading EWT Config..!");
			LoadConfig.load();
			log.info("EWT Config Loaded..!");
			shellScript = LoadConfig.ewtProp.getProperty("RERUNSCRIPT");
			if(StringUtils.isNotEmpty(LoadConfig.ewtProp.getProperty("LOAD_COUNTRY"))) {
				int i =0;
				loadCountry = LoadConfig.ewtProp.getProperty("LOAD_COUNTRY");
				if(loadCountry.contains(",")) {
	                for (String country : loadCountry.split(",")) {	                	
	                	//Get OCM DB Connection
	    				log.info("Initializing "+country+" DB Connection..!");
	    				GetDBConnection.getConnection(country,false);
	                }
				}else {
					log.info("Initializing "+loadCountry+" DB Connection..!");
    				GetDBConnection.getConnection(loadCountry,false);
				}
				//GetDBConnection.getConnection("MY",false);
				//GetDBConnection.getConnection("TH",false);
				
				
				log.info("Start getAvailability thread..!");
				GetAvailabilityThread gatc = new GetAvailabilityThread();
				Thread gat =new Thread(gatc);
				gat.start();
				log.info("GetAvailability thread started successfully..!");

				
				if(loadCountry.contains("SG") && GetDBConnection.sgconn != null) {
					//Start getAvailability Thread. This thread is common for all country.
					
					log.info("Waiting 30 seconds to Start ManualProcess thread for SG..!");
					Thread.sleep(30000);
					log.info("Start ManualProcess thread for SG..!");
					SGManualProcessThread mptc = new SGManualProcessThread();
					Thread mpt =new Thread(mptc); 
					mpt.start();
					log.info("ManualProcess thread started successfully for SG..!");
				}
//				}else {
//					log.warn("Thread not started since DB connection is null..!");
//				}
				//Malaysia Thread
				if(loadCountry.contains("MY") && GetDBConnection.myconn != null) {
					log.info("Waiting 30 seconds to Start ManualProcess thread for MY..!");
					Thread.sleep(30000);
					log.info("Start ManualProcess thread for MY..!");
					MYManualProcessThread mptc = new MYManualProcessThread();
					Thread mpt =new Thread(mptc); 
					mpt.start();
					log.info("ManualProcess thread started successfully for MY..!");
				}
				
				//Thailand Thread
				if(loadCountry.contains("TH") && GetDBConnection.thconn != null) {
					log.info("Waiting 30 seconds to Start ManualProcess thread for TH..!");
					Thread.sleep(30000);
					log.info("Start ManualProcess thread for TH..!");
					THManualProcessThread mptc = new THManualProcessThread();
					Thread mpt =new Thread(mptc); 
					mpt.start();
					log.info("ManualProcess thread started successfully for TH..!");
				}
				
				if(loadCountry.contains("ID") && GetDBConnection.idconn != null) {
					//Start getAvailability Thread. This thread is common for all country.
					/*log.info("Start getAvailability thread..!");
					GetAvailabilityThread gatc = new GetAvailabilityThread();
					Thread gat =new Thread(gatc);
					gat.start();
					log.info("GetAvailability thread started successfully..!");
*/
					log.info("Waiting 30 seconds to Start ManualProcess thread for ID..!");
					Thread.sleep(30000);
					log.info("Start ManualProcess thread for ID..!");
					IDManualProcessThread mptc = new IDManualProcessThread();
					Thread mpt =new Thread(mptc); 
					mpt.start();
					log.info("ManualProcess thread started successfully for ID..!");
				}
			}
		} /*
		 * catch (InterruptedException e) { log.error("Error on start up class. ", e); }
		 */ catch (Exception e) {
			 log.error("Error on start up class. ", e);
		 }
	}
	
	
}
