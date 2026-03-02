package com.avaya.cbacustomservice;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Properties;

public class LoadConfig {
	public static Properties cbaProp = new Properties();
	public static String LAST_LOGIN_FILE= null;
	public static Properties getProps() {
	    	FileInputStream inputStream;
	    	
	    	try {
				inputStream = new FileInputStream("./CBACustom.properties");			
				cbaProp.load(inputStream);
				LAST_LOGIN_FILE=LoadConfig.cbaProp.getProperty("LAST_LOGIN_FILE");
			} catch (FileNotFoundException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			return cbaProp;
		}
}
