/**
 * 
 */
package com.avaya.cba.db;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import org.apache.log4j.Logger;

import com.avaya.encrypt.EDNew;


/**
 * @author sponnam
 * @createdon Aug 12, 2022
 *
 */
public class GetDBConnection {

	static Logger log = Logger.getLogger(GetDBConnection.class);
	static Connection conn = null;

	public static Connection getConnection() {
		try {
			if(conn != null) {
				conn.close();
			}
				String url = CBAR2Web.configprop.getProperty("DBURL");
				Properties props = new Properties();
				props.setProperty("user",CBAR2Web.configprop.getProperty("DBUSER"));
				String pwd = "";
				EDNew td = new EDNew();
				pwd = td.decrypt(CBAR2Web.configprop.getProperty("DBPASS"),"");
				props.setProperty("password", pwd);
				//props.setProperty("ssl","true");
				conn = DriverManager.getConnection(url, props);
				log.info("Postgres Connection created successfully..!");
			
		}catch (SQLException e) {
			log.error("Error while getting Connection :",e);
		} catch (Exception e) {
			log.error("Error while getting Connection :",e);
		}
		return conn;
	}

}