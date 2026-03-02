/**
 * @author 
 * @createdon 5-Apr-2022
 * @email sponnam@avaya.com
 */

package com.avaya.kafkalistener;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;

import org.apache.http.conn.ConnectTimeoutException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UOBNotifier {

	private static final Logger log = LoggerFactory.getLogger(UOBNotifier.class);

	final static long LIMIT = 10000000000L;
	long last = 0;
	int currentNode = 1; 

	public void sendSMS(String templatename,String tophone, String dynamicfield, int lob) throws UnknownHostException{
		if(tophone != null && templatename!= null && !templatename.equals("") && lob!=0) {
			HashMap<String, String> postmap = new HashMap<String, String>();
			StringBuilder response = new StringBuilder();
			try {
				if(currentNode <= 4) {
					String hosturl = LoadConfig.kafkaProp.get("OCMAPI_URL_LOB"+lob+"_Node"+currentNode).toString().trim();
					log.info("Tnotifier SMS Key :"+"OCMAPI_URL_LOB"+lob+"_Node"+currentNode);
					log.info("Tnotifier SMS URL :"+hosturl);
					String rawPayload = "{\"tid\":\"<tid>\",\"user\":\"<user>\",\"channel\":\"sms\",\"recipient\":{\"primary\":\"<smsnumber>\"},"
							+ "\"contenttype\":\"template\",\"content\":{\"template\":{\"templateid\":\"<templateid>\",\"dynamicfields\":{<dynamicfields>}}},"
							+ "\"otherdata\":{\"source\":\"<source>\",\"businessunit\":\"<businessunit>\"},\"onfail\":{\"retry\":{\"count\":\"3\"}},"
							+ "\"sendtime\":\"<sendtime>\"}";

					//Process request payload
					rawPayload = rawPayload.replace("<tid>", String.valueOf(getRandomNumber()));
					rawPayload = rawPayload.replace("<templateid>", templatename);
					rawPayload = rawPayload.replace("<dynamicfields>", dynamicfield);
					rawPayload = rawPayload.replace("<user>", LoadConfig.kafkaProp.get("OCMAPI_USER"+lob).toString().trim());
					rawPayload = rawPayload.replace("<smsnumber>", tophone);
					rawPayload = rawPayload.replace("<source>", LoadConfig.kafkaProp.get("OCMAPI_SOURCE"+lob).toString().trim());
					rawPayload = rawPayload.replace("<businessunit>", LoadConfig.kafkaProp.get("OCMAPI_BUSINESSUNIT"+lob).toString().trim());
					rawPayload = rawPayload.replace("<sendtime>", new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) );
					
					rawPayload = rawPayload.replace(" WIT", " WIB");
					JSONObject j = new JSONObject();
					j.put("data", rawPayload);
					log.debug(" SMS Payload :"+j.toString());
					String httpsURL = hosturl;
					URL myUrl = new URL(httpsURL);
					HttpURLConnection conn = null;
					conn = (HttpURLConnection)myUrl.openConnection();
					//conn.setSSLSocketFactory(getFactory());
					conn.setReadTimeout(Integer.valueOf(LoadConfig.kafkaProp.get("OCMAPI_Timeoutinms").toString().trim()));
					conn.setRequestMethod("POST");
					conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
					conn.setDoInput(true);
					conn.setDoOutput(true);

					OutputStreamWriter out = new OutputStreamWriter(conn.getOutputStream());
					out.write(j.toString());
					out.flush();
					log.info(" RESPONSE code :"+conn.getResponseCode());
					log.info(" RESPONSE message "+conn.getResponseMessage());
					log.debug(" RESPONSEBODY "+ response.toString());
					BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
					String line;
					while ( (line = br.readLine()) != null){
						response.append(line);
					}

					br.close();
					out.close();
					postmap.put("statuscode", String.valueOf(conn.getResponseCode()));
					postmap.put("statusdesc", conn.getResponseMessage());
					postmap.put("RESPONSEBODY", response.toString());
				}else {
					log.warn("Unable to Send SMS. Tried all 4 URL's from config..!");
				}
			} catch (ConnectTimeoutException e) {
				log.error("ConnectTimeoutException :"+ e.getMessage() );
				if(currentNode > 4) {
					postmap.put("statuscode", "70");
					postmap.put("statusdesc", e.getMessage());
				}else {
					currentNode += 1;
					sendSMS(templatename,tophone, dynamicfield, lob);
				}
			} catch (SocketTimeoutException e) {
				log.error("SocketTimeoutException :"+e.getMessage());
				if(currentNode > 4) {
					postmap.put("statuscode", "71");
					postmap.put("statusdesc", e.getMessage());
				}else {
					currentNode += 1;
					sendSMS(templatename,tophone, dynamicfield, lob);
				}
			}catch (Exception e) {
				log.error("Error while forming request or when calling SMS host..!",e);
				if(currentNode > 4) {
					postmap.put("statuscode", "75");
					postmap.put("statusdesc", e.getMessage());
				}else {
					currentNode += 1;
					sendSMS(templatename,tophone, dynamicfield, lob);
				}
			}
			log.info("OCM API Response:"+postmap);
		}else {
			log.warn("Invalid SMS data to form a valid request..!");
		}
	}

	private Long getRandomNumber() {
		long id = System.currentTimeMillis() % LIMIT;
		if ( id <= last ) {
			id = (last + 1) % LIMIT;
		}
		return last = id;
	}

	/*	private SSLSocketFactory getFactory() {
	//Ignore certificate validation
	try{

		 TrustManager[] trustAllCerts = new TrustManager[] { new X509TrustManager() {
	         public java.security.cert.X509Certificate[] getAcceptedIssuers() {
	             return null;
	         }
			@Override
			public void checkClientTrusted(java.security.cert.X509Certificate[] chain, String authType)
					throws java.security.cert.CertificateException {}
			@Override
			public void checkServerTrusted(java.security.cert.X509Certificate[] chain, String authType)
					throws java.security.cert.CertificateException {}
	     } };
		 final SSLContext sc = SSLContext.getInstance("SSL");
	     sc.init(null, trustAllCerts, new java.security.SecureRandom());

		return sc.getSocketFactory();
	}
	catch(Exception ex)
	{
		log.error("Error in getting SSL Factory :"+ex.getMessage());
		return null;
	}
}*/
}