package com.avaya.ewtservice;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map.Entry;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.avaya.ewtservice.cbaapi.WCBMethods;
import com.microsoft.sqlserver.jdbc.SQLServerException;


/**
 * @author sponnam
 * @createdon Dec 15, 2022
 *
 */
public class IDManualProcessThread implements Runnable{

	private final static Logger log = LoggerFactory.getLogger(IDManualProcessThread.class);

	IDManualProcessThread(){
		log.info("ID:Manual Process Thread triggered for ID..!");
	}
	Date nexttriggertime = null;
	@Override
	public void run() {
		try {
			log.info("ID:Manual Process Thread started for Indonesia..");
			try {
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
				Date nexttriggertime = sdf.parse(sdf.format(new Date()));
				Thread.sleep(1000);
				Date currenttimestamp = new Date();

				while(true) {
					if(currenttimestamp.compareTo(nexttriggertime) >= 0) { 
						Calendar now = Calendar.getInstance();
						now.add(Calendar.MINUTE, Integer.parseInt(LoadConfig.ewtProp.getProperty("PROCESSING_FREQUENCY")));
						nexttriggertime = now.getTime();
						UpdateRecords(); // Update records in to Memory to process.
						ProcessData(); //Process the Memory to schedule callback.
						log.info("ID:Next Trigger time for Processing :"+sdf.parse(sdf.format(nexttriggertime)));
					}else {
						Thread.sleep(30000); // Be calm. Loop slowly ;)
						currenttimestamp = new Date();
						continue;
					}
				}
			}catch(Exception ex) {
				log.error("ID:Error while triggering Process method : ", ex);
			}
		}catch(Exception ex) {
			log.error("ID:Error on Manual Process Thread ", ex);
		}
	}
	
	/**
	 * Process Data from processMapID
	 * 
	 * */
	public static void ProcessData() {
		try {
			//Iterate AvailabilityMap
			Statement stmt = null;
			for (Entry<Integer, String> entry : LocalMemory.availabilityMapID.entrySet()) {
				try {
					if(LocalMemory.availabilityMapID.get(entry.getKey()).equals("true")) {
						log.info("Currently checking EWT for Config ID :"+entry.getKey());
						WCBMethods wcbObj = new WCBMethods();
						HashMap<String, String> respMap = wcbObj.getExpectedWaitTime(String.valueOf(entry.getKey()));
						if(respMap.containsKey("EWTValue")) {
							if(Integer.parseInt(respMap.get("EWTValue")) < Integer.parseInt(LoadConfig.ewtProp.getProperty("EWT_THRESHOLD"))){
								//Schedule Callback for max 3 records.
								//	ArrayList<ProcessRecordBean> tempList = new ArrayList<ProcessRecordBean>();
								
								if(LocalMemory.processMapID.get(entry.getKey()).size() > 0) { //Process only if array list have records.
									boolean cmap = false;
									int length = LocalMemory.processMapID.get(entry.getKey()).size();
									log.info("Process Memory Map length : "+length);
									for(int x=0; (x<Integer.parseInt(LoadConfig.ewtProp.getProperty("MAXRECORDSTOREGISTER")) && x<length); x++) {
										if(LocalMemory.processMapID.get(entry.getKey()).get(x) != null) {
											ProcessRecordBean pb = LocalMemory.processMapID.get(entry.getKey()).get(x);
											log.info("Iteration X Value : "+x+" >> Currently processing Record ID : "+pb.getId()+" & PhoneNumber : "+pb.getPhoneNumber()+ " & UUI : "+pb.getUui());
											String uuid =DataWriter.safeRemove(pb.getUui(),66,70);
											
											HashMap<String, String> cbrespMap = wcbObj.createImmediateWebCallbackRequest(String.valueOf(entry.getKey()), pb.getPhoneNumber(), pb.getTimeZone(), uuid);
											
											log.debug("Response map IDManual :"+cbrespMap.toString());
											if(cbrespMap.get("statuscode").equals("200")) {
												//Callback Registered Successfully..!
												String reqID = cbrespMap.get("requestId");
												//Update DB.
												if(GetDBConnection.idconn==null)
													 GetDBConnection.getConnection("ID", true);
												//Statement stmt = null;
												try{
													DataWriter.writeRecord(reqID,pb.getId()+"|"+pb.getUui()+"|"+StringUtils.substring(pb.getUui(),66,70));
												}catch(Exception ex) {
													log.error("ID:Exception Writing into file :"+reqID,pb.getId()+"|"+pb.getUui(), ex);
												}
												stmt = GetDBConnection.idconn.createStatement();
												SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
												log.debug("Query : Update SmartDialerManualUpload set RegistrationProcessStatus='Scheduled', Description='RequestID:"+reqID+"', LastChangedBy='ManualProcessor',  ProcessUpdatedDatetime='"+sdf.format(new Date())+"' where ID="+pb.getId()+"");
												int r = stmt.executeUpdate("Update SmartDialerManualUpload set RegistrationProcessStatus='Scheduled', Description='RequestID:"+reqID+"', LastChangedBy='ManualProcessor', ProcessUpdatedDatetime='"+sdf.format(new Date())+"' where ID="+pb.getId()+"");
												cmap=true;
											}else if(cbrespMap.get("statuscode").equals("998")){
												// CB registration failed due to Slot not available. Dont update DB, skip and continue to next record.
												log.debug("Slot Not Available while Registering. Will retry on next attempt.");
											}else{										
												// CB registration failed. Update DB accordingly.
												//Statement stmt = null;
												if(GetDBConnection.idconn==null)
													 GetDBConnection.getConnection("ID", false);
												stmt = GetDBConnection.idconn.createStatement();
												String statusDesc = cbrespMap.get("statusdesc");
												SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
												log.debug("Query : Update SmartDialerManualUpload set RegistrationProcessStatus='Error', Description='"+statusDesc+"', LastChangedBy='ManualProcessor',  ProcessUpdatedDatetime='"+sdf.format(new Date())+"' where ID="+pb.getId()+"");
												int r = stmt.executeUpdate("Update SmartDialerManualUpload set RegistrationProcessStatus='Error', Description='"+statusDesc+"', LastChangedBy='ManualProcessor',  ProcessUpdatedDatetime='"+sdf.format(new Date())+"' where ID="+pb.getId()+"");
												cmap=true;
											}
											//LocalMemory.processMapID.get(entry.getKey()).remove(x);//this is to remove from map once data updated
										}
									}

									LocalMemory.processMapID.get(entry.getKey()).clear();//Remove everything as it will load again freshly from DB.
								}
							}else {
								log.debug("ID:EWT is greater than Threshold. ");
								continue;
							}
						}
					}else {
						//Immediate is false. ignoring. TODO://
						log.debug("ID:Immediate is false. Skipping config ID :"+entry.getKey());
					}
				}catch(Exception ex) {
					log.error("ID:Exception in checking EWT and scheduling Callback for Config ID :"+entry.getKey(), ex);
					continue;
				}

			}
		} catch(Exception e) {
			log.error("ID:Error while getting Availability from API",e);
		}
	}

