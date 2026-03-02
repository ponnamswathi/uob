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
	 * availabilityMap Holds configId=true or false for Indonesia.
	 */
	public static HashMap<Integer, String> availabilityMapID = new HashMap<Integer, String>();
	
	/** 
	 * processMap Holds configId=ArrayList of respective Records .
	 */
	public static LinkedHashMap<Integer, ArrayList<ProcessRecordBean>> processMapID = new LinkedHashMap<Integer, ArrayList<ProcessRecordBean>>();
	
}
