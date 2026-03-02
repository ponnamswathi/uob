package com.avaya.ewtservice;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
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
			while(true) {
				if(currenttimestamp.compareTo(nexttriggertime) >= 0) { 
					if(firstcheck) {// To trigger always on 01 or 31 minute. // Advised by Gan and added on 7-Feb-2023
						//Get near by hour 01 or 31 minute.
						Date d=new Date();
						int minstowait = 0;
						if(d.getMinutes() > 01 && d.getMinutes() < 31){
							minstowait = 31- d.getMinutes();
						}else if(d.getMinutes() > 31) {
							minstowait = 61- d.getMinutes();
						}
						Calendar now = Calendar.getInstance();
						now.add(Calendar.MINUTE, minstowait);
						nexttriggertime = now.getTime();
						firstcheck = false;
					}else {
						Calendar now = Calendar.getInstance();
						//now.add(Calendar.MINUTE, Integer.parseInt(LoadConfig.ewtProp.getProperty("AVAILABILITY_FREQUENCY")));
						now.add(Calendar.MINUTE, 30); // To trigger always on 01 or 31 minute. // Advised by Gan and changed on 7-Feb-2023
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
			Statement stmt = null;
			
			//Iterate AvailabilityMap for SG
			if(country.equals("SG")) {
				for (Map.Entry<Integer, String> entry : LocalMemory.availabilityMapSG.entrySet()) {
					try {
						log.info("Currently checking Availability for SG Config ID :"+entry.getKey());

						//log.info("ConfigID : "+entry.getKey()+", TimeZone : "+getTimezone(entry.getKey()));
						WCBMethods wcbObj = new WCBMethods();
						HashMap<String, String> respMap = wcbObj.getAvaibility(String.valueOf(entry.getKey()), getEWTTimezone(entry.getKey(),country));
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
								//Connection con = GetDBConnection.getConnection("SG",false);
								stmt = GetDBConnection.sgconn.createStatement();
								SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
								log.debug("Query : Update SmartDialerManualUpload set RegistrationProcessStatus='Rejected', Description='404 Config ID not found', LastChangedBy='ManualProcessor',  ProcessUpdatedDatetime='"+sdf.format(new Date())+"' where ConfigID="+entry.getKey()+"");
								int r = stmt.executeUpdate("Update SmartDialerManualUpload set RegistrationProcessStatus='Rejected', Description='404 Config ID not found', LastChangedBy='ManualProcessor',  ProcessUpdatedDatetime='"+sdf.format(new Date())+"' where ConfigID="+entry.getKey()+"");
							}
						}
					}catch(SQLServerException ex) {
						log.error("SQL Ex: ",ex);
						if(ex.getMessage().contains("The connection is marked by the client driver as unrecoverable")) {
							GetDBConnection.getConnection("SG",true);
							updateAvailability("SG");
						}
					}catch(Exception ex) {
						log.error("Exception in getting Availability for Config ID :"+entry.getKey()+" :", ex);
						continue;
					}finally {
						if(stmt!=null)stmt.close();
					}
				}
				LocalMemory.availabilityMapSG.putAll(temp);//Update the Map with new data.
				log.info(">>>>> Availability Map for SG after updating Availability :"+LocalMemory.availabilityMapSG);
			}else if(country.equals("MY")) {
				for (Map.Entry<Integer, String> entry : LocalMemory.availabilityMapMY.entrySet()) {
					try {
						log.info("Currently checking Availability for MY Config ID :"+entry.getKey());
						//log.info("ConfigID : "+entry.getKey()+", TimeZone : "+getTimezone(entry.getKey()));
						WCBMethods wcbObj = new WCBMethods();
						HashMap<String, String> respMap = wcbObj.getAvaibility(String.valueOf(entry.getKey()), getEWTTimezone(entry.getKey(),country));
						if(respMap.containsKey("immediate")) {
							temp.put(entry.getKey(), respMap.get("immediate"));
						}else {
							//Default make it to false.
							temp.put(entry.getKey(),"false");
							if(respMap.get("statuscode").equals("404")) {
								//Update DB for all this config ID as error.
								//Statement stmt = null;
								//Connection con = GetDBConnection.getConnection("MY",false);
								stmt = GetDBConnection.myconn.createStatement();
								SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
								log.debug("Query : Update SmartDialerManualUpload set RegistrationProcessStatus='Rejected', Description='404 Config ID not found', LastChangedBy='ManualProcessor',  ProcessUpdatedDatetime='"+sdf.format(new Date())+"' where ConfigID="+entry.getKey()+"");
								int r = stmt.executeUpdate("Update SmartDialerManualUpload set RegistrationProcessStatus='Rejected', Description='404 Config ID not found', LastChangedBy='ManualProcessor',  ProcessUpdatedDatetime='"+sdf.format(new Date())+"' where ConfigID="+entry.getKey()+"");
							}
						}
					}catch(SQLServerException ex) {
						log.error("SQL Ex: ",ex);
						if(ex.getMessage().contains("The connection is marked by the client driver as unrecoverable")) {
							GetDBConnection.getConnection("MY",true);
							updateAvailability("MY");
						}
					}catch(Exception ex) {
						log.error("Exception in getting Availability for Config ID MY :"+entry.getKey());
						continue;
					}finally {
						if(stmt!=null)stmt.close();
					}
				}
				LocalMemory.availabilityMapMY.putAll(temp);//Update the Map with new data.
				log.info(">>>>> Availability Map for MY after updating Availability :"+LocalMemory.availabilityMapMY);
			}else if(country.equals("TH")) {
				for (Map.Entry<Integer, String> entry : LocalMemory.availabilityMapTH.entrySet()) {
					try {
						log.info("Currently checking Availability for TH Config ID :"+entry.getKey());

						//log.info("ConfigID : "+entry.getKey()+", TimeZone : "+getTimezone(entry.getKey()));
						WCBMethods wcbObj = new WCBMethods();
						HashMap<String, String> respMap = wcbObj.getAvaibility(String.valueOf(entry.getKey()), getEWTTimezone(entry.getKey(),country));
						if(respMap.containsKey("immediate")) {
							temp.put(entry.getKey(), respMap.get("immediate"));
						}else {
							//Default make it to false.
							temp.put(entry.getKey(),"false");
							//Mr.Gan : 30-Jan-2023 - To handle invalid config ID records
							if(respMap.get("statuscode").equals("404")) {
								//Update DB for all this config ID as error.
								/*Statement stmt = null;
								Connection con = GetDBConnection.getConnection("TH",false);*/
								
								stmt = GetDBConnection.thconn.createStatement();
								SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
								log.debug("Query : Update SmartDialerManualUpload set RegistrationProcessStatus='Rejected', Description='404 Config ID not found', LastChangedBy='ManualProcessor',  ProcessUpdatedDatetime='"+sdf.format(new Date())+"' where ConfigID="+entry.getKey()+"");
								int r = stmt.executeUpdate("Update SmartDialerManualUpload set RegistrationProcessStatus='Rejected', Description='404 Config ID not found', LastChangedBy='ManualProcessor',  ProcessUpdatedDatetime='"+sdf.format(new Date())+"' where ConfigID="+entry.getKey()+"");
							}
						}
					}catch(SQLServerException ex) {
						log.error("SQL Ex: ",ex);
						if(ex.getMessage().contains("The connection is marked by the client driver as unrecoverable")) {
							GetDBConnection.getConnection("TH",true);
							updateAvailability("TH");
						}
					}catch(Exception ex) {
						log.error("Exception in getting Availability for Config ID TH :"+entry.getKey());
						continue;
					}finally {
						if(stmt!=null)stmt.close();
					}
				}//Iterate AvailabilityMap for ID
				if(country.equals("ID")) {
					for (Map.Entry<Integer, String> entry : LocalMemory.availabilityMapID.entrySet()) {
						try {
							log.info("Currently checking Availability for ID Config ID :"+entry.getKey());

							//log.info("ConfigID : "+entry.getKey()+", TimeZone : "+getTimezone(entry.getKey()));
							WCBMethods wcbObj = new WCBMethods();
							HashMap<String, String> respMap = wcbObj.getAvaibility(String.valueOf(entry.getKey()), getEWTTimezone(entry.getKey(),country));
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
									//Statement stmt = null;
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
				LocalMemory.availabilityMapTH.putAll(temp);//Update the Map with new data.
				log.info(">>>>> Availability Map for TH after updating Availability :"+LocalMemory.availabilityMapTH);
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
			Statement stmt = null;ResultSet rs =null;
			//Update for Singapore.
			if(LoadonStartup.loadCountry.contains("SG")) {
				try {
					//Connection con = GetDBConnection.sgconn ;
					if(GetDBConnection.sgconn!=null) {
						stmt = GetDBConnection.sgconn.createStatement();
						log.debug("SG:Query : SELECT distinct [ConfigID] FROM [SmartDialerManualUpload] where RegistrationProcessStatus='Open'");
						 rs = stmt.executeQuery("SELECT distinct [ConfigID] FROM [SmartDialerManualUpload] where RegistrationProcessStatus='Open'");
						log.info("SG:Query executed successfully for Singapore");
						while (rs.next()) {
							int configid = rs.getInt(1);
							if(!LocalMemory.availabilityMapSG.containsKey(configid)) {
								//Add the Config ID in to existing Map.
								LocalMemory.availabilityMapSG.put(configid, "false");
							}else {
								//don't update
							}
						}
						log.info("SG:Availability Map SG after updating Unique Config ID :"+LocalMemory.availabilityMapSG);
						updateAvailability("SG");
					}else {
						log.warn("SG:DB Connection for SG Not available. waiting for next iteration.");
					}
				}catch(SQLServerException ex) {
					log.error("SQL Ex: ",ex);
					if(ex.getMessage().contains("The connection is marked by the client driver as unrecoverable")) {
						GetDBConnection.getConnection("SG",true);
						updateConfigID();
					}
				}catch (Exception e) {
					log.error("Error :",e);
				}finally {
					if(rs!=null)rs.close();
					if(stmt!=null)stmt.close();
				}
			}
			if(LoadonStartup.loadCountry.contains("MY")) {
			//Update for Malaysia.
			ResultSet rs1 = null;
			try {
				//Connection conmy = GetDBConnection.myconn;
				if(GetDBConnection.myconn!=null) {
					stmt = GetDBConnection.myconn.createStatement();
					log.debug("MY:Query : SELECT distinct [ConfigID] FROM [SmartDialerManualUpload] where RegistrationProcessStatus='Open'");
					 rs1 = stmt.executeQuery("SELECT distinct [ConfigID] FROM [SmartDialerManualUpload] where RegistrationProcessStatus='Open'");
					log.info("MY:Query executed successfully for Malaysia");
					while (rs1.next()) {
						int configid = rs1.getInt(1);
						if(!LocalMemory.availabilityMapMY.containsKey(configid)) {
							//Add the Config ID in to existing Map.
							LocalMemory.availabilityMapMY.put(configid, "false");
						}else {
							//don't update
						}
					}
					log.info("MY:Availability Map MY after updating Unique Config ID :"+LocalMemory.availabilityMapMY);
					updateAvailability("MY");
				}else {
					log.warn("MY:DB Connection for MY Not available. waiting for next iteration.");
				}
			}catch(SQLServerException ex) {
				log.error("SQL Ex: ",ex);
				if(ex.getMessage().contains("The connection is marked by the client driver as unrecoverable")) {
					GetDBConnection.getConnection("MY",true);
					updateConfigID();
				}
			}catch (Exception e) {
				log.error("Error :",e);
			}finally {
				if(rs1!=null)rs1.close();
				if(stmt!=null)stmt.close();
			}
			}
			if(LoadonStartup.loadCountry.contains("TH")) {
			ResultSet rs2 = null;
				//Update for Thailand.
				try {
					//Connection conth = GetDBConnection.thconn;
					if(GetDBConnection.thconn!=null) {
						stmt = GetDBConnection.thconn.createStatement();
						log.debug("TH:Query : SELECT distinct [ConfigID] FROM [SmartDialerManualUpload] where RegistrationProcessStatus='Open'");
						 rs2 = stmt.executeQuery("SELECT distinct [ConfigID] FROM [SmartDialerManualUpload] where RegistrationProcessStatus='Open'");
						log.info("TH:Query executed successfully for Thailand.");
						while (rs2.next()) {
							int configid = rs2.getInt(1);
							if(!LocalMemory.availabilityMapTH.containsKey(configid)) {
								//Add the Config ID in to existing Map.
								LocalMemory.availabilityMapTH.put(configid, "false");
							}else {
								//don't update
							}
						}
						log.info("TH:Availability Map TH after updating Unique Config ID :"+LocalMemory.availabilityMapTH);
						updateAvailability("TH");
					}else {
						log.warn("TH:DB Connection for TH Not available. waiting for next iteration.");
					}
				}catch(SQLServerException ex) {
					log.error("SQL Ex: ",ex);
					if(ex.getMessage().contains("The connection is marked by the client driver as unrecoverable")) {
						GetDBConnection.getConnection("TH",true);
						updateConfigID();
					}
				}catch (Exception e) {			
					log.error("Error :",e);
				}finally {
					if(rs2!=null)rs2.close();
					if(stmt!=null)stmt.close();
				}
			}
			
			if(LoadonStartup.loadCountry.contains("TH")) {
				ResultSet rs2 = null;
			//Update for Indonesia.
				try {
					Connection con = GetDBConnection.idconn;//getConnection("ID", false);//GetDBConnection.idconn ;
					if(con!=null) {
						stmt = con.createStatement();
						log.debug("ID:Query : SELECT distinct [ConfigID] FROM [SmartDialerManualUpload] where RegistrationProcessStatus='Open'");
						rs2 = stmt.executeQuery("SELECT distinct [ConfigID] FROM [SmartDialerManualUpload] where RegistrationProcessStatus='Open'");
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
			}
		} catch(Exception e) {
			//jobID = "";
			log.error("Error while updating Unique Config ID. ",e);
		}
	}

	private static String getEWTTimezone(int configid,String country){
		try {
			String tz = "+8.0"; //default is sg timezone.
			//String sgcid = LoadConfig.ewtProp.getProperty("CONFIG_SG");
			if(country.equals("TH")) {
				String cid = LoadConfig.ewtProp.getProperty("CONFIG_TH");
				if(isSDEWTTimeZone(cid, configid).equals("true")) {
					tz = LoadConfig.ewtProp.getProperty("EWTTIMEZONE");;
					log.info(country+":Setting timezone for config ID "+configid);
					return tz;
				}
			}else if(country.equals("MY")) {
				String cid = LoadConfig.ewtProp.getProperty("CONFIG_MY");
				if(isSDEWTTimeZone(cid, configid).equals("true")) {
					tz = LoadConfig.ewtProp.getProperty("EWTTIMEZONE");;
					log.info(country+":Setting timezone for config ID "+configid);
					return tz;
				}
			}else if(country.equals("ID")) {
				String cid = LoadConfig.ewtProp.getProperty("CONFIG_ID");
				if(isSDEWTTimeZoneID(cid, configid).equals("true")) {
					tz = LoadConfig.ewtProp.getProperty("EWTTIMEZONE");;
					log.info(country+":Setting timezone for config ID "+configid);
					return tz;
				}
			}else if(country.equals("SG")) {
				String cid = LoadConfig.ewtProp.getProperty("CONFIG_SG");
				if(isSDEWTTimeZone(cid, configid).equals("true")) {
					tz = LoadConfig.ewtProp.getProperty("EWTTIMEZONE");;
					log.info(country+":Setting timezone for config ID "+configid);
					return tz;
				}
			}
			/*String thcid = LoadConfig.ewtProp.getProperty("CONFIG_TH");
			if(isSDEWTTimeZone(thcid, configid).equals("true")) {
				tz = "+7.0";
				log.info("TH:Setting TH timezone for config ID "+configid);
				return tz;
			}
			String mycid = LoadConfig.ewtProp.getProperty("CONFIG_MY");
			if(isSDEWTTimeZone(mycid, configid).equals("true")) {
				tz = "+8.0";
				log.info("MY:Setting MY timezone for config ID "+configid);
				return tz;
			}*/
			log.warn("Setting default (+8.0) timezone for config ID "+configid);
			return tz; //Default
		}catch(Exception ex) {
			log.error("Exception while getting timezone setting default timezone +8.0 :",ex);
			return "+8.0";
		}
	}

	static String isSDEWTTimeZone(String configRange, Integer configid) {
		String[] stnd = configRange.split("-");
		int start = Integer.parseInt(stnd[0]);
		int end = Integer.parseInt(stnd[1]);
		if(configid >= start && configid <= end) {
			return "true"; //Singapore
		}else {
			return "false";
		}
	}
	static String isSDEWTTimeZoneID(String configRange, Integer configid) {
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
