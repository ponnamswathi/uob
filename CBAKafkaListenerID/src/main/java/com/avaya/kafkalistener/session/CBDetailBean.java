/**
 * @author sponnam
 * @createdon 25-Jul-2022
 * @email sponnam@avaya.com
 */

package com.avaya.kafkalistener.session;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

public class CBDetailBean implements Serializable {

	private static final long serialVersionUID = 1L;
	
	
	private Date lastEventTime;
	private String callbackid="";
	private String channeltype="";
	private String scheduleddatetime="";
	private String ucidofoutboundcall="";
	private String instructionID="";
	private String phonenumber;
	private String configid;
	private String utctime;
	private String dateTime;
	
	 private final SimpleDateFormat utcsdf =  new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
	 
	public CBDetailBean(String cbid, String chantype, String scheduledtime, String ucid, String phoneno, String confid,String instructionID) {
		
	        this.callbackid = cbid;
	        this.channeltype = chantype;
	        this.scheduleddatetime = scheduledtime;
	        this.ucidofoutboundcall = ucid;
	        this.phonenumber = phoneno;
	        this.configid = confid;
	        utcsdf.setTimeZone(TimeZone.getTimeZone("UTC"));
	        this.utctime = utcsdf.format(new Date());
	        this.dateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
	        this.instructionID = instructionID;
	}

	
	
	public String getInstructionID() {
		return instructionID;
	}



	public void setInstructionID(String instructionID) {
		this.instructionID = instructionID;
	}



	public Date getLastEventTime() {
		return lastEventTime;
	}

	public void setLastEventTime(Date lastEventTime) {
		this.lastEventTime = lastEventTime;
	}

	public String getCallbackid() {
		return callbackid;
	}

	public void setCallbackid(String callbackid) {
		this.callbackid = callbackid;
	}

	public String getChanneltype() {
		return channeltype;
	}

	public void setChanneltype(String channeltype) {
		this.channeltype = channeltype;
	}

	public String getScheduleddatetime() {
		return scheduleddatetime;
	}

	public void setScheduleddatetime(String scheduleddatetime) {
		this.scheduleddatetime = scheduleddatetime;
	}

	public String getUcidofoutboundcall() {
		return ucidofoutboundcall;
	}

	public void setUcidofoutboundcall(String ucidofoutboundcall) {
		this.ucidofoutboundcall = ucidofoutboundcall;
	}

	public String getPhonenumber() {
		return phonenumber;
	}

	public void setPhonenumber(String phonenumber) {
		this.phonenumber = phonenumber;
	}

	public String getConfigid() {
		return configid;
	}

	public void setConfigid(String configid) {
		this.configid = configid;
	}

	public String getUtctime() {
		return utctime;
	}

	public void setUtctime(String utctime) {
		this.utctime = utctime;
	}

	public String getDateTime() {
		return dateTime;
	}

	public void setDateTime(String dateTime) {
		this.dateTime = dateTime;
	}
	
	
}
