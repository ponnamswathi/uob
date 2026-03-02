/**
 * 
 */
package com.audit;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * @author sponnam
 * @createdon Nov 17, 2022
 *
 */
public class WriteAudit {
	private static final Logger log = LogManager.getLogger(WriteAudit.class);
	
	public static void write(String logData) {
		log.info(logData);
	}

}
