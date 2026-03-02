/**
 * 
 */
package com.avaya.ewtservice;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;

/**
 * @author sponnam
 * @createdon Dec 14, 2022
 *
 */
public class Testing {

	static HashMap<String, String> s = new HashMap<String, String>();

	public static void main(String[] args) {

		try {
			ArrayList<String> testList = new ArrayList<String>();
			ArrayList<String> tempList = new ArrayList<String>();
			for(int j=1;j<=10; j++) {
				testList.add("Sri"+String.valueOf(j));
			}
			System.out.println(testList);
			for(int x=0; (x<7) && x<=testList.size(); x++) {
				System.out.println("Current Record : "+testList.get(x));
				tempList.add(testList.get(x));
			}
			System.out.println("tempList :"+tempList);
			testList.removeAll(tempList);
			System.out.println(tempList);
			System.out.println(testList);
		}catch(Exception ex) {
			System.out.println("Error while triggering Process method : "+ ex.getMessage());
		}

	}



}
