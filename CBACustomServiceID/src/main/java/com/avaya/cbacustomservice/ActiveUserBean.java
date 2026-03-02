/**
 * 
 */
package com.avaya.cbacustomservice;

import java.util.Date;

/**
 * @author sponnam
 * @createdon Feb 17, 2023
 *
 */
public class ActiveUserBean {
	
	/**
	 * 
	 */
	public ActiveUserBean(String uid, Date logindate) {
		this.userid = uid;
		this.logintime=logindate;
	}
	
	private String userid;
	private Date logintime;
	
	public String getUserid() {
		return userid;
	}
	public void setUserid(String userid) {
		this.userid = userid;
	}
	public Date getLogintime() {
		return logintime;
	}
	public void setLogintime(Date logintime) {
		this.logintime = logintime;
	}
	
}
