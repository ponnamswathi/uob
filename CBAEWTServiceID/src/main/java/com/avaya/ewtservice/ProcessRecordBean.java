package com.avaya.ewtservice;

/**
 * @author sponnam
 * @createdon Dec 19, 2022
 *
 */
public class ProcessRecordBean {		
	
	long id = 0;
	int configID = 0;
	String phoneNumber ="";
	String timeZone = "";
	String uui = "";
	
	public ProcessRecordBean(long uid, int configid, String timezone, String phonenumber, String uui) {
		this.id=uid;
		this.configID=configid;
		this.phoneNumber=phonenumber;
		this.timeZone=timezone;
		this.uui=uui;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public int getConfigID() {
		return configID;
	}

	public void setConfigID(int configID) {
		this.configID = configID;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getTimeZone() {
		return timeZone;
	}

	public void setTimeZone(String timeZone) {
		this.timeZone = timeZone;
	}

	public String getUui() {
		return uui;
	}

	public void setUui(String uui) {
		this.uui = uui;
	}
}
