/**
 * @author sponnam
 * @createdon 5-Apr-2022
 * @email sponnam@avaya.com
 */

package com.avaya.kafkalistener.session;

import java.io.Serializable;
import java.util.Date;

import com.avaya.kafkalistener.CBAKafkaConstants;

public class  SessionBean implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private String dateTime;
	private String phoneNumber;
	private Date lastEventTime;
	private String LastEventName="";
	private String cbregId ="";
	
	/*
	 * public SessionBean(String datetime, String phonenumber) { this.dateTime =
	 * datetime; this.phoneNumber = phonenumber; }
	 */
	
	public String getCbregId() {
		return cbregId;
	}

	public void setCbregId(String cbregId) {
		this.cbregId = cbregId;
	}

	public SessionBean(String datetime, String phonenumber,String cbregid,String lastEventName,Date lasteventTime) {
		this.dateTime = datetime;
		this.phoneNumber = phonenumber;
		this.cbregId = cbregid;
		this.LastEventName = lastEventName;
		this.lastEventTime = lasteventTime;
	}
	
	

	public String getDateTime() {
		return dateTime;
	}
	public void setDateTime(String dateTime) {
		this.dateTime = dateTime;
	}
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public Date getLastEventTime() {
		return lastEventTime;
	}

	public void setLastEventTime(Date lastEventTime) {
		this.lastEventTime = lastEventTime;
	}

	public String getLastEventName() {
		return LastEventName;
	}

	public void setLastEventName(String lastEventName) {
		LastEventName = lastEventName;
	}
}
