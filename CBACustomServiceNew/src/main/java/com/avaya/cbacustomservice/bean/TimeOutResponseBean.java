package com.avaya.cbacustomservice.bean;

public class TimeOutResponseBean {

    private String status;
    private String description;
    
    public TimeOutResponseBean(String status, String desc) {
        this.status = status;
        this.description = desc;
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

}
