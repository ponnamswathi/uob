package com.avaya.ewtservice.cbaapi;

import java.util.HashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class WCBMethods {
	
	
	private final static Logger log = LoggerFactory.getLogger(WCBMethods.class);
//	public static void main(String[] args) {
//		//getAvaibility("1","+8.0");
//		getExpectedWaitTime("1");
//		//createImmediateWebCallbackRequest("1","91155468","8","wewe23232");
//	}
	
	public  HashMap<String, String> getAvaibility(String configid, String timezoneid) {
		log.info("Start Calling getAvailability >> configid :: "+configid+" ::  timezoneid >> "+timezoneid);
		return  WCBConsumerClient.getWCBResponse("getAvailability",configid,timezoneid,"","");
		
	}
	
	public  HashMap<String, String> getExpectedWaitTime (String configid) {
		log.debug("Start Calling getExpectedWaitTime >> configid :: "+configid);
		return  WCBConsumerClient.getWCBResponse("getExpectedWaitTime",configid,"","","");
	}
	
	public  HashMap<String, String> createImmediateWebCallbackRequest(String configid, String phoneNumber,String timezoneid,String uui) {
		log.debug("Start Calling createImmediateWebCallbackRequest >> configid :: "+configid+" ::  phoneNumber >> "+phoneNumber+" ::  uui >> "+timezoneid+" ::  uui >> "+uui);
		return  WCBConsumerClient.getWCBResponse("createImmediateWebCallbackRequest",configid,phoneNumber,timezoneid,uui);
	}
	
	
}
