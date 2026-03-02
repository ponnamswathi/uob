package com.avaya.cba.db;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Iterator;
import java.util.Properties;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.filefilter.AgeFileFilter;
import org.apache.log4j.Logger;
import org.apache.log4j.PropertyConfigurator;

/**
 * @author sponnam
 * @createdon Sep 13, 2022
 *
 */
public class CBAR2Web {

	static Logger log;

	static String configpath = "";//Path of configuration file.
	static Properties configprop = new Properties();
	static ArrayList<String> existingContactList = new ArrayList<String>();
	static PrintWriter R2WebFile;
	static Connection con = null;
	public static void main(String[] args) {
		PropertyConfigurator.configure(".//log4j_SD.properties");
		log = Logger.getLogger(CBAR2Web.class);
		log.info("Log4j properties initialized Successfully..!");
		log.info("============== Generate R2Web report Starts ==============");

		if(args[0] != null) {
			configpath = args[0];
		}

		try {
			readProperty();
			//deleteOldFiles();
			generateFile(configprop.getProperty("R2WEB_LC").replace("null", ""));

		} catch (Exception e) {
			log.error("Error while creating R2Web file :",e);
			log.info("R2Web Report Failed.");
		}finally {
			//At last.
			R2WebFile.flush();//finally write all the invalid phone number to file.
			R2WebFile.close();
			log.info("R2Web Report created successfully..!");
		}
		log.info("============== Generate R2Web report Ends ==============");
	}
	
	public static void deleteOldFiles() {
		try {
			Calendar cal = new GregorianCalendar();
			cal.add(Calendar.DAY_OF_MONTH, 0);
			Date retentionday = cal.getTime();
			log.info("Removing old file on path :"+configprop.getProperty("R2WEBREPORT_PATH"));
			File targetDir = new File(configprop.getProperty("R2WEBREPORT_PATH"));
			Iterator<File> filesToDelete = FileUtils.iterateFiles(targetDir, new AgeFileFilter(retentionday), null);
			while (filesToDelete.hasNext()) {
				 FileUtils.deleteQuietly(filesToDelete.next());
			} 
			log.info("Old files cleaned up on :"+configprop.getProperty("R2WEBREPORT_PATH"));
		}catch(Exception e) {
			log.warn(" >>> Unable to delete File :", e);
		}
	}

	/**
	 * Read Configuration file
	 * */
	private static Properties readProperty() {
		InputStreamReader in = null;
		try {
			log.debug("Config path :"+configpath);
			in = new InputStreamReader(new FileInputStream(configpath+"/Config.properties"), "UTF-8");
			configprop.load(in);
			log.info("Property file loaded successfully..!");
		} catch (IOException e) {
			log.error("Exception in reading the properties file :",e);
			log.info("Exiting from Applicaiton..!");
			System.exit(0);
		} finally {
			if (in != null) {
				try {
					in.close();
				} catch (IOException ex) {
					log.error("Error while closing stream :",ex);
				}
			}
		}
		return configprop;
	}

