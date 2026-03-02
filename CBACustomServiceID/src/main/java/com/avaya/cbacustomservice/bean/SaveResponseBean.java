package com.avaya.cbacustomservice.bean;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

public class SaveResponseBean {

    private String status;
    private String time;
    private String description;
    private final SimpleDateFormat utcsdf =  new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
    
    public SaveResponseBean(String status, String desc) {
        this.status = status;
        this.description = desc;
        utcsdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        this.time = utcsdf.format(new Date());
    }


	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getTime() {
		return time;
	}

	public void setTime(String time) {
		this.time = time;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

}
