package com.avaya.ewtservice;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.avaya.ewtservice.cbaapi.WCBMethods;
import com.microsoft.sqlserver.jdbc.SQLServerException;


/**
 * @author sponnam
 * @createdon Dec 14, 2022
 *
 */
public class GetAvailabilityThread implements Runnable{

	private final static Logger log = LoggerFactory.getLogger(GetAvailabilityThread.class);

	GetAvailabilityThread(){
		log.info("GetAvailability Thread triggered..!");
		//Integer.parseInt(LoadConfig.ewtProp.getProperty("AVAILABILITY_FREQUENCY")
	}
	Date nexttriggertime = null;
	@Override
	public void run() {
		try {
			log.info("Get Availability Thread running");
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
			Date nexttriggertime = sdf.parse(sdf.format(new Date()));
			Thread.sleep(1000);
			Date currenttimestamp = new Date();
			boolean firstcheck = true;
			int freq = 10;
					//Integer.parseInt(LoadConfig.ewtProp.getProperty("AVAILABILITY_FREQUENCY") 
			while(true) {
				if(currenttimestamp.compareTo(nexttriggertime) >= 0) { 
					if(firstcheck) {// To trigger always on 01 or 31 minute. // Advised by Gan and added on 7-Feb-2023
						//Get near by hour 01 or 31 minute.
						Date d=new Date();
						int minstowait = 0;
						if(d.getMinutes() > 01 && d.getMinutes() < (freq+1)){
							minstowait = (freq+1)- d.getMinutes();
						}else if(d.getMinutes() > (freq+1)) {
							minstowait = (freq+10)- d.getMinutes();
						}
						Calendar now = Calendar.getInstance();
						now.add(Calendar.MINUTE, minstowait);
						nexttriggertime = now.getTime();
						firstcheck = false;
					}else {
						Calendar now = Calendar.getInstance();
						//now.add(Calendar.MINUTE, Integer.parseInt(LoadConfig.ewtProp.getProperty("AVAILABILITY_FREQUENCY")));
						now.add(Calendar.MINUTE, freq); // To trigger always on 01 or 31 minute. // Advised by Gan and changed on 7-Feb-2023
						nexttriggertime = now.getTime();
					}
					updateConfigID(); // Update records in to Memory to process.
					log.info("Next Trigger time for Processing :"+sdf.parse(sdf.format(nexttriggertime)));
				}else {
					Thread.sleep(30000); // Be calm. Loop slowly ;)
					currenttimestamp = new Date();
					continue;
				}
			}
		}catch(Exception ex) {
			log.error("Error while getting Availability ", ex);
		}
	}

	/**
	 * Get Availability
	 * */
	public static void updateAvailability(String country) {
		//Get availability for all countries will be done here.
		HashMap<Integer, String> temp = new HashMap<Integer, String>();
		try {
			//Iterate AvailabilityMap for ID
			if(country.equals("ID")) {
				for (Map.Entry<Integer, String> entry : LocalMemory.availabilityMapID.entrySet()) {
					try {
						log.info("Currently checking Availability for ID Config ID :"+entry.getKey());

						//log.info("ConfigID : "+entry.getKey()+", TimeZone : "+getTimezone(entry.getKey()));
						WCBMethods wcbObj = new WCBMethods();
						HashMap<String, String> respMap = wcbObj.getAvaibility(String.valueOf(entry.getKey()), getEWTTimezone(entry.getKey()));//TODO:Srini to check
						if(respMap.get("statuscode").equals("200") && respMap.containsKey("immediate")) {
							if(respMap.get("immediate").equalsIgnoreCase("true")) {
								temp.put(entry.getKey(), "true");
							}else {
								//Don't add if status false.
								temp.put(entry.getKey(), "false");
							}
						}else {
							//Don't add if status is error.
							temp.put(entry.getKey(), "false");
							//Default make it to false.
							//temp.put(entry.getKey(),"false");
							if(respMap.get("statuscode").equals("404")) {
								//Update DB for all this config ID as error.
								Statement stmt = null;
								//Connection con = GetDBConnection.idconn;//getConnection("ID", true);
								stmt = GetDBConnection.idconn.createStatement();
								SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
								log.debug("Query : Update SmartDialerManualUpload set RegistrationProcessStatus='Rejected', Description='404 Config ID not found', LastChangedBy='ManualProcessor',  ProcessUpdatedDatetime='"+sdf.format(new Date())+"' where ConfigID="+entry.getKey()+"");
								int r = stmt.executeUpdate("Update SmartDialerManualUpload set RegistrationProcessStatus='Rejected', Description='404 Config ID not found', LastChangedBy='ManualProcessor',  ProcessUpdatedDatetime='"+sdf.format(new Date())+"' where ConfigID="+entry.getKey()+"");
							}
						}
					}catch (SQLServerException e) {
						log.error("SQL Error :",e);
						//Reconnect to SG DB
						if(e.getMessage().contains("The connection is marked by the client driver as unrecoverable")) {
							GetDBConnection.getConnection("ID", true);
							updateAvailability("ID");
						}
					}catch(Exception ex) {
						log.error("Exception in getting Availability for Config ID :"+entry.getKey()+" :", ex);
						continue;
					}
				}
				LocalMemory.availabilityMapID.putAll(temp);//Update the Map with new data.
				log.info(">>>>> Availability Map after updating Availability :"+LocalMemory.availabilityMapID);
			}
		} catch(Exception e) {
			log.error("Error while getting Availability from API", e);
		}
	}