	/**
	 * Post-processing will be done here for R2Web dump. 
	 * @throws UnsupportedEncodingException 
	 * @throws FileNotFoundException 
	 * */
	private static void generateFile(String Location) {
		Statement stmt;
		try {
			String query = "select a.id,a.name as RoleName,description,--b.permission_id,\r\n "
					+ " case when b.name='LICENSE_MANAGEMENT' then 'License Management' "
					+ " when b.name='USERS_EDITION' then 'User Management' "
		            + " when b.name='ROLE_EDITION' then 'Role Management' "
		            + " when b.name='GLOBAL_SETTINGS_EDITION' then 'Global Settings Management' "
		            + " when b.name='CALLBACK_CONF_EDITION' then 'Callback Configuration Management' "
		            + " when b.name='REP_CALL_DISPOSITION' then 'Call Disposition Summary Report' "
		            + " when b.name='REP_DAILY_SUMMARY' then 'Daily Summary Report' "
		            + " when b.name='REP_HOURLY_SUMMARY' then 'Hourly Summary Report' "
		            + " when b.name='REP_PENDING_CALLBACK' then 'Pending Callbacks Report' "
		            + " when b.name='PENDING_CALLBACK_CANCELLATION' then 'Pending Callbacks Cancellation' "          
		            + "  when b.name='SITES_CONFIG_EDITION' then 'Site Definitions' "
		            + "  when b.name='REST-API_PERMISSION' then 'CCM API' "
		            + "  when b.name='REP_PENDING_CALLBACK_SUMMARY' then 'Pending Callbacks Summary Report' "
		            + "  when b.name='OCEANA_CONFIGURATION' then 'Oceana Configuration' "
		            + "  when b.name='LOB_CONFIGURATION' then 'LOB Configuration' "
		            + "  when b.name='ACCESS_DASHBOARDS_AS_EDITOR' then 'Access Dashboards as Editor' "
		            + "  when b.name='ACCESS_DASHBOARDS_AS_VIEWER' then 'Access Dashboards as Viewer' "
		            + " else b.name "
		            + " end as PermissionName "
		            //,b.permorder 
		            + "    from  (select r.id,r.name,r.description from role r) as a  "
		            + "  \r\n inner join ( " 
		            + "   	select rp.role_id,rp.permission_id,p.name,p.permorder "
		            + "     from role_permission rp  inner join permission p on rp.permission_id = p.id ) as b "
		            + "  \r\n	on b.role_id = a.id  ";
			String userfilePath=configprop.getProperty("R2WEBREPORT_PATH")+"/";
			String filePath=userfilePath+configprop.getProperty("R2ROLEREPORT_FILE")+"/";
			log.info("Generate R2Web Users and Roles Report for : " +Location);
			
			if(Location!=null && Location.equalsIgnoreCase("ALL")) {
				generateFileMap(userfilePath+configprop.getProperty("R2WEBREPORT_FILE_SG"),configprop.getProperty("R2WEB_QUERY_SG"),"");
				generateFileMap(userfilePath+configprop.getProperty("R2WEBREPORT_FILE_TH"),configprop.getProperty("R2WEB_QUERY_TH"),"");
				generateFileMap(userfilePath+configprop.getProperty("R2WEBREPORT_FILE_MY"),configprop.getProperty("R2WEB_QUERY_MY"),"");
				generateFileMap(filePath.replace("LOCALE", "SG"),query,"SG");			
				generateFileMap(filePath.replace("LOCALE", "MY"),query,"MY");
				generateFileMap(filePath.replace("LOCALE", "TH"),query,"TH");
			}else if(Location!=null && (Location.equalsIgnoreCase("SG,MY") || Location.equalsIgnoreCase("MY,SG"))){
				generateFileMap(userfilePath+configprop.getProperty("R2WEBREPORT_FILE_MY"),configprop.getProperty("R2WEB_QUERY_MY"),"");
				generateFileMap(userfilePath+configprop.getProperty("R2WEBREPORT_FILE_SG"),configprop.getProperty("R2WEB_QUERY_SG"),"");
				generateFileMap(filePath.replace("LOCALE", "SG"),query,"SG");			
				generateFileMap(filePath.replace("LOCALE", "MY"),query,"MY");
			}else {
				generateFileMap(userfilePath+configprop.getProperty("R2WEBREPORT_FILE_"+Location),configprop.getProperty("R2WEB_QUERY_")+Location,"");
				generateFileMap(filePath.replace("LOCALE", Location),query,Location);
			}
			
			/*
			 * if(Location!=null && Location.equalsIgnoreCase("ID")) {
			 * generateFileMap(userfilePath+configprop.getProperty("R2WEBREPORT_FILE_ID"),
			 * configprop.getProperty("R2WEB_QUERY_ID"),"");
			 * generateFileMap(filePath.replace("LOCALE", "ID"),query,"ID"); }else
			 * if(Location!=null && Location.equalsIgnoreCase("TH")){
			 * generateFileMap(userfilePath+configprop.getProperty("R2WEBREPORT_FILE_TH"),
			 * configprop.getProperty("R2WEB_QUERY_TH"),"");
			 * generateFileMap(filePath.replace("LOCALE", "TH"),query,"TH"); }else
			 * if(Location!=null && (Location.equalsIgnoreCase("SG,MY") ||
			 * Location.equalsIgnoreCase("MY,SG"))){
			 * generateFileMap(userfilePath+configprop.getProperty("R2WEBREPORT_FILE_MY"),
			 * configprop.getProperty("R2WEB_QUERY_MY"),"");
			 * generateFileMap(userfilePath+configprop.getProperty("R2WEBREPORT_FILE_SG"),
			 * configprop.getProperty("R2WEB_QUERY_SG"),"");
			 * generateFileMap(filePath.replace("LOCALE", "SG"),query,"SG");
			 * generateFileMap(filePath.replace("LOCALE", "MY"),query,"MY"); }}else
			 * if(Location!=null && (Location.equalsIgnoreCase("SG,MY") ||
			 * Location.equalsIgnoreCase("MY,SG"))){
			 * generateFileMap(userfilePath+configprop.getProperty("R2WEBREPORT_FILE_MY"),
			 * configprop.getProperty("R2WEB_QUERY_MY"),"");
			 * generateFileMap(userfilePath+configprop.getProperty("R2WEBREPORT_FILE_SG"),
			 * configprop.getProperty("R2WEB_QUERY_SG"),"");
			 * generateFileMap(filePath.replace("LOCALE", "SG"),query,"SG");
			 * generateFileMap(filePath.replace("LOCALE", "MY"),query,"MY"); }else {
			 * generateFileMap(userfilePath+configprop.getProperty("R2WEBREPORT_FILE_SG"),
			 * configprop.getProperty("R2WEB_QUERY_SG"),"");
			 * generateFileMap(userfilePath+configprop.getProperty("R2WEBREPORT_FILE_TH"),
			 * configprop.getProperty("R2WEB_QUERY_TH"),"");
			 * generateFileMap(userfilePath+configprop.getProperty("R2WEBREPORT_FILE_MY"),
			 * configprop.getProperty("R2WEB_QUERY_MY"),"");
			 * generateFileMap(filePath.replace("LOCALE", "SG"),query,"SG");
			 * generateFileMap(filePath.replace("LOCALE", "MY"),query,"MY");
			 * generateFileMap(filePath.replace("LOCALE", "TH"),query,"TH"); }
			 */
			
			
			
		} catch (Exception e) {
			log.error("Error while creating R2 Web Report:",e);
			log.info("Exiting from Applicaiton..!");
			System.exit(1);
		}finally {
			
				try {
					if(con!=null)
					con.close();
				} catch (SQLException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
		}
		log.info("Generate R2Web Reports Ended ..");
	}
	private static void generateFileMap(String fileName,String query,String locale) throws SQLException{
		Statement stmt=null;
				ResultSet rs = null;
				log.info("File Path: "+fileName);
			try {
				log.info("Getting DB Connection..!");				
				//Read the Recon Dump data
				if(con==null)
					con = GetDBConnection.getConnection();
				
				R2WebFile = new PrintWriter(fileName, "UTF-8");
				stmt = con.createStatement();
				if(locale!=null && !locale.equals(""))
				{	query = query + " where a.name like '"+locale+"%' order by a.id,permorder asc";
					log.debug("Query for R2 Web Role Report : "+query);
					rs = stmt.executeQuery(query);
				}else {					
					log.debug("Query for R2 Web User Report : "+query);
					rs = stmt.executeQuery(query.replace("\"", ""));
				}
				 
				log.info("Query executed successfully");
				StringBuilder tmp1 = new StringBuilder("");
				//R2WebFile.println("-------------+------------+--------------+----------------+----------+----------------------------+---------------");
				if(locale!=null && !locale.equals(""))
				{
					tmp1 = appendData(tmp1, "id", 1);					
					tmp1 = appendData(tmp1, "rolename", 2);
					tmp1 = appendData(tmp1, "description", 3);
					tmp1 = appendData(tmp1, "permissionname", 4);
				}else{
					tmp1 = appendData(tmp1, "userid", 1);					
					tmp1 = appendData(tmp1, "firstname", 2);
					tmp1 = appendData(tmp1, "lastname", 3);
					//tmp1 = appendData(tmp1, "login", 4);
					tmp1 = appendData(tmp1, "department", 4);
					tmp1 = appendData(tmp1, "status", 5);
					tmp1 = appendData(tmp1, "lastaccessdate", 6);
					tmp1 = appendData(tmp1, "role", 7);
				}
				R2WebFile.println(tmp1.toString());
				//R2WebFile.println("------------------------------------------------------------------------------- -------------------- ------------------------------------------------------------------------------- --------------------");
				//log.debug("Header : "+"H"+new SimpleDateFormat("YYYYMMDD").format(new Date()));
				String userID = "";
				int i =0;
				
					while (rs.next()) {
						try {
							//100+|+10+|+100+|+15
							StringBuilder tmp = new StringBuilder("");
								//New StoreName
								//R2WebFile.println("------------------------------------------------------------------------------- -------------------- ------------------------------------------------------------------------------- --------------------");
							if(locale!=null && !locale.equals(""))
							{	
								tmp = appendData(tmp, rs.getString(1), 1);
								tmp = appendData(tmp, rs.getString(2), 2);
								tmp = appendData(tmp, rs.getString(3), 3);
								tmp = appendData(tmp, rs.getString(4), 4);
							}else {
								tmp = appendData(tmp, rs.getString(1), 1);
								tmp = appendData(tmp, rs.getString(2), 2);
								tmp = appendData(tmp, rs.getString(3), 3);
								tmp = appendData(tmp, rs.getString(4), 4);
								tmp = appendData(tmp, rs.getString(5), 5);
								tmp = appendData(tmp, rs.getString(6), 6);
								tmp = appendData(tmp, rs.getString(7), 7);
							}
								R2WebFile.println(tmp.toString());
								//R2WebFile.println("_______________________________________________________________________________ __________ _______________________________________________________________________________ _______________");
								userID=rs.getString(1);
							if(userID!=null)i++;
							
						}catch(Exception e) {
							log.error("Error while processing record :",e);
							continue;
						}
					}
				
			R2WebFile.println("Total Records:"+i);
			log.debug("Total record count : "+i);
			} catch (SQLException e) {
				log.error("Error while DB Connection :",e);
				System.exit(1);
			} catch (UnsupportedEncodingException e1) {
				e1.printStackTrace();
			} catch (FileNotFoundException e) {
				log.error("Error while reading property File :",e);
				log.info("R2Web Report Failed.");
			} finally {
				if(stmt!=null)stmt.close();
				if(rs!=null)rs.close();
				if(R2WebFile!=null)
					R2WebFile.close();
			}
	}
	
	private static StringBuilder appendData(StringBuilder sb, String data, int colindex) {
		if(colindex==1) {
			//sb = sb.append(String.format("%-" + 80 + "." + 80 + "s", data)+"|");
			sb = sb.append(data);
		}if(colindex>=2) {
			//sb = sb.append(String.format("%-" + 20 + "." + 20 + "s", data)+"|");
			sb = sb.append("|"+data);
		}/*if(colindex==3) {
			sb = sb.append(String.format("%-" + 80 + "." + 80 + "s", data)+"|");
		}if(colindex==4) {
			sb = sb.append(String.format("%-" + 20 + "." + 20 + "s", data));
		}*/
		
		return sb;
	}
}
