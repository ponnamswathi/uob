package com.avaya.cbacustomservice;

import java.util.HashMap;
import java.util.Hashtable;

import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class CheckLDAP {
	private static final Logger log = LogManager.getLogger(CheckLDAP.class);

	public HashMap<String, String> authenticateUser(String userId, String password, String domain) throws NamingException {
		HashMap<String, String> response = new HashMap<String, String>();
		response.put("statuscode", "");
		response.put("statusdesc", "");
		
		DirContext ctx = null;
		Hashtable<String, String> env = new Hashtable<String, String>();
		try {
			log.info("Username for LDAP authentication : "+userId);
			log.info("Domain for LDAP authentication : "+domain);
			log.info("config : "+LoadConfig.cbaProp.getProperty("DOMAIN"));
			env.put(Context.INITIAL_CONTEXT_FACTORY,"com.sun.jndi.ldap.LdapCtxFactory");
			if(domain.equalsIgnoreCase("NTMYPDOM")){
				env.put(Context.PROVIDER_URL,"ldap://my.uobnet.com:636");
			}else if(domain.equalsIgnoreCase("NTSGPDOM")){
				env.put(Context.PROVIDER_URL,"ldap://sg.uobnet.com:636");
			}else if(domain.equalsIgnoreCase("NTTHPDOM")){
				env.put(Context.PROVIDER_URL,"ldap://th.uobnet.com:636");
			}else if(domain.equalsIgnoreCase("NTIDPDOM")){//NTIDPDOM
				env.put(Context.PROVIDER_URL,"ldap://id.uobnet.com:636");
			}
//				else if(domain.equalsIgnoreCase("NTTHPDOM")){
//				env.put(Context.PROVIDER_URL,"ldap://10.247.31.71:636");
//			}
				else {
				response.put("statuscode", "failed");
				response.put("statusdesc", "Invalid domain");
				return response;
			}
			env.put("java.naming.ldap.factory.socket", "com.avaya.cbacustomservice.MySSLSocketFactory");   
			env.put(Context.SECURITY_AUTHENTICATION, "simple");

			
			env.put(Context.SECURITY_PRINCIPAL, userId);
			env.put(Context.SECURITY_CREDENTIALS, password);
			ctx = new InitialDirContext(env);
			//The user is authenticated.
			response.put("statuscode", "200");
			response.put("statusdesc", "OK");

		} catch (NamingException e) {
			if(e.getMessage().contains("AcceptSecurityContext error, data 52e")){
				response.put("statuscode", "Failed");
				response.put("statusdesc", "Unknown Username or bad Password");
			}else if(e.getMessage().contains("AcceptSecurityContext error, data 525")){
				response.put("statuscode", "Failed");
				response.put("statusdesc", "User not Exist");
			}else if(e.getMessage().contains("AcceptSecurityContext error, data 525")){
				response.put("statuscode", "Failed");
				response.put("statusdesc", "Invalid Username");
			}else if(e.getMessage().contains("AcceptSecurityContext error, data 531")){
				response.put("statuscode", "Failed");
				response.put("statusdesc", "ERROR_INVALID_WORKSTATION");
			}else if(e.getMessage().contains("AcceptSecurityContext error, data 532")){
				response.put("statuscode", "Failed");
				response.put("statusdesc", "Password Expired");
			}else if(e.getMessage().contains("AcceptSecurityContext error, data 533")){
				response.put("statuscode", "Failed");
				response.put("statusdesc", "Account Currently Disabled");
			}else if(e.getMessage().contains("AcceptSecurityContext error, data 701")){
				response.put("statuscode", "Failed");
				response.put("statusdesc", "Account Expired");
			}else if(e.getMessage().contains("AcceptSecurityContext error, data 773")){
				response.put("statuscode", "Failed");
				response.put("statusdesc", "Password must be changed before logging.");
			}else if(e.getMessage().contains("AcceptSecurityContext error, data 775")){
				response.put("statuscode", "Failed");
				response.put("statusdesc", "Account Locked.");
			}else{
				response.put("statuscode", "Failed");
				response.put("statusdesc", "Authentication Error");
				log.error("LDAP ERROR :", e);
			}
		}finally{
			if(ctx != null)
				ctx.close();
		}
		log.info("LDAP Response :"+response);
		return response;
	}


}