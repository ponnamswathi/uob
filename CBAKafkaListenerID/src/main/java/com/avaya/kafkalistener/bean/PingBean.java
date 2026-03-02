/**
 * @author sponnam
 * @createdon 5-Apr-2022
 * @email sponnam@avaya.com
 */

package com.avaya.kafkalistener.bean;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

public class PingBean {

    private  String pingstatus;
    private  String time;
    private  String requestid;
    private final SimpleDateFormat utcsdf =  new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
    
    public PingBean(String status, String uid) {
        this.pingstatus = status;
        this.requestid = uid;
        utcsdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        this.time = utcsdf.format(new Date());
    }

	public String getPingstatus() {
		return pingstatus;
	}

	public String getTime() {
		return time;
	}

	public String getRequestid() {
		return requestid;
	}


}
