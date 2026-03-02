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

import com.dd.edjar.TripleDes;

/**
 * @author sponnam
 * @createdon Dec 12, 2022
 *
 */
public class GetDBConnection {
	private static final Logger log = LogManager.getLogger(GetDBConnection.class);
	public static Connection sgconn = null;
	public static Connection myconn = null;
	public static Connection thconn = null;
	public static Connection idconn = null;
	
	public static Connection getConnection(String country,boolean reconnectFlag) {
		try {
			String shellScript = LoadConfig.ewtProp.getProperty("RERUNSCRIPT");
			if(country.equals("SG")) {				
				if(sgconn == null || sgconn.isClosed() || reconnectFlag) {
					try {
						try {
							if(reconnectFlag && sgconn!=null) {
								sgconn.close();
							}
						} catch (Exception e) {
							log.error("Unable to close existing connection. Continue to create new connection..!");
						}
						String url = LoadConfig.ewtProp.getProperty("SGOCM_DBURL");
						Properties props = new Properties();
						props.setProperty("user",LoadConfig.ewtProp.getProperty("SGOCM_DBUSER"));
						String pwd = "";
						TripleDes td = new TripleDes();
						pwd = td.decrypt(LoadConfig.ewtProp.getProperty("SGOCM_DBPASS"));
						props.setProperty("password", pwd);
						sgconn = DriverManager.getConnection(url, props);
						log.info("SG OCM DB Connection created successfully..!");
						return sgconn;
					} catch (FileNotFoundException e) {
						log.error("Error while getting SG DB Connection :",e);
					}catch (IOException e) {
						log.error("Error while getting SG DB Connection :",e);
					}catch (SQLException e) {
						log.error("Error while getting SG DB Connection :",e);
						runshell(shellScript);
					} catch (Exception e) {
						log.error("Error while getting SG DB Connection :",e);
					}
				}else {
					return sgconn;
				}
			}else if(country.equals("MY")) {
				if(myconn == null || myconn.isClosed() || reconnectFlag) {
					try {
						try {
							if(reconnectFlag && myconn!=null) {
								myconn.close();
							}
						} catch (Exception e) {
							log.error("MY:Unable to close existing connection. Continue to create new connection..!");
						}
						String url = LoadConfig.ewtProp.getProperty("MYOCM_DBURL");
						Properties props = new Properties();
						props.setProperty("user",LoadConfig.ewtProp.getProperty("MYOCM_DBUSER"));
						String pwd = "";
						TripleDes td = new TripleDes();
						pwd = td.decrypt(LoadConfig.ewtProp.getProperty("MYOCM_DBPASS"));
						props.setProperty("password", pwd);
						myconn = DriverManager.getConnection(url, props);
						log.info("MY OCM DB Connection created successfully..!");
						return myconn;
					} catch (FileNotFoundException e) {
						log.error("Error while getting MY DB Connection :",e);
					}catch (IOException e) {
						log.error("Error while getting MY DB Connection :",e);
					}catch (SQLException e) {
						log.error("Error while getting MY DB Connection :",e);
						runshell(shellScript);
					} catch (Exception e) {
						log.error("Error while getting MY DB Connection :",e);
					}
				}else {
					return myconn;
				}
			}else if(country.equals("TH")) {
				if(thconn == null || thconn.isClosed() || reconnectFlag) {
					try {
						try {
							if(reconnectFlag && thconn!=null) {
								thconn.close();
							}
						} catch (Exception e) {
							log.error("TH: Unable to close existing connection. Continue to create new connection..!");
						}
						String url = LoadConfig.ewtProp.getProperty("THOCM_DBURL");
						Properties props = new Properties();
						props.setProperty("user",LoadConfig.ewtProp.getProperty("THOCM_DBUSER"));
						String pwd = "";
						TripleDes td = new TripleDes();
						pwd = td.decrypt(LoadConfig.ewtProp.getProperty("THOCM_DBPASS"));
						props.setProperty("password", pwd);
						thconn = DriverManager.getConnection(url, props);
						log.info("TH OCM DB Connection created successfully..!");
						return thconn;
					} catch (FileNotFoundException e) {
						log.error("Error while getting TH DB Connection :",e);
					}catch (IOException e) {
						log.error("Error while getting TH DB Connection :",e);
					}catch (SQLException e) {
						log.error("Error while getting TH DB Connection :",e);
						runshell(shellScript);
					} catch (Exception e) {
						log.error("Error while getting TH DB Connection :",e);
					}
				}else {
					return thconn;
				}
			}else if(country.equals("ID")) {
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
						runshell(shellScript);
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
	
	public static void runshell(String shellScript) {
	    try {
	    	log.debug("Executing the Shell Script : sh "+shellScript+" restart");
	      Process porc = Runtime.getRuntime().exec("sh "+shellScript+" restart");
	      BufferedReader reader = new BufferedReader(new InputStreamReader(porc.getInputStream()));
	      String line;
	      while ((line = reader.readLine()) != null)
	    	  log.debug(line); 
	    } catch (IOException e) {
	      e.printStackTrace();
	    } 
	  }
	
}
