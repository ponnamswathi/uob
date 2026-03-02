package com.avaya.ewtservice;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map.Entry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.avaya.ewtservice.cbaapi.WCBMethods;
import com.microsoft.sqlserver.jdbc.SQLServerException;


/**
 * @author sponnam
 * @createdon Dec 15, 2022
 *
 */
public class SGManualProcessThread implements Runnable{

	private final static Logger log = LoggerFactory.getLogger(SGManualProcessThread.class);

	SGManualProcessThread(){
		log.info("SG:Manual Process Thread triggered for SG..!");
	}
	Date nexttriggertime = null;
	@Override
	public void run() {
		try {
			log.info("SG:Manual Process Thread started for Singapore..");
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
						UpdateRecords(); // Update records in to Memory from OCM DB to process.
						ProcessData(); //Process the Memory to schedule callback.
						log.info("SG:Next Trigger time for Processing :"+sdf.parse(sdf.format(nexttriggertime)));
					}else {
						Thread.sleep(30000); // Be calm. Loop slowly ;)
						currenttimestamp = new Date();
						continue;
					}
				}
			}catch(Exception ex) {
				log.error("SG:Error while triggering Process method : ", ex);
			}
		}catch(Exception ex) {
			log.error("SG:Error on Manual Process Thread ", ex);
		}
	}

	/**
	 * Process Data from processMapSG
	 * 
	 * */
	public static void ProcessData() {
		try {
			//Iterate AvailabilityMap
			for (Entry<Integer, String> entry : LocalMemory.availabilityMapSG.entrySet()) {
				Statement stmt = null;				
				try {
					if(LocalMemory.availabilityMapSG.get(entry.getKey()).equals("true")) {
						log.info("SG:Currently checking EWT for Config ID :"+entry.getKey());
						WCBMethods wcbObj = new WCBMethods();
						HashMap<String, String> respMap = wcbObj.getExpectedWaitTime(String.valueOf(entry.getKey()));
						if(respMap.containsKey("EWTValue")) {
							if(Integer.parseInt(respMap.get("EWTValue")) < Integer.parseInt(LoadConfig.ewtProp.getProperty("EWT_THRESHOLD"))){
								//Schedule Callback for max "MAXRECORDSTOREGISTER"  records.
							//	ArrayList<ProcessRecordBean> tempList = new ArrayList<ProcessRecordBean>();
								if(LocalMemory.processMapSG.get(entry.getKey()).size() > 0) { //Process only if array list have records.
									for(int x=0; (x<Integer.parseInt(LoadConfig.ewtProp.getProperty("MAXRECORDSTOREGISTER")) && x<LocalMemory.processMapSG.get(entry.getKey()).size()); x++) {
										if(LocalMemory.processMapSG.get(entry.getKey()).get(x) != null) {
											ProcessRecordBean pb = LocalMemory.processMapSG.get(entry.getKey()).get(x);
											log.info("SG:Iteration X Value : "+x+" >> Currently processing Record ID : "+pb.getId()+" & PhoneNumber : "+pb.getPhoneNumber());
											HashMap<String, String> cbrespMap = wcbObj.createImmediateWebCallbackRequest(String.valueOf(entry.getKey()), pb.getPhoneNumber(), pb.getTimeZone(), pb.getUui());
											if(cbrespMap.get("statuscode").equals("200")) {
												//Callback Registered Successfully..!
												String reqID = cbrespMap.get("requestId");
												//Update DB.
												if(GetDBConnection.sgconn==null)
													GetDBConnection.getConnection("SG",true);
												stmt = GetDBConnection.sgconn.createStatement();
												SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
												log.debug("SG:Query : Update SmartDialerManualUpload set RegistrationProcessStatus='Scheduled', Description='RequestID:"+reqID+"', LastChangedBy='ManualProcessor',  ProcessUpdatedDatetime='"+sdf.format(new Date())+"' where ID="+pb.getId()+"");
												int r = stmt.executeUpdate("Update SmartDialerManualUpload set RegistrationProcessStatus='Scheduled', Description='RequestID:"+reqID+"', LastChangedBy='ManualProcessor', ProcessUpdatedDatetime='"+sdf.format(new Date())+"' where ID="+pb.getId()+"");
											}else if(cbrespMap.get("statuscode").equals("998")){
												// CB registration failed due to Slot not available. Dont update DB, skip and continue to next record.
												log.debug("SG:Slot Not Available while Registering. Will retry on next attempt.");
											}else{										
												// CB registration failed. Update DB accordingly.
												if(GetDBConnection.sgconn==null)
													GetDBConnection.getConnection("SG",true);
												stmt = GetDBConnection.sgconn.createStatement();
												String statusDesc = cbrespMap.get("statusdesc");
												SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
												log.debug("SG:Query : Update SmartDialerManualUpload set RegistrationProcessStatus='Error', Description='"+statusDesc+"', LastChangedBy='ManualProcessor',  ProcessUpdatedDatetime='"+sdf.format(new Date())+"' where ID="+pb.getId()+"");
												int r = stmt.executeUpdate("Update SmartDialerManualUpload set RegistrationProcessStatus='Error', Description='"+statusDesc+"', LastChangedBy='ManualProcessor',  ProcessUpdatedDatetime='"+sdf.format(new Date())+"' where ID="+pb.getId()+"");
											}
										}
									}
	
									LocalMemory.processMapSG.get(entry.getKey()).clear();//Remove everything as it will load again freshly from DB.
								}
							}else {
								log.debug("SG:EWT is greater than Threshold. ");
								continue;
							}
						}
					}else {
						//Immediate is false. ignoring. TODO://
						log.debug("SG:Immediate is false. Skipping config ID :"+entry.getKey());
					}
				}catch(SQLServerException ex) {
					log.error("SG SQL Ex: ",ex);
					if(ex.getMessage().contains("The connection is marked by the client driver as unrecoverable")) {
						if(GetDBConnection.sgconn!=null)GetDBConnection.sgconn.close();
						if(stmt!=null)
							stmt.close();
						GetDBConnection.getConnection("SG",true);
						ProcessData();
					}
				}catch(Exception ex) {
					log.error("SG:Exception in checking EWT and scheduling Callback for Config ID :"+entry.getKey(), ex);
					continue;
				}finally {				
					try {
						if(stmt!=null)
							stmt.close();						
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}

			}
		} catch(Exception e) {
			log.error("SG:Error while getting Availability from API",e);
		}
	}

	/**
	 * Update Records in memory
	 * 
	 * */
	public static void UpdateRecords() {
		//Fetch top 3 records from DB and keep in memory for each config ID.
		log.info("SG:Inside Update Records from DB Method..");
		for (Entry<Integer, String> entry : LocalMemory.availabilityMapSG.entrySet()) {
			Statement stmt = null;ResultSet rs=null;
			//Connection con = GetDBConnection.getConnection("SG");
			String sgcid = LoadConfig.ewtProp.getProperty("CONFIG_SG");
			try {
				if(!LocalMemory.processMapSG.containsKey(entry.getKey())) {
					LocalMemory.processMapSG.put(entry.getKey(), new ArrayList<>());
				}
				if(LocalMemory.processMapSG.get(entry.getKey())!= null) {
					if(LocalMemory.processMapSG.get(entry.getKey()).size() < Integer.parseInt(LoadConfig.ewtProp.getProperty("MAXRECORDSTOLOAD")) ) {
						log.info("SG:LocalMemory processMapSG has less than "+LoadConfig.ewtProp.getProperty("MAXRECORDSTOLOAD")+"..");
						LocalMemory.processMapSG.get(entry.getKey()).clear();//Clear before loading new records..!
						if(parseSDTimeZone(sgcid, entry.getKey()).equals("true")) {//Get Records only for SG Config ID
							if(GetDBConnection.sgconn==null)
								GetDBConnection.getConnection("SG",true);
							stmt = GetDBConnection.sgconn.createStatement();
							log.info("SG:Query records for Config ID bases on Priority :"+entry.getKey());
							log.debug("SG:Query : SELECT TOP ("+LoadConfig.ewtProp.getProperty("MAXRECORDSTOLOAD")+") ID, ConfigID, PhoneNumber, TimeZone, UUI from [dbo].[SmartDialerManualUpload] where RegistrationProcessStatus='Open' and ConfigID="+entry.getKey()+" ORDER BY CASE priority WHEN 'Top' THEN 1 WHEN 'High' THEN 2 WHEN 'Med' THEN 3 END, LastChangedOn");
							 rs = stmt.executeQuery("SELECT TOP ("+LoadConfig.ewtProp.getProperty("MAXRECORDSTOLOAD")+") ID, ConfigID, PhoneNumber, TimeZone, UUI from [dbo].[SmartDialerManualUpload] where RegistrationProcessStatus='Open' and ConfigID="+entry.getKey()+" ORDER BY CASE priority WHEN 'Top' THEN 1 WHEN 'High' THEN 2 WHEN 'Med' THEN 3 END, LastChangedOn" );
							log.info("SG:Query executed successfully ordered by priority");
							while (rs.next()) {
								ProcessRecordBean prb = new ProcessRecordBean(rs.getLong("ID"),rs.getInt("ConfigID"), rs.getString("TimeZone"),rs.getString("PhoneNumber"), rs.getString("UUI"));
								if(LocalMemory.processMapSG.containsKey(entry.getKey())) {
									log.info("SG:Record with Phone number :"+rs.getString("PhoneNumber")+" added in to List.");
									LocalMemory.processMapSG.get(entry.getKey()).add(prb);
								}else {
									ArrayList<ProcessRecordBean> al = new ArrayList<>();
									al.add(prb);
									LocalMemory.processMapSG.get(entry.getKey()).add(prb);
								}
							}
							log.info("SG:Total Records in Memory for config ID : "+entry.getKey()+" is "+LocalMemory.processMapSG.get(entry.getKey()).size());
						}else {
							log.debug("SG:Config ID is not for SG. Ignoring.");
						}
					}
				}
			}catch(SQLServerException ex) {
				log.error("SG SQL Ex UpdateRecords : ",ex);
				/*try {
					if(rs!=null)
						rs.close();
					if(stmt!=null)
						stmt.close();	
					if(GetDBConnection.sgconn!=null)
						GetDBConnection.sgconn.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}*/
				if(ex.getMessage().contains("The connection is marked by the client driver as unrecoverable")) {
					
						try {
							if(rs!=null) rs.close();
							if(stmt!=null)
								stmt.close();
							if(GetDBConnection.sgconn!=null)
							GetDBConnection.sgconn.close();
						} catch (SQLException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
					GetDBConnection.getConnection("SG",true);
					UpdateRecords();
						LocalMemory.processMapSG.get(entry.getKey()).clear();
						GetDBConnection.runshell(LoadonStartup.shellScript);
				}else if(ex.getMessage().contains("The connection is closed")) 
				{
					LocalMemory.processMapSG.get(entry.getKey()).clear();
					GetDBConnection.runshell(LoadonStartup.shellScript);
					
				}else {
					GetDBConnection.getConnection("SG",true);
					UpdateRecords();
				}
			}catch(Exception e) {
				log.error("SG:Error while getting Records from DB :",e);
			}finally {				
				try {
					if(rs!=null)
						rs.close();
					if(stmt!=null)
						stmt.close();						
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
		}
	}

	static String parseSDTimeZone(String configRange, Integer configid) {
		String[] stnd = configRange.split("-");
		int start = Integer.parseInt(stnd[0]);
		int end = Integer.parseInt(stnd[1]);
		if(configid >= start && configid <= end) {
			return "true"; //Singapore
		}else {
			return "false";
		}
	}

}
