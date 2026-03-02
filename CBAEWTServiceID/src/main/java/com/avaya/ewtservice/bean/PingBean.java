package com.avaya.ewtservice.bean;
/**
 * @author sponnam
 * @createdon Dec 12, 2022
 *
 */
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

public class PingBean {

    private  String pingstatus;
    private  String utctime;
    private  String requestid;
    private final SimpleDateFormat utcsdf =  new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
    
    public PingBean(String status, String uid) {
        this.pingstatus = status;
        this.requestid = uid;
        utcsdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        this.utctime = utcsdf.format(new Date());
    }

	public String getPingstatus() {
		return pingstatus;
	}

	public String getTime() {
		return utctime;
	}

	public String getRequestid() {
		return requestid;
	}


}