	/**
	 * Update Records in memory
	 * 
	 * */
	public static void UpdateRecords() {
		//Fetch top 3 records from DB and keep in memory for each config ID.
		log.info("ID:Inside Update Records from DB Method..");
		for (Entry<Integer, String> entry : LocalMemory.availabilityMapID.entrySet()) {
			Statement stmt = null;
			Connection con = GetDBConnection.getConnection("ID", false);
			String idcid = LoadConfig.ewtProp.getProperty("CONFIG_ID");
			try {
				if(!LocalMemory.processMapID.containsKey(entry.getKey())) {
					LocalMemory.processMapID.put(entry.getKey(), new ArrayList<>());
				}
				if(LocalMemory.processMapID.get(entry.getKey())!= null) {
					if(LocalMemory.processMapID.get(entry.getKey()).size() < Integer.parseInt(LoadConfig.ewtProp.getProperty("MAXRECORDSTOLOAD")) ) {
						log.info("ID:LocalMemory processMapID has less than "+LoadConfig.ewtProp.getProperty("MAXRECORDSTOLOAD")+"..");
						LocalMemory.processMapID.get(entry.getKey()).clear();//Clear before loading new records..!
						if(parseConfigId(idcid, entry.getKey()).equals("true")) {//Get Records only for ID Config ID
							stmt = con.createStatement();
							log.info("ID:Query records for Config ID bases on Priority :"+entry.getKey());
							log.debug("ID:Query : SELECT TOP ("+LoadConfig.ewtProp.getProperty("MAXRECORDSTOLOAD")+") ID, ConfigID, PhoneNumber, TimeZone, UUI from [dbo].[SmartDialerManualUpload] where RegistrationProcessStatus='Open' and ConfigID="+entry.getKey()+" ORDER BY CASE priority WHEN 'Top' THEN 1 WHEN 'High' THEN 2 WHEN 'Med' THEN 3 END, LastChangedOn");
							ResultSet rs = stmt.executeQuery("SELECT TOP ("+LoadConfig.ewtProp.getProperty("MAXRECORDSTOLOAD")+") ID, ConfigID, PhoneNumber, TimeZone, UUI from [dbo].[SmartDialerManualUpload] where RegistrationProcessStatus='Open' and ConfigID="+entry.getKey()+" ORDER BY CASE priority WHEN 'Top' THEN 1 WHEN 'High' THEN 2 WHEN 'Med' THEN 3 END, LastChangedOn" );
							log.info("ID:Query executed successfully ordered by priority");
							while (rs.next()) {
								
								ProcessRecordBean prb = new ProcessRecordBean(rs.getLong("ID"),rs.getInt("ConfigID"), rs.getString("TimeZone"),rs.getString("PhoneNumber"), rs.getString("UUI"));
								if(LocalMemory.processMapID.containsKey(entry.getKey())) {
									log.info("ID:Record with Phone number :"+rs.getString("PhoneNumber")+" added in to List.");
									LocalMemory.processMapID.get(entry.getKey()).add(prb);
								}else {
									ArrayList<ProcessRecordBean> al = new ArrayList<>();
									al.add(prb);
									LocalMemory.processMapID.get(entry.getKey()).add(prb);
								}
							}
							log.info("ID:Total Records in Memory for config ID : "+entry.getKey()+" is "+LocalMemory.processMapID.get(entry.getKey()).size());
						}else {
							log.debug("ID:Config ID is not for ID. Ignoring.");
						}
					}
				}
			}catch (SQLServerException e) {
				log.error("SQL Error :",e);
				//Reconnect to SG DB
				if(e.getMessage().contains("The connection is marked by the client driver as unrecoverable")) {
					GetDBConnection.getConnection("ID", true);
					UpdateRecords();
				}
			}catch(Exception e) {
				log.error("ID:Error while getting Records from DB :",e);
			}
		}
	}

	static String parseConfigId(String configRange, Integer configid) {
		String rtnConfig = "false";
		if(configRange.contains(",")) {
			String[] crng = configRange.split(",");
			log.info("Manual Config ID Ranges Length from config :",crng.length +":"+crng.toString());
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
