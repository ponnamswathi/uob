/**
 * 
 */
package com.avaya.cbacustomservice;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.dd.edjar.TripleDes;

/**
 * @author sponnam
 * @createdon Jun 13, 2022
 *
 */
public class GetPostgresConnection {
	private static final Logger log = LogManager.getLogger(GetPostgresConnection.class);
	private static Connection conn = null;

	

	public static Connection getConnection() {
		try {
			if(conn == null || conn.isClosed()) {
//				FileInputStream inputStream;
//				inputStream = new FileInputStream("/opt/AvayaCustom/CBACustomService/CBACustom.properties");
//				Properties cbaProp = new Properties();
//				cbaProp.load(inputStream);
//				//String url = "jdbc:postgresql://10.189.225.136:6198/callback";
				String url = LoadConfig.cbaProp.getProperty("DBURL");
				Properties props = new Properties();
				props.setProperty("user",LoadConfig.cbaProp.getProperty("DBUSER"));
				String pwd = "";
				TripleDes td = new TripleDes();
				pwd = td.decrypt(LoadConfig.cbaProp.getProperty("DBPASS"));
				props.setProperty("password", pwd);
				//props.setProperty("ssl","true");
				conn = DriverManager.getConnection(url, props);
				log.info("Postgres Connection created successfully..!");
			}
		}  catch (FileNotFoundException e) {
			log.error("Error while getting Connection :",e);
		}catch (IOException e) {
			log.error("Error while getting Connection :",e);
		}catch (SQLException e) {
			log.error("Error while getting Connection :",e);
		} catch (Exception e) {
			log.error("Error while getting Connection :",e);
		}
		return conn;
	}


}
