/**
 * @author sponnam
 * @createdon 5-Apr-2022
 * @email sponnam@avaya.com
 */

package com.avaya.kafkalistener;

public class SMSTemplateBean {
	
	private String intentName = "";
	private String createTemplate = "";
	private String rescheduleTemplate = "";
	private String noanswer1Template = "";
	private String noanswer2Template = "";
	private String noanswer3Template = "";
	private String terminatedTemplate = "";
	
	public SMSTemplateBean(String intent, String createtmp, String rescheduletmp,String noAnswer1tmp,String noAnswer2tmp,String noAnswer3tmp, String terminatetmp) {
		this.intentName = intent;
		this.createTemplate = createtmp;
		this.rescheduleTemplate = rescheduletmp;
		this.noanswer1Template = noAnswer1tmp;
		this.noanswer2Template = noAnswer2tmp;
		this.noanswer3Template = noAnswer3tmp;
		this.terminatedTemplate = terminatetmp;
		
	}

	public String getIntentName() {
		return intentName;
	}

	public void setIntentName(String intentName) {
		this.intentName = intentName;
	}

	public String getCreateTemplate() {
		return createTemplate;
	}

	public void setCreateTemplate(String createTemplate) {
		this.createTemplate = createTemplate;
	}

	public String getRescheduleTemplate() {
		return rescheduleTemplate;
	}

	public void setRescheduleTemplate(String rescheduleTemplate) {
		this.rescheduleTemplate = rescheduleTemplate;
	}

	public String getTerminatedTemplate() {
		return terminatedTemplate;
	}

	public void setTerminatedTemplate(String terminatedTemplate) {
		this.terminatedTemplate = terminatedTemplate;
	}

	public String getNoanswer1Template() {
		return noanswer1Template;
	}

	public void setNoanswer1Template(String noanswer1Template) {
		this.noanswer1Template = noanswer1Template;
	}

	public String getNoanswer2Template() {
		return noanswer2Template;
	}

	public void setNoanswer2Template(String noanswer2Template) {
		this.noanswer2Template = noanswer2Template;
	}

	public String getNoanswer3Template() {
		return noanswer3Template;
	}

	public void setNoanswer3Template(String noanswer3Template) {
		this.noanswer3Template = noanswer3Template;
	}
	
}
