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
public class ListRoleBean {
	public String status;
	public String description;
	ArrayList<RoleDetailBean> roles;
	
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
	public ArrayList<RoleDetailBean> getRoles() {
		return roles;
	}
	public void setRoles(ArrayList<RoleDetailBean> roles) {
		this.roles = roles;
	}
	
}
