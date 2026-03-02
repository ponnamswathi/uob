package com.avaya.ewtservice;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * @author sponnam
 * @createdon Dec 14, 2022
 *
 */
public class LocalMemory {

	/** 
	 * availabilityMap Holds configId=true or false for Singapore.
	 */
	public static HashMap<Integer, String> availabilityMapSG = new HashMap<Integer, String>();
	
	/** 
	 * availabilityMap Holds configId=true or false for Malaysia.
	 */
	public static HashMap<Integer, String> availabilityMapMY = new HashMap<Integer, String>();
	
	/** 
	 * availabilityMap Holds configId=true or false for Thailand.
	 */
	public static HashMap<Integer, String> availabilityMapTH = new HashMap<Integer, String>();
	
	/** 
	 * processMap Holds configId=ArrayList of respective Records for Singapore.
	 */
	public static LinkedHashMap<Integer, ArrayList<ProcessRecordBean>> processMapSG = new LinkedHashMap<Integer, ArrayList<ProcessRecordBean>>();
	
	/** 
	 * processMap Holds configId=ArrayList of respective Records for Malaysia.
	 */
	public static LinkedHashMap<Integer, ArrayList<ProcessRecordBean>> processMapMY = new LinkedHashMap<Integer, ArrayList<ProcessRecordBean>>();
	
	/** 
	 * processMap Holds configId=ArrayList of respective Records for Thailand.
	 */
	public static LinkedHashMap<Integer, ArrayList<ProcessRecordBean>> processMapTH = new LinkedHashMap<Integer, ArrayList<ProcessRecordBean>>();
	
	/** 
	 * availabilityMap Holds configId=true or false for Indonesia.
	 */
	public static HashMap<Integer, String> availabilityMapID = new HashMap<Integer, String>();
	/** 
	 * processMap Holds configId=ArrayList of respective Records for Indonesia.
	 */
	public static LinkedHashMap<Integer, ArrayList<ProcessRecordBean>> processMapID = new LinkedHashMap<Integer, ArrayList<ProcessRecordBean>>();
	
}