	/**
	 * Get Unique ConfigID from DB to Memory
	 * */
	public static void updateConfigID() {
		//Get Unique ConfigID from DB to Memory
		try {
			log.info("Checking and updating Unique Config ID from DB:");
			Statement stmt = null;
			//Update for Indonesia.
			try {
				Connection con = GetDBConnection.idconn;//getConnection("ID", false);//GetDBConnection.idconn ;
				if(con!=null) {
					stmt = con.createStatement();
					log.debug("ID:Query : SELECT distinct [ConfigID] FROM [SmartDialerManualUpload] where RegistrationProcessStatus='Open'");
					ResultSet rs = stmt.executeQuery("SELECT distinct [ConfigID] FROM [SmartDialerManualUpload] where RegistrationProcessStatus='Open'");
					log.info("ID:Query executed successfully for Indonesia");
					while (rs.next()) {
						int configid = rs.getInt(1);
						if(!LocalMemory.availabilityMapID.containsKey(configid)) {
							//Add the Config ID in to existing Map.
							LocalMemory.availabilityMapID.put(configid, "false");
						}else {
							//don't update
						}
					}
					log.info("ID:Availability Map ID after updating Unique Config ID :"+LocalMemory.availabilityMapID);
					updateAvailability("ID");
				}else {
					log.warn("ID:DB Connection for ID Not available. waiting for next iteration.");
				}
			}catch (SQLServerException e) {
				log.error("SQL Error :",e);
				//Reconnect to SG DB
				if(e.getMessage().contains("The connection is marked by the client driver as unrecoverable")) {
					GetDBConnection.getConnection("ID", true);
					updateConfigID();
				}
			}catch (Exception e) {
				log.error("Error :",e);
			}
					
		} catch(Exception e) {
			//jobID = "";
			log.error("Error while updating Unique Config ID. ",e);
		}
	}

	private static String getEWTTimezone(int configid){
		try {
			String tz = LoadConfig.ewtProp.getProperty("EWTTIMEZONE"); //default is sg timezone.// "+7.0";
			String sgcid = LoadConfig.ewtProp.getProperty("CONFIG_ID");
			if(isSDEWTTimeZone(sgcid, configid).equals("true")) {
				tz = LoadConfig.ewtProp.getProperty("EWTTIMEZONE"); 
				log.info("ID:Setting ID timezone for config ID "+configid);
				return tz;
			}
			log.warn("Setting default (+8.0) timezone for config ID "+configid);
			return tz; //Default
		}catch(Exception ex) {
			log.error("Exception while getting timezone setting default timezone +8.0 :",ex);
			return "+8.0";
		}
	}

	static String isSDEWTTimeZone(String configRange, Integer configid) {
		/*String[] stnd = configRange.split("-");
		int start = Integer.parseInt(stnd[0]);
		int end = Integer.parseInt(stnd[1]);
		if(configid >= start && configid <= end) {
			return "true"; //Indonesia
		}else {
			return "false";
		}
		*/
		
		String rtnConfig = "false";
		if(configRange.contains(",")) {
			String[] crng = configRange.split(",");
			log.info("Config ID Ranges Length from config :",crng.length +":"+crng.toString());
			for(int i=0;i<crng.length;i++) {
				String[] stnd = crng[i].split("-");
				int start = Integer.parseInt(stnd[0]);
				int end = Integer.parseInt(stnd[1]);
				if(configid >= start && configid <= end) {
					return rtnConfig="true"; //Indonesia
				}else {
					return rtnConfig;
				}	
			}
		}else {
			String[] stnd = configRange.split("-");
			int start = Integer.parseInt(stnd[0]);
			int end = Integer.parseInt(stnd[1]);
			if(configid >= start && configid <= end) {
				return rtnConfig="true"; //Indonesia
			}else {
				return "false";
			}
		}
		return configRange;
	}

}
