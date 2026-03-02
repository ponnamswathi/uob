/**
 * @author sponnam
 * @createdon 5-Apr-2022
 * @email sponnam@avaya.com
 */

package com.avaya.kafkalistener;


import java.lang.reflect.Field;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.avaya.kafkalistener.session.CBDetailBean;
import com.avaya.kafkalistener.session.SessionBean;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.uob.CustomLogWriter;


@Component
public class KafkaConsumer {

	private static final Logger log = LoggerFactory.getLogger(KafkaConsumer.class);


	{
		//Static block to load config once
		LoadConfig.load();
	}

	@KafkaListener(topics = "callback-requests", groupId = "sd-avayaaps-group")
	public void receive(ConsumerRecord<?, ?> consumerRecord) throws JsonProcessingException {
		JSONObject obj = new JSONObject(consumerRecord.value().toString());
		//log.debug("consumerRecord.value() =====> "+consumerRecord.value().toString());
		log.info("Config ID =====>"+obj.get(CBAKafkaConstants.CALLBACK_CONFIGID)+" Event ===>"+obj.getString("eventName").toString());
		switch(obj.getString("eventName").trim()) {
		case CBAKafkaConstants.EVENT_CREATED :{ // Arguments : template ID and scheduledDateTime.
			log.info("Received CREATED event :'{}'", consumerRecord.value().toString());
			CustomLogWriter.writeInfo("Received CALLBACK_REQUEST_CREATED for REQUESTID:"+obj.getLong(CBAKafkaConstants.CALLBACK_REQID));
			if(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID)))!= null && !LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getCreateTemplate().equals("")) {
				//Store the phonenumber and callbackID in to sessionMap
				//SessionMap.sessionMap.put(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).trim(), new SessionBean( new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()), obj.getString("contactNumber").trim()));
				//Store callback details in memory
				//First parse UUI..
				String refKey = "";
				log.debug("Channel Type is : "+obj.getString(CBAKafkaConstants.CHANNELTYPE));
				if(obj.getString(CBAKafkaConstants.CHANNELTYPE).equalsIgnoreCase("web")) {
					String uui = String.valueOf(obj.getString(CBAKafkaConstants.UUI));
					refKey = uui.substring(70, 80);
				}else {
					//if channel type is voice decode from hex and parse
					String uui = unHex(String.valueOf(obj.getString(CBAKafkaConstants.UUI)).trim());
					refKey = uui.substring(70, 80);
				}
				log.debug("RefKey from UUI : "+refKey);
				SessionMap.cbDetails.put(refKey, new CBDetailBean(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)), obj.getString(CBAKafkaConstants.CHANNELTYPE), obj.getString(CBAKafkaConstants.SCHEDULEDTIME), obj.getString(CBAKafkaConstants.UCID), obj.getString("contactNumber").trim(), String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))));
				//Send SMS for callback created
				
				try {
					String reqID = "";
					if(SessionMap.sessionMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).trim())!=null) {
						SessionBean mp = (SessionBean)SessionMap.sessionMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)));
						log.info(" get SessionMap.sessionMap Reqid  :"+mp.getCbregId());
						log.info(" LastEventName :"+mp.getLastEventName());
						if(mp.getLastEventName().equals(CBAKafkaConstants.EVENT_CREATED))
							reqID = mp.getCbregId();
					}
										
				//	log.info("SessionMap.sessionMap value:"+SessionMap.sessionMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID))).toString());
					//log.info("SessionMap.sessionMap.getLastEventName():"+SessionMap.sessionMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).toString()).getLastEventName());
					if(reqID!=null && !reqID.equals("")){
						log.error("SMS ignored since duplicate create event..!", consumerRecord.value().toString());
						CustomLogWriter.writeDebug("Ignored CREATED SMS for REQUESTID:"+obj.getLong(CBAKafkaConstants.CALLBACK_REQID));					
					}else {			
						log.info(" Adding Event Name : "+CBAKafkaConstants.EVENT_CREATED+" : RequestID  in session MAP :"+obj.getLong(CBAKafkaConstants.CALLBACK_REQID) );
						SessionMap.sessionMap.put(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).trim(),new SessionBean( new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()), obj.getString("contactNumber").trim(),String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).trim(),CBAKafkaConstants.EVENT_CREATED,new Date()));
					
						if(obj.getString("callbackType").equalsIgnoreCase("immediate")){
							new UOBNotifier().sendSMS(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getCreateTemplate(), obj.getString("contactNumber").trim(),formatDate(obj.getString("userRequestTime").toString(),obj.getInt("lobID")),obj.getInt("lobID"));
						}else {
							new UOBNotifier().sendSMS(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getCreateTemplate(), obj.getString("contactNumber").trim(),formatDate(obj.getString("scheduledDateTime").toString(),obj.getInt("lobID")),obj.getInt("lobID"));
						}
						CustomLogWriter.writeInfo("Sent CREATED SMS for REQUESTID:"+obj.getLong(CBAKafkaConstants.CALLBACK_REQID));
						/*SessionMap.sessionMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).trim().toString()).setLastEventTime(new Date());
						SessionMap.sessionMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).trim().toString()).setLastEventName(CBAKafkaConstants.EVENT_CREATED);
						log.info("SessionMap.sessionMap value:"+SessionMap.sessionMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID))).toString());
						log.info("SessionMap.sessionMap.getLastEventName():"+SessionMap.sessionMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).toString()).getLastEventName());
						*/
						
					}
				}catch (Exception e) {
					log.error("Error while calling OCM SMS API :", e);
				}
			}
			break;
		}case CBAKafkaConstants.EVENT_RESCHEDULED : {// Arguments : template ID and rescheduledTime.
			log.info("Received CALLBACK_REQUEST_RESCHEDULED event :'{}'", consumerRecord.value().toString());
			CustomLogWriter.writeInfo("Received CALLBACK_REQUEST_RESCHEDULED event for REQUESTID:"+obj.getLong(CBAKafkaConstants.CALLBACK_REQID));
			if(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID)))!= null && !LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getCreateTemplate().equals("")) {
				
				//Send SMS for callback rescheduled
				try {
					if(obj.has("outboundCallDispositionCode") && obj.getString("outboundCallDispositionCode").equalsIgnoreCase("CUSTOMER_DROPPED_CALL")){//Added on Oct-5
						if(obj.getString("numberOfCallbackAttempt").trim().equals("1")) {
							if(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getNoanswer1Template() != null || 
									!LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getNoanswer3Template().isEmpty()) {
								new UOBNotifier().sendSMS(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getNoanswer1Template(),getPhoneNumber(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).toString()),formatDate(obj.getString("nextRetryTime").toString(),obj.getInt("lobID")),obj.getInt("lobID"));
								CustomLogWriter.writeInfo("Sent attempt 1 SMS (rescheduled event-customer dropped) for REQUESTID:"+obj.getLong(CBAKafkaConstants.CALLBACK_REQID));
							}else {
								log.info("SMS not sent since template is empty in config..!");
							}
						}
						if(obj.getString("numberOfCallbackAttempt").trim().equals("2")) {
							if(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getNoanswer2Template() != null || 
									!LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getNoanswer3Template().isEmpty()) {
								new UOBNotifier().sendSMS(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getNoanswer2Template(),getPhoneNumber(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).toString()),formatDate(obj.getString("nextRetryTime").toString(),obj.getInt("lobID")),obj.getInt("lobID"));
								CustomLogWriter.writeInfo("Sent attempt 1 SMS (rescheduled event-customer dropped) for REQUESTID:"+obj.getLong(CBAKafkaConstants.CALLBACK_REQID));
							}else {
								log.info("SMS not sent since template is empty in config..!");
							}
						}
						if(obj.getString("numberOfCallbackAttempt").trim().equals("3")) {
							if(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getNoanswer3Template() != null || 
									!LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getNoanswer3Template().isEmpty()) {
								new UOBNotifier().sendSMS(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getNoanswer3Template(),getPhoneNumber(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).toString()),formatDate(obj.getString("nextRetryTime").toString(),obj.getInt("lobID")),obj.getInt("lobID"));
								CustomLogWriter.writeInfo("Sent attempt 1 SMS (rescheduled event-customer dropped) for REQUESTID:"+obj.getLong(CBAKafkaConstants.CALLBACK_REQID));
							}else {
								log.info("SMS not sent since template is empty in config..!");
							}
						}
					}
					
				}catch (IllegalArgumentException e) {
					log.warn("SMS Number not found in session. Ignoring to send SMS request..!");
				} catch (Exception e) {
					log.error("Error while calling OCM SMS API :", e);
				}
			}
			SessionMap.sessionMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).trim()).setLastEventTime(new Date());
			SessionMap.sessionMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).trim()).setLastEventName(CBAKafkaConstants.EVENT_RESCHEDULED);
			break;
		}case CBAKafkaConstants.EVENT_REQ_RESCHEDULED : {// Arguments : template ID and nextRetryTime. Added this event on 2-Dec. Bhaskar requested
			log.info("Received REQUEST_RESCHEDULED event :'{}'", consumerRecord.value().toString());
			CustomLogWriter.writeInfo("Received REQUEST_RESCHEDULED event for REQUESTID:"+obj.getLong(CBAKafkaConstants.CALLBACK_REQID));
			if(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID)))!= null && !LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getCreateTemplate().equals("")) {
				//Send SMS for callback terminated
				try {
					new UOBNotifier().sendSMS(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getRescheduleTemplate(), getPhoneNumber(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).toString()),formatDate(obj.getString("nextRetryTime").toString(),obj.getInt("lobID")),obj.getInt("lobID"));
					CustomLogWriter.writeInfo("Sent REQUEST_RESCHEDULED SMS for REQUESTID:"+obj.getLong(CBAKafkaConstants.CALLBACK_REQID));
				}catch (IllegalArgumentException e) {
					log.warn("SMS Number not found in session. Ignoring to send SMS request..!");
				} catch (Exception e) {
					log.error("Error while calling OCM SMS API :", e);
				}
			}
			break;
		}case CBAKafkaConstants.EVENT_NO_ANSWER : {
			CustomLogWriter.writeInfo("Received NOANSWER event for REQUESTID:"+obj.getLong(CBAKafkaConstants.CALLBACK_REQID)+"- Attempt:"+obj.getString("numberOfCallbackAttempt").trim());
			log.info("Received NOANSWER event :'{}'", consumerRecord.value().toString());
			switch(obj.getString("numberOfCallbackAttempt").trim()) {
			case "1":{//attempt 1
				if(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID)))!= null && !LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getCreateTemplate().equals("")) {
					try {
						new UOBNotifier().sendSMS(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getNoanswer1Template(),getPhoneNumber(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).toString()),"",obj.getInt("lobID"));
						CustomLogWriter.writeInfo("Sent ATTEMPT 1 SMS for REQUESTID:"+obj.getLong(CBAKafkaConstants.CALLBACK_REQID));
					}catch (IllegalArgumentException e) {
						log.warn("SMS Number not found in session. Ignoring to send SMS request..!");
					} catch (Exception e) {
						log.error("Error while calling OCM SMS API :", e);
					}
				}
				break;
			}case "2":{//attempt 2
				if(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID)))!= null && !LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getCreateTemplate().equals("")) {
					try {
						new UOBNotifier().sendSMS(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getNoanswer2Template(), getPhoneNumber(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).toString()),"",obj.getInt("lobID"));
						CustomLogWriter.writeInfo("Sent ATTEMPT 2 SMS for REQUESTID:"+obj.getLong(CBAKafkaConstants.CALLBACK_REQID));
					}catch (IllegalArgumentException e) {
						log.warn("SMS Number not found in session. Ignoring to send SMS request..!");
					} catch (Exception e) {
						log.error("Error while calling OCM SMS API :", e);
					}
				}
				break;
			}case "3":{//attempt 3
				if(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID)))!= null && !LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getCreateTemplate().equals("")) {
					try {
						new UOBNotifier().sendSMS(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getNoanswer3Template(), getPhoneNumber(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).toString()),"",obj.getInt("lobID"));
						CustomLogWriter.writeInfo("Sent ATTEMPT 3 SMS for REQUESTID:"+obj.getLong(CBAKafkaConstants.CALLBACK_REQID));
					}catch (IllegalArgumentException e) {
						log.warn("SMS Number not found in session. Ignoring to send SMS request..!");
					}catch (Exception e) {
						log.error("Error while calling OCM SMS API :", e);
					}
				}
				break;
			}default:{
				//do nothing
			}
			}
			SessionMap.sessionMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).trim()).setLastEventTime(new Date());
			SessionMap.sessionMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).trim()).setLastEventName(CBAKafkaConstants.EVENT_NO_ANSWER);
			break;
		}case CBAKafkaConstants.EVENT_TERMINATED : {// Arguments : template ID and scheduledDateTime.
			log.info("Received TERMINATED event :'{}'", consumerRecord.value().toString());
			CustomLogWriter.writeInfo("Received TERMINATED event for REQUESTID:"+obj.getLong(CBAKafkaConstants.CALLBACK_REQID));
			if(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID)))!= null && !LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getCreateTemplate().equals("")) {
				//Send SMS for callback terminated
				try {//Added below condition on 31-Aug. Gan
					if(obj.getString("callbackRequestStatusCode").equals("INVALID_DESTINATION") && (obj.getLong("numberOfCallbackAttempt")==1)){
						log.info("SMS sent due to INVALID_DESTINATION ");
						new UOBNotifier().sendSMS(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getNoanswer1Template(), getPhoneNumber(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).toString()),"",obj.getInt("lobID"));
						
						CustomLogWriter.writeInfo("Sent Attempt 1 SMS due to INVALID_DESTINATION for REQUESTID:"+obj.getLong(CBAKafkaConstants.CALLBACK_REQID));
					}else if(obj.getString("callbackRequestStatusCode").equals("INVALID_DESTINATION") && (obj.getLong("numberOfCallbackAttempt")==2)){
						log.info("SMS sent due to INVALID_DESTINATION 2nd time ");
						new UOBNotifier().sendSMS(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getNoanswer2Template(), getPhoneNumber(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).toString()),"",obj.getInt("lobID"));
						
						CustomLogWriter.writeInfo("Sent Attempt 2 SMS due to INVALID_DESTINATION for REQUESTID:"+obj.getLong(CBAKafkaConstants.CALLBACK_REQID));
					}else {
						new UOBNotifier().sendSMS(LoadConfig.SMSConfigMap.get(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_CONFIGID))).getTerminatedTemplate(), getPhoneNumber(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).toString()),formatDate(obj.getString("terminationTime").toString(),obj.getInt("lobID")),obj.getInt("lobID"));
						CustomLogWriter.writeInfo("Sent TERMINATED SMS for REQUESTID:"+obj.getLong(CBAKafkaConstants.CALLBACK_REQID));
						//Remove the object from SessionMap.
						SessionMap.sessionMap.remove(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).trim());
					}
				}catch (IllegalArgumentException e) {
					log.warn("SMS Number not found in session. Ignoring to send SMS request..!");
				} catch (Exception e) {
					log.error("Error while calling OCM SMS API :", e);
				}
			}
			//Remove the object from SessionMap.
			//SessionMap.sessionMap.remove(String.valueOf(obj.getLong(CBAKafkaConstants.CALLBACK_REQID)).trim());
			break;
		}default : {
			//ignore other events for now..!
		}

		}
	}
	public static Map<String, Object> getFieldValueMap(Object bean) {
        Class<?> cls = bean.getClass();
        Map<String, Object> valueMap = new HashMap<String, Object>();
        // Get all fields.
        Field[] fields = cls.getDeclaredFields();

        for (Field field : fields) {
            try {
                field.setAccessible(true);
                Object value = field.get(bean);
                //            if(value == null) {
                //               valueMap.put(field.getName(), "");
                //               continue;
                //            }
                valueMap.put(field.getName(), value);
            } catch (IllegalArgumentException e) {
                e.printStackTrace();
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
        return valueMap;
    }
	private String getPhoneNumber(String callbackid) {
		if(SessionMap.sessionMap.get(callbackid) != null) {
			String pn = SessionMap.sessionMap.get(callbackid).getPhoneNumber();
			if(pn!= null && pn!="") {
				return pn;
			}else {
				log.warn("SMS Number is empty. Cant send SMS. Throwing illegal argument exception forcefully..!");
				throw new IllegalArgumentException();
				//return null;
			}
		}
		log.warn("SMS Number is not found in session. Cant send SMS. Throwing illegal argument exception forcefully..!");
		throw new IllegalArgumentException();
	}

	private String formatDate(String utcDate, int lob) throws ParseException {
		try {
			String country = LoadConfig.kafkaProp.get("OCMAPI_LOB"+lob).toString();
			log.info("Country code :"+country);
			if(utcDate.equals("")) {
				if(country.equalsIgnoreCase("MY")){
					return "\"time\":\""+new SimpleDateFormat("dd MMM HH:mm").format(new Date())+" MYT\"";
				}else if(country.equalsIgnoreCase("SG")) {
					return "\"time\":\""+new SimpleDateFormat("dd MMM HH:mm").format(new Date())+" SGT\"";
				}else if(country.equalsIgnoreCase("TH")) {
					return "\"time\":\""+new SimpleDateFormat("dd MMM HH:mm").format(new Date())+" ICT\"";
				}
			}else {
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS");
				if(country.equalsIgnoreCase("MY")) {
					//	sdf.setTimeZone(TimeZone.getTimeZone("MYT"));
					Date date = sdf.parse(utcDate);
					return "\"time\":\""+new SimpleDateFormat("dd-MMM HH:mm").format(date)+" MYT\"";
				}else if(country.equalsIgnoreCase("SG")) {
					//	sdf.setTimeZone(TimeZone.getTimeZone("SGT"));
					Date date = sdf.parse(utcDate);
					return "\"time\":\""+new SimpleDateFormat("dd-MMM HH:mm").format(date)+" SGT\"";
				}else if(country.equalsIgnoreCase("TH")) {
					//	sdf.setTimeZone(TimeZone.getTimeZone("ICT"));
					Date date = sdf.parse(utcDate);
					return "\"time\":\""+new SimpleDateFormat("dd-MMM HH:mm").format(date)+" ICT\"";
				}

			}
		}catch (Exception e) {
			log.error("Error while format date. Handling default formatting without country code. ",e);
		}
		return utcDate;
	}

	public String unHex(String arg) {        
		String str = "";
		arg = arg.substring(arg.indexOf("C8,")+3);
		for(int i=0;i<arg.length();i+=2)
		{
			String s = arg.substring(i, (i + 2));
			int decimal = Integer.parseInt(s, 16);
			str = str + (char) decimal;
		}       
		return str;
	}
}