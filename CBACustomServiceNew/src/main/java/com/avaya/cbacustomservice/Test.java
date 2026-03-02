/**
 * 
 */
package com.avaya.cbacustomservice;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.util.Calendar;
import java.util.Date;

import com.dd.edjar.TripleDes;

/**
 * @author sponnam
 * @createdon Oct 13, 2022
 *
 */
public class Test {

	public static void main(String[] args) throws Exception {

		Date loginDate = new Date();

		while(true) {
			Calendar fiveMinBefore = Calendar.getInstance();
			fiveMinBefore.add(Calendar.MINUTE, -1);
			System.out.println("Login Date : " + loginDate +" ---- fiveMinBefore :"+fiveMinBefore.getTime());
			if(fiveMinBefore.getTime().compareTo(loginDate) < 0) { 
				System.out.println("Current date is within 5 mins ");
			}else {
				System.out.println("Current date is > than 5 mins");
			}
			Thread.sleep(2000);
		}
	}

}
