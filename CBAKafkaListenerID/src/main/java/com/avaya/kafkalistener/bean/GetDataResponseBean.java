package com.avaya.kafkalistener.bean;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

public class GetDataResponseBean {

    private String status;
    private String description;
    private String callbackid;
    private String channeltype;
    private String scheduleddatetime;
    private String ucidofoutboundcall;  
    private String instructionID="";
    private String phonenumber;
    private String configid;
    private String utctime;
    private final SimpleDateFormat utcsdf =  new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
    
    public GetDataResponseBean(String status, String desc, String id, String chantype, String scheduledtime, String ucid, String phoneno, String cid,String instructionID) {
        this.status = status;
        this.description = desc;
        this.callbackid = id;
        this.channeltype = chantype;
        this.scheduleddatetime = scheduledtime;
        this.ucidofoutboundcall = ucid;
        this.phonenumber = phoneno;
        this.configid = cid;
        this.instructionID= instructionID;
        utcsdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        this.utctime = utcsdf.format(new Date());
    }

	public String getInstructionID() {
		return instructionID;
	}

	public void setInstructionID(String instructionID) {
		this.instructionID = instructionID;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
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

	public String getUtctime() {
		return utctime;
	}

	public void setUtctime(String utctime) {
		this.utctime = utctime;
	}

	public String getConfigid() {
		return configid;
	}

	public void setConfigid(String configid) {
		this.configid = configid;
	}

}
