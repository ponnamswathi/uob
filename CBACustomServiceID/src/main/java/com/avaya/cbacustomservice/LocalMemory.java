/**
 * 
 */
package com.avaya.cbacustomservice;

import java.util.HashMap;

/**
 * @author sponnam
 * @createdon Feb 17, 2023
 *
 */
public class LocalMemory {
	
	public static HashMap<String, ActiveUserBean> ActiveUser = new HashMap<String, ActiveUserBean>();

	public static HashMap<String, String> LastLogin = new HashMap<String, String>();
}
