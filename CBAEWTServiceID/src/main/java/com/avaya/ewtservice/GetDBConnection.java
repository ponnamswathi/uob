package com.avaya.ewtservice;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.avaya.encrypt.TripleDes;


/**
 * @author sponnam
 * @createdon Dec 12, 2022
 *
 */
public class GetDBConnection {
	private static final Logger log = LogManager.getLogger(GetDBConnection.class);
	public static Connection idconn = null;
	public static Connection getConnection(String country, boolean reconnectFlag) {
		try {
			if(country.equals("ID")) {
				if(idconn == null || idconn.isClosed() || reconnectFlag) {
					try {
						try {
						if(reconnectFlag && idconn!=null) {
							idconn.close();
						}
						}catch(Exception ex){
							log.error("Unable to close existing connection. Continue to create new connection..!");
						}
						log.info("Creating New DB connection..!");
						String url = LoadConfig.ewtProp.getProperty("IDOCM_DBURL");
						Properties props = new Properties();
						props.setProperty("user",LoadConfig.ewtProp.getProperty("IDOCM_DBUSER"));
						String pwd = "";
						TripleDes td = new TripleDes();
						pwd = td.decrypt(LoadConfig.ewtProp.getProperty("IDOCM_DBPASS"));
						props.setProperty("password", pwd);
						idconn = DriverManager.getConnection(url, props);
						log.info("ID OCM DB Connection created successfully..!");
						return idconn;
					} /*
						 * catch (FileNotFoundException e) {
						 * log.error("Error while getting ID DB Connection :",e); }catch (IOException e)
						 * { log.error("Error while getting ID DB Connection :",e); }
						 */catch (SQLException e) {
							 
						log.error("Error while getting ID DB Connection :",e);
						runshell();
					} catch (Exception e) {
						log.error("Error while getting ID DB Connection :",e);
					}
				}else {
					return idconn;
				}
			}else {
				log.warn("Invalid country code while getting DB connection. country:"+country);
			}
		}catch (SQLException e) {
			log.error("Error while getting DB Connection :",e);
		} catch (Exception e) {
			log.error("Error while getting DB Connection :",e);
		}
		return null;
	}
	
	public static void runshell() {
	    try {
	    	log.debug("Executing the Shell Script : sh "+LoadConfig.ewtProp.getProperty("SERVICE_CMD")+" restart");
	      Process porc = Runtime.getRuntime().exec("sh "+LoadConfig.ewtProp.getProperty("SERVICE_CMD")+" restart");
	      		//+ "/opt/AvayaCustom/CBAEWTService/SDEWTService.sh restart");
	      BufferedReader reader = new BufferedReader(new InputStreamReader(porc.getInputStream()));
	      String line;
	      while ((line = reader.readLine()) != null)
	    	  log.debug(line); 
	    } catch (IOException e) {
	      e.printStackTrace();
	    } 
	  }
	
}
