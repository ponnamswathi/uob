package com.avaya.ewtservice;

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
	@EventListener(ApplicationReadyEvent.class)
	public void doSomethingAfterStartup() {
		try {
			//Load the ewt configuration file
			log.info("Loading EWT Config..!");
			LoadConfig.load();
			log.info("EWT Config Loaded..!");

			//Get OCM DB Connection
			log.info("Initializing DB Connection..!");
			GetDBConnection.getConnection("ID", false);
//			GetDBConnection.getConnection("MY");
//			GetDBConnection.getConnection("TH");
			
			if(GetDBConnection.idconn != null) {
				//Start getAvailability Thread. This thread is common for all country.
				log.info("Start getAvailability thread..!");
				GetAvailabilityThread gatc = new GetAvailabilityThread();
				Thread gat =new Thread(gatc);
				gat.start();
				log.info("GetAvailability thread started successfully..!");

				log.info("Waiting 30 seconds to Start ManualProcess thread for ID..!");
				Thread.sleep(30000);
				log.info("Start ManualProcess thread for ID..!");
				IDManualProcessThread mptc = new IDManualProcessThread();
				Thread mpt =new Thread(mptc); 
				mpt.start();
				log.info("ManualProcess thread started successfully for ID..!");
			}else {
				log.warn("ID Threads not started since DB connection is null..!");
			}
			
		} /*
		 * catch (InterruptedException e) { log.error("Error on start up class. ", e); }
		 */ catch (Exception e) {
			 log.error("Error on start up class. ", e);
		 }
	}
}
