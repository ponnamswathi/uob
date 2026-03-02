/**
 * 
 */
package com.avaya.cbacustomservice;

import java.util.ArrayList;

import com.avaya.cbacustomservice.UserDetailBean;

/**
 * @author sponnam
 * @createdon Aug 23, 2022
 *
 */
public class ListUserBean {
	public String status;
	public String description;
	ArrayList<UserDetailBean> users;
	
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
	public ArrayList<UserDetailBean> getUsers() {
		return users;
	}
	public void setUsers(ArrayList<UserDetailBean> users) {
		this.users = users;
	}
	
}
