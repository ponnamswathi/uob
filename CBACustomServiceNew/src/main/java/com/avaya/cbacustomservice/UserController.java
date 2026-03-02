package com.avaya.cbacustomservice;

import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.audit.WriteAudit;
import com.avaya.cbacustomservice.bean.GetDataResponseBean;
import com.avaya.cbacustomservice.bean.LoginResponseBean;
import com.avaya.cbacustomservice.bean.PingBean;
import com.avaya.cbacustomservice.bean.SaveResponseBean;
import com.avaya.cbacustomservice.bean.TimeOutResponseBean;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonObject;


@RestController
@RequestMapping("/avaya")
public class UserController {


	private static final Logger log = LogManager.getLogger(UserController.class);
	ObjectMapper mapper = new ObjectMapper();

	@RequestMapping(value ="/ping", method = RequestMethod.GET, produces = "application/json")
	public String pingtest() {
		log.debug("Ping request received.");
		ObjectMapper mapper = new ObjectMapper();
		String result = "Unable to process request. Please try later";

		try {
			result = mapper.writeValueAsString(new PingBean("success",UUID.randomUUID().toString()));
			log.debug("Ping response :"+result);
		} catch (JsonProcessingException e) {
			log.error("Error on parsing ping response. ",e);
		}
		return result; 
	}


	@CrossOrigin(origins = "*", allowedHeaders = "*")
	@RequestMapping(value ="/sduser/doauth", method = RequestMethod.POST, produces = "application/json")
	public String login(@RequestBody String request) throws IOException {
		String result = "";
		if(request==null || request.isEmpty()) {
			return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","No Post data"));
		}
		JsonObject jsonObject = new com.google.gson.JsonParser().parse(request).getAsJsonObject();
		if(jsonObject.get("user")==null || jsonObject.get("user").getAsString().isEmpty() || 
				jsonObject.get("password")==null || jsonObject.get("password").getAsString().isEmpty()
				|| jsonObject.get("domain")==null || jsonObject.get("domain").getAsString().isEmpty()) {
			return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","Invalid request."));
		}
		if(jsonObject.get("domain").getAsString().equalsIgnoreCase("NTMYPDOM") || 
				jsonObject.get("domain").getAsString().equalsIgnoreCase("NTSGPDOM") ||
				jsonObject.get("domain").getAsString().equalsIgnoreCase("NTTHPDOM") || 
				jsonObject.get("domain").getAsString().equalsIgnoreCase("NTIDPDOM")) {

			try {
				//String locale = jsonObject.get("domain").getAsString();
				log.debug("Login Request received for :"+jsonObject.get("user").getAsString());
				WriteAudit.write("AUDIT : User "+jsonObject.get("user")+" Log in request received..!");
				//Connect to LDAP
				CheckLDAP cl = new CheckLDAP();
				HashMap<String, String> resMap = cl.authenticateUser(jsonObject.get("domain").getAsString()+"\\"+jsonObject.get("user").getAsString(), jsonObject.get("password").getAsString(), jsonObject.get("domain").getAsString());
				if(resMap.get("statuscode").equals("200")) {
					//Authentication success. Validate authorization.
					Connection conn = GetPostgresConnection.getConnection();

					if(conn!= null) {
						Statement stmt = conn.createStatement();
						ResultSet rs;
						log.debug("Querying DB ");
						String query = "select appusers.id, unpack_string(appusers.login, 'jasypt') as login,unpack_string(appusers.location, 'jasypt') as location, role.name as rolename from appusers "
								+ "join role on appusers.role_id=role.id and Upper(unpack_string(appusers.login, 'jasypt'))=Upper('"+jsonObject.get("user").getAsString()+"')";
						log.debug("Query :"+query);
						rs = stmt.executeQuery(query);
						while ( rs.next() ) {
							int id = rs.getInt("id");
							String  login = rs.getString("login");
							String  location = rs.getString("location");
							String  rolename = rs.getString("rolename");
							log.debug("ID :"+id+", login :"+login+", location :"+location+", rolename :"+rolename);
							//rolename.contains("IT-Admin")
							if(rolename.contains("CSA-Admin")) {
								WriteAudit.write("AUDIT : User "+login+" Logged in to User management portal successfully..!");
								//Update in to memory..
								SimpleDateFormat sdf =  new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
								Date loginTime = new Date();
								if( LocalMemory.LastLogin.get(login)!=null) {
									result = mapper.writeValueAsString(new LoginResponseBean("200", "Success", LocalMemory.LastLogin.get(login)));
								}else {
									result = mapper.writeValueAsString(new LoginResponseBean("200", "Success", ""));
								}
								LocalMemory.ActiveUser.put(jsonObject.get("user").getAsString(), new ActiveUserBean(jsonObject.get("user").getAsString(), loginTime));
								LocalMemory.LastLogin.put(jsonObject.get("user").getAsString(), sdf.format(loginTime));//Update new login timestamp
							}else {
								result = mapper.writeValueAsString(new LoginResponseBean("401", "Unauthorized User..!",""));
								WriteAudit.write("AUDIT : User "+login+" Logged in failed for User management portal..!");
							}
						}
					}
					if(result.equals("")) {
						result = mapper.writeValueAsString(new LoginResponseBean("500", "Login failed. Contact Technical Support",""));
						WriteAudit.write("AUDIT : User "+jsonObject.get("user")+" Login/Authorization failed for User management portal..!");
					}
				}else {
					result = mapper.writeValueAsString(new LoginResponseBean(resMap.get("statuscode"), resMap.get("statusdesc"),""));
					WriteAudit.write("AUDIT : User "+jsonObject.get("user")+" Log in failed for User management portal..!");
				}


			} catch (Exception e) {
				log.error("Error on parsing getdata response. ",e);
				result = mapper.writeValueAsString(new GetDataResponseBean("500", e.getMessage(), "", "", "", "", "",""));
			}
			log.debug("LDAP Authenticaiton response :"+result.replace("\\", ""));
			return result.replace("\\", "");
		}else {
			return mapper.writeValueAsString(new LoginResponseBean("failed","Invalid Domain.",""));
		}
	}

	@CrossOrigin(origins = "*", allowedHeaders = "*")
	@RequestMapping(value ="/sduser/listusers", method = RequestMethod.POST, produces = "application/json")
	public String listusers(@RequestBody String request) throws IOException {
		String result = mapper.writeValueAsString(new SaveResponseBean("404", "No data found for given Location."));
		ArrayList<UserDetailBean> users = new ArrayList<UserDetailBean>();
		try {
			log.debug("Listusers request received :"+request);
			if(request==null || request.isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","No Post data"));
			}
			JsonObject jsonObject = new com.google.gson.JsonParser().parse(request).getAsJsonObject();
			if(jsonObject.get("location")==null || jsonObject.get("location").toString().isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","Invalid Location"));
			}
			if(jsonObject.get("currentuser")==null || jsonObject.get("currentuser").toString().isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","Invalid Current user"));
			}
			//Check Active user
			if(!checkActiveUser(jsonObject.get("currentuser").getAsString())) {
				//Session not available or Timeout
				return mapper.writeValueAsString(new TimeOutResponseBean("500", "Session Timeout"));
			}else {
				LocalMemory.ActiveUser.put(jsonObject.get("currentuser").getAsString(), new ActiveUserBean(jsonObject.get("currentuser").getAsString(), new Date()));//Update last activity time
				Connection conn = GetPostgresConnection.getConnection();
				if(conn!= null) {
					Statement stmt = conn.createStatement();
					ResultSet rs;
					log.debug("Querying DB ");
					//Added by Swathi for New CR lastaccessdate and and r.name not like 'Admin' and 
					String query = "select a.id as id, unpack_string(a.firstname,'jasypt') as firstname, unpack_string(a.lastname,'jasypt') as lastname, "
							+ " unpack_string(a.login,'jasypt') as login,unpack_string(a.mobile,'jasypt') as mobile, a.status as status, r.name as role,a.role_id as roleid, a.lastaccessdate as lastaccessdate  from appusers a "
							+ " join role r on a.role_id=r.id and r.name not like 'Admin' and unpack_string(a.location,'jasypt') like '"+jsonObject.get("location").getAsString()+"%'";
					log.debug("Query :"+query);
					rs = stmt.executeQuery(query);	

					log.debug("Query executed..!");
					while ( rs.next() ) {
						int id = rs.getInt("id");
						String  firstname = rs.getString("firstname");
						String  lastname = rs.getString("lastname");
						String  login = rs.getString("login");
						String  role = rs.getString("role");
						String  roleid = rs.getString("roleid");
						String  mobile = rs.getString("mobile");
						int  status = rs.getInt("status");
						//reversed Logic for status Swathi changed
						if(status == 0) {
							status =1; //since front end logic different , make it as enable for disable status in db
						}else if(status == 2) {
							status =2;
						}else {
							status =0;
						}
						//Added by Swathi for New CR
						String  lastlogin = rs.getString("lastaccessdate");
						log.debug("ID :"+id+", firstname :"+firstname+", lastname :"+lastname+", login :"+login+",mobile : "+mobile+", role :"+role+", Status :"+status +", lastlogin:"+lastlogin);
						UserDetailBean udb = new UserDetailBean();
						udb.setId(id);
						udb.setFirstname(firstname);
						udb.setLastname(lastname);
						udb.setMobile(mobile);
						udb.setLogin(login);
						udb.setRole(role);
						udb.setRoleID(roleid);
						udb.setStatus(status);
						udb.setLastLogin(lastlogin);
						users.add(udb);
					}
					log.debug("User :"+mapper.writeValueAsString(users));
					rs.close();
					stmt.close();
				}else {
					//DB connection is null
					result = mapper.writeValueAsString(new SaveResponseBean("500", "Internal Error. Unable to get DB connection."));
				}
				ListUserBean lub = new ListUserBean();
				lub.setStatus("200");
				lub.setDescription("success");
				lub.setUsers(users);
				result = mapper.writeValueAsString(lub);
				WriteAudit.write("AUDIT : List User for user "+jsonObject.get("currentuser")+" provided sucessfully..!");
			}
		} catch (Exception e) {
			log.error("Error on parsing post data response. ",e);
			result = mapper.writeValueAsString(new SaveResponseBean("500", e.getMessage()));
		}
		log.debug("List user Response :"+result.replace("\\", ""));
		return result.replace("\\", "");
	}

	private boolean checkActiveUser(String user) throws JsonProcessingException {
		boolean resp = false;
		log.debug("Inside checkActiveUser : User : "+user);
		log.debug("Inside checkActiveUser : LocalMemory.ActiveUser :"+mapper.writeValueAsString(LocalMemory.ActiveUser));
		log.debug("Inside checkActiveUser : LocalMemory.LastLogin :"+mapper.writeValueAsString(LocalMemory.LastLogin));
		if(LocalMemory.ActiveUser.containsKey(user) ) {
			Calendar fiveMinBefore = Calendar.getInstance();
			fiveMinBefore.add(Calendar.MINUTE, -5);
			log.debug("Login Date : " + LocalMemory.ActiveUser.get(user).getLogintime() +" ---- 5 Min Before :"+fiveMinBefore.getTime());
			if(fiveMinBefore.getTime().compareTo(LocalMemory.ActiveUser.get(user).getLogintime()) < 0) { 
				log.info("User active..!");
				resp=true;
			}else {
				log.info("User inactive..!");
				LocalMemory.ActiveUser.remove(user);
				resp=false;
			}
		}else {
			log.debug("Inside checkActiveUser : LocalMemory.ActiveUser does not have key : "+user);
			resp=false;
		}
		return resp;
	}

	@CrossOrigin(origins = "*", allowedHeaders = "*")
	@RequestMapping(value ="/sduser/listroles", method = RequestMethod.POST, produces = "application/json")
	public String listroles(@RequestBody String request) throws IOException {
		String result = mapper.writeValueAsString(new SaveResponseBean("404", "No data found for given Location."));
		ArrayList<RoleDetailBean> roles = new ArrayList<RoleDetailBean>();
		try {
			log.debug("List roles request received :"+request);
			if(request==null || request.isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","No Post data"));
			}
			JsonObject jsonObject = new com.google.gson.JsonParser().parse(request).getAsJsonObject();
			if(jsonObject.get("location")==null || jsonObject.get("location").toString().isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","Invalid Location"));
			}
			if(jsonObject.get("currentuser")==null || jsonObject.get("currentuser").toString().isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","Invalid Current user"));
			}
			//Check Active user
			if(!checkActiveUser(jsonObject.get("currentuser").getAsString())) {
				//Session not available or Timeout
				return mapper.writeValueAsString(new TimeOutResponseBean("500", "Session Timeout"));
			}else {
				LocalMemory.ActiveUser.put(jsonObject.get("currentuser").getAsString(), new ActiveUserBean(jsonObject.get("currentuser").getAsString(), new Date()));//Update last activity time
				Connection conn = GetPostgresConnection.getConnection();
				if(conn!= null) {
					Statement stmt = conn.createStatement();
					ResultSet rs;
					log.debug("Query DB");
					rs = stmt.executeQuery("select id, name from role where name like '"+jsonObject.get("location").getAsString()+"%'");	

					while ( rs.next() ) {
						int id = rs.getInt("id");
						String  name = rs.getString("name");
						log.debug("ID :"+id+", name :"+name);
						RoleDetailBean udb = new RoleDetailBean();
						udb.setId(String.valueOf(id));
						udb.setName(name);
						roles.add(udb);
					}
					rs.close();
					stmt.close();
				}else {
					//DB connection is null
					result = mapper.writeValueAsString(new SaveResponseBean("500", "Internal Error. Unable to get DB connection."));
				}
				ListRoleBean lub = new ListRoleBean();
				lub.setStatus("200");
				lub.setDescription("success");
				lub.setRoles(roles);
				result = mapper.writeValueAsString(lub);
				WriteAudit.write("AUDIT : List Roles for user "+jsonObject.get("currentuser")+" provided sucessfully..!");
			}
		} catch (Exception e) {
			log.error("Error on parsing post data response. ",e);
			result = mapper.writeValueAsString(new SaveResponseBean("500", e.getMessage()));
		}
		log.debug("List user Response :"+result.replace("\\", ""));
		return result.replace("\\", "");
	}

	@CrossOrigin(origins = "*", allowedHeaders = "*")
	@RequestMapping(value ="/sduser/deleteuser", method = RequestMethod.POST, produces = "application/json")
	public String deleteusers(@RequestBody String request) throws IOException {
		String result = "";
		try {
			log.debug("Delete user request received :"+request);

			if(request==null || request.isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","No Post data"));
			}
			JsonObject jsonObject = new com.google.gson.JsonParser().parse(request).getAsJsonObject();
			if(jsonObject.get("id")==null || jsonObject.get("id").toString().isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","Invalid Location"));
			}
			if(jsonObject.get("currentuser")==null || jsonObject.get("currentuser").toString().isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","Invalid Current user"));
			}
			//Check Active user
			if(!checkActiveUser(jsonObject.get("currentuser").getAsString())) {
				//Session not available or Timeout
				return mapper.writeValueAsString(new TimeOutResponseBean("500", "Session Timeout"));
			}else {
				LocalMemory.ActiveUser.put(jsonObject.get("currentuser").getAsString(), new ActiveUserBean(jsonObject.get("currentuser").getAsString(), new Date()));//Update last activity time
				Connection conn = GetPostgresConnection.getConnection();
				String username = "";
				if(conn!= null) {
					Statement stmt = conn.createStatement();

					Statement stmt1 = conn.createStatement();
					ResultSet rs;
					log.debug("Get login name from id");
					rs = stmt1.executeQuery("select unpack_string(login,'jasypt') as login from appusers where id="+jsonObject.get("id").getAsString());	
					while ( rs.next() ) {
						username = rs.getString("login");
					}
					rs.close();
					stmt1.close();
					WriteAudit.write("AUDIT : Delete user request reveived for "+username+" Current User "+jsonObject.get("currentuser").getAsString());
					if(username.equalsIgnoreCase(jsonObject.get("currentuser").getAsString())) {
						result = mapper.writeValueAsString(new SaveResponseBean("500", "Cannot delete logged in user."));
						WriteAudit.write("AUDIT : Delete user for user "+username+" has been failed. Cannot delete logged in user");
					}else {
						int d = stmt.executeUpdate("delete from appusers where id ='"+jsonObject.get("id").getAsString()+"'");	

						if ( d == 1) {
							log.debug("User "+username+" Record deleted successfully..!");
							result = mapper.writeValueAsString(new SaveResponseBean("200", "Record deleted successfully..!"));
							WriteAudit.write("AUDIT : Delete user for user "+username+" has been deleted successfully by user "+jsonObject.get("currentuser"));
						}else {
							result = mapper.writeValueAsString(new SaveResponseBean("404", "No record found for given id."));
							WriteAudit.write("AUDIT : Delete user for user id "+username+" has been failed, Current user : "+jsonObject.get("currentuser"));
						}
					}
				}else {
					//DB connection is null
					result = mapper.writeValueAsString(new SaveResponseBean("500", "Internal Error. Unable to get DB connection."));
				}
			}
		} catch (Exception e) {
			log.error("Error on parsing post data response. ",e);
			result = mapper.writeValueAsString(new SaveResponseBean("500", e.getMessage()));
		}
		log.debug("Delete user Response :"+result.replace("\\", ""));
		return result.replace("\\", "");
	}

	@CrossOrigin(origins = "*", allowedHeaders = "*")
	@RequestMapping(value ="/sduser/updatepassword", method = RequestMethod.POST, produces = "application/json")
	public String updatepassword(@RequestBody String request) throws IOException {
		String result = "";
		try {
			log.debug("Update password request received :"+request);
			if(request==null || request.isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","No Post data"));
			}
			JsonObject jsonObject = new com.google.gson.JsonParser().parse(request).getAsJsonObject();
			if(jsonObject.get("id")==null || jsonObject.get("id").toString().isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","Invalid User"));
			}
			//Added by Swathi for New CR to accept firstname, lastname and phone
			if(
					(jsonObject.get("newpassword")==null || jsonObject.get("newpassword").toString().isEmpty()) 
					&& (jsonObject.get("firstname")==null || jsonObject.get("firstname").toString().isEmpty())
					&& (jsonObject.get("lastname")==null || jsonObject.get("lastname").toString().isEmpty())
					//&& (jsonObject.get("mobile")==null || jsonObject.get("mobile").toString().isEmpty())
					&& (jsonObject.get("enabled")==null || jsonObject.get("enabled").toString().isEmpty())
			) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","Invalid "));
			}
			String roleId = "";
			if(jsonObject.get("roleid")!=null && !jsonObject.get("roleid").toString().equals("") && jsonObject.has("roleid") && !jsonObject.get("roleid").toString().equals(" "))
			{
				roleId = jsonObject.get("roleid").getAsString().replaceAll("\"", "");
				log.debug("Role id "+roleId);
			}
		
			
			//Check Active user
			if(!checkActiveUser(jsonObject.get("currentuser").getAsString())) {
				//Session not available or Timeout
				return mapper.writeValueAsString(new TimeOutResponseBean("500", "Session Timeout"));
			}else {
				LocalMemory.ActiveUser.put(jsonObject.get("currentuser").getAsString(), new ActiveUserBean(jsonObject.get("currentuser").getAsString(), new Date()));//Update last activity time
				Connection conn = GetPostgresConnection.getConnection();
				String username ="",role_id="";
				if(conn!= null) {
					Statement stmt1 = conn.createStatement();
					ResultSet rs;
					log.debug("Get login name from id");
					rs = stmt1.executeQuery("select unpack_string(login,'jasypt') as login,role_id from appusers where id="+jsonObject.get("id").getAsString());	
					while ( rs.next() ) {
						username = rs.getString("login");
						role_id = rs.getString("role_id");
					}
					rs.close();
					stmt1.close();
					String  name = "" ;
					if(roleId!=null && !roleId.trim().equals("")) {
						Statement stmt2 = conn.createStatement();
						ResultSet rs1;
						log.debug("Query Role DB for location users: "+roleId);
						rs1 = stmt2.executeQuery("select  name from role where id='"+roleId+"'");	
						while ( rs1.next() ) {
							 name = rs1.getString("name");
						}
						rs1.close();
						stmt2.close();
					}
					String auditLog = "AUDIT : Update user details ";					
					Statement stmt = conn.createStatement();
					if(jsonObject.has("enabled") && jsonObject.has("newpassword")){
						int stat = 0;
						if(jsonObject.get("enabled").getAsString().equalsIgnoreCase("true")) {
							stat = 1;
							auditLog =auditLog+" Status : Enabled , ";
						}else {
							stat = 0;
							auditLog =auditLog+" Status : Diabled , ";
						}
						
						int d = 0;
						//pack_string('"+jsonObject.get("firstname").getAsString()+"','jasypt')
						
						String query ="UPDATE APPUSERS SET firstname=pack_string('"+jsonObject.get("firstname").getAsString()+"','jasypt'),lastname=pack_string('"+jsonObject.get("lastname").getAsString()+"','jasypt')";
						if(roleId!=null && !roleId.trim().equals("")) {
							query =query+",role_id='"+roleId+"'";
							auditLog =auditLog+" Role ID : " +name ;
						}
						if(jsonObject.get("mobile")!=null && !jsonObject.get("mobile").toString().equals("") && jsonObject.has("mobile")&& !jsonObject.get("mobile").toString().equals(" ")){
							query =query+",mobile=pack_string('"+jsonObject.get("mobile").getAsString()+"','jasypt')";
							auditLog =auditLog+" Mobile : " +jsonObject.get("mobile").getAsString() ;
						}
						log.debug("partial query :"+query);
						if(jsonObject.get("newpassword").getAsString()!=null && !jsonObject.get("newpassword").getAsString().equals("")) {
							if(name.contains("CSA-Admin")) {
								query=query+", passwordhash=(SELECT DECODE(MD5('AvayaTest123'), 'hex'))";
							}else {
								query=query+", passwordhash=(SELECT DECODE(MD5('"+jsonObject.get("newpassword").getAsString()+"'), 'hex'))";
							}
									// status="+stat+" where id ='"+jsonObject.get("id").getAsString()+"'");
						}	
						//if(name!=null && !name.trim().equals("") && !name.contains("CSA-Admin")) {
							d = stmt.executeUpdate(query+", status="+stat+" where id ='"+jsonObject.get("id").getAsString()+"'");
							if ( d == 1) {
								log.debug("Password updated successfully..!");
								result = mapper.writeValueAsString(new SaveResponseBean("200", "User updated successfully..!"));
								WriteAudit.write(auditLog+" and  password for user name "+username+" was successful.  Current user : "+jsonObject.get("currentuser"));
							}else {
								result = mapper.writeValueAsString(new SaveResponseBean("404", "No record found for given id."));
								WriteAudit.write(auditLog+" and  password failed for user "+username+". Current user : "+jsonObject.get("currentuser"));
							}
						/*}else {
							result = mapper.writeValueAsString(new SaveResponseBean("404", "CSA Admin cant update the Status for another CSA Admin..!"));
						}*/
												
					}
					else if(jsonObject.has("enabled") && !jsonObject.has("newpassword")){
						int stat = 0;
						if(jsonObject.get("enabled").getAsString().equalsIgnoreCase("true")) {
							stat = 1;
							auditLog =auditLog+" Status : Enabled , ";
						}else {
							stat = 0;
							auditLog =auditLog+" Status : Disabled , ";
						}
						//String query ="UPDATE APPUSERS SET firstname=pack_string('"+jsonObject.get("firstname").getAsString()+"','jasypt'),lastname=pack_string('"+jsonObject.get("lastname").getAsString()+"','jasypt'),mobile=pack_string('"+jsonObject.get("mobile").getAsString()+"','jasypt')";
						
						//int d = stmt.executeUpdate(query+",  status="+stat+" where id ='"+jsonObject.get("id").getAsString()+"'");	
						String query ="UPDATE APPUSERS SET firstname=pack_string('"+jsonObject.get("firstname").getAsString()+"','jasypt'),lastname=pack_string('"+jsonObject.get("lastname").getAsString()+"','jasypt')";
						if(roleId!=null && !roleId.trim().equals("")) {
							query =query+",role_id='"+roleId+"'";
							auditLog =auditLog+" Role ID :"+name   ;
						}						
						if(jsonObject.get("mobile")!=null && !jsonObject.get("mobile").toString().equals("") && jsonObject.has("mobile") &&!jsonObject.get("mobile").toString().equals(" ")){
							query =query+",mobile=pack_string('"+jsonObject.get("mobile").getAsString()+"','jasypt')";
							auditLog =auditLog+" Mobile : " +jsonObject.get("mobile").getAsString() ;
						}
						query=query+",  status="+stat+" where id ='"+jsonObject.get("id").getAsString()+"'";
						log.debug(" query :"+query);
						
						int d = 0;
						//if(name!=null && !name.trim().equals("") && !name.contains("CSA-Admin")) {
							d=stmt.executeUpdate(query);	
						
							if ( d == 1) {
								log.debug("Status updated successfully..!");
								result = mapper.writeValueAsString(new SaveResponseBean("200", "Status updated successfully..!"));
								//WriteAudit.write("AUDIT : Update user details ,Status for user id "+jsonObject.get("id").getAsString()+" was successful. Current user : "+jsonObject.get("currentuser"));
								WriteAudit.write(auditLog+",   for user name "+username+" was successful.  Current user : "+jsonObject.get("currentuser"));
							}else {
								result = mapper.writeValueAsString(new SaveResponseBean("404", "No record found for given id."));
								WriteAudit.write(auditLog+" failed for user "+username+". Current user : "+jsonObject.get("currentuser"));
							}
					/*	}else {
							result = mapper.writeValueAsString(new SaveResponseBean("404", "CSA Admin cant update the Status for another CSA Admin..!"));
						}*/
					}
				}else {
					//DB connection is null
					result = mapper.writeValueAsString(new SaveResponseBean("500", "Internal Error. Unable to get DB connection."));
					WriteAudit.write("AUDIT : Update User for user "+username+" was failed. Current user : "+jsonObject.get("currentuser"));
				}
			}
		} catch (Exception e) {
			log.error("Error on parsing post data response. ",e);
			result = mapper.writeValueAsString(new SaveResponseBean("500", e.getMessage()));
		}
		log.debug("Update User Response :"+result.replace("\\", ""));
		return result.replace("\\", "");
	}

	@CrossOrigin(origins = "*", allowedHeaders = "*")
	@RequestMapping(value ="/sduser/createuser", method = RequestMethod.POST, produces = "application/json")
	public String createuser(@RequestBody String request) throws IOException {
		String result = "";
		try {
			log.debug("Create user request received :"+request);
			String auditLog ="AUDIT : New User " ;
			if(request==null || request.isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","No Post data"));
			}
			JsonObject jsonObject = new com.google.gson.JsonParser().parse(request).getAsJsonObject();
			if(jsonObject.get("firstname")==null || jsonObject.get("firstname").toString().isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","Invalid Firstname"));
			}
			if(jsonObject.get("lastname")==null || jsonObject.get("lastname").toString().isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","Invalid Lastname"));
			}
			if(jsonObject.get("login")==null || jsonObject.get("login").toString().isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","Invalid Login"));
			}
			if(jsonObject.get("phone")==null || jsonObject.get("phone").toString().isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","Invalid phone field"));
			}
			if(jsonObject.get("roleid")==null || jsonObject.get("roleid").toString().isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","Invalid role id"));
			}
			if(jsonObject.get("password")==null || jsonObject.get("password").toString().isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","Invalid password field"));
			}
			if(jsonObject.get("location")==null || jsonObject.get("location").toString().isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","Invalid Location"));
			}
			if(jsonObject.get("currentuser")==null || jsonObject.get("currentuser").toString().isEmpty()) {
				return mapper.writeValueAsString(new com.avaya.cbacustomservice.bean.SaveResponseBean("failed","Invalid Current user"));
			}
			//Check Active user
			if(!checkActiveUser(jsonObject.get("currentuser").getAsString())) {
				//Session not available or Timeout
				return mapper.writeValueAsString(new TimeOutResponseBean("500", "Session Timeout"));
			}else {
				LocalMemory.ActiveUser.put(jsonObject.get("currentuser").getAsString(), new ActiveUserBean(jsonObject.get("currentuser").getAsString(), new Date()));//Update last activity time
				Connection conn = GetPostgresConnection.getConnection();
				int nextid = 0, currentid=0;
				String login = "";
				if(conn!= null) {
					//Check if usere already available
					
					
					Statement stmt2 = conn.createStatement();
					ResultSet rs3;
					log.debug("Check if same login exists already in DB");
					rs3 = stmt2.executeQuery("select unpack_string(login,'jasypt') as login from appusers where Upper(unpack_string(login,'jasypt')) = Upper('"+jsonObject.get("login").getAsString()+"');");	
					while ( rs3.next() ) {
						login = rs3.getString("login");
					}
					if(login.equalsIgnoreCase(jsonObject.get("login").getAsString())) {
						result = mapper.writeValueAsString(new SaveResponseBean("500", "Login ID already Exists."));
					}else {
						String  name = "" ;
						if(jsonObject.get("roleid").getAsString()!=null && !jsonObject.get("roleid").getAsString().trim().equals("")) {
							Statement stmt1 = conn.createStatement();
							ResultSet rs1;
							log.debug("Query Role DB for location users: "+jsonObject.get("roleid").getAsString());
							rs1 = stmt1.executeQuery("select  name from role where id='"+jsonObject.get("roleid").getAsString()+"'");	
							while ( rs1.next() ) {
								 name = rs1.getString("name");
							}
							rs1.close();
							stmt1.close();
						}
						Statement stmt1 = conn.createStatement();
						ResultSet rs;
						log.debug("Get last id from DB");
						rs = stmt1.executeQuery("select max(id) as id from appusers;");	

						while ( rs.next() ) {
							nextid = rs.getInt("id") +1;
						}
						log.debug("Get id for current user");
						rs = stmt1.executeQuery("select id from appusers where unpack_string(login,'jasypt') = '"+jsonObject.get("currentuser").getAsString()+"';");	

						while ( rs.next() ) {
							currentid = rs.getInt("id") +1;
						}
						rs.close();
						stmt1.close();

						Statement stmt = conn.createStatement();
						log.info("insert Query :"+"insert into appusers (id,firstname,lastname,login,email,phone,mobile,tries,location,passwordhash,passwordmustchange,status,role_id,"
								+ "neverlockedout) values("+nextid+", pack_string('"+jsonObject.get("firstname").getAsString()+"','jasypt'), pack_string('"+jsonObject.get("lastname").getAsString()+"','jasypt'), "
								+ "pack_string('"+jsonObject.get("login").getAsString()+"','jasypt'),pack_string('"+jsonObject.get("email").getAsString()+"','jasypt'),pack_string('"+jsonObject.get("phone").getAsString()+"','jasypt'),pack_string('"+jsonObject.get("mobile").getAsString()+"','jasypt'),0, "
								+ "pack_string('"+jsonObject.get("location").getAsString()+"','jasypt'), DECODE(MD5('MASKEDXXX'), 'hex'),'f',1,"+jsonObject.get("roleid").getAsString()+",'t')");
						log.debug("Role Selected : "+name + "RoleId : "+jsonObject.get("roleid").getAsString());
						String pass=jsonObject.get("password").getAsString();
						if(name.contains("CSA-Admin")) {
							pass = "AvayaTest123";
						}
						int d = stmt.executeUpdate("insert into appusers (id,firstname,lastname,login,email,phone,mobile,tries,location,passwordhash,passwordmustchange,status,role_id,"
								+ "neverlockedout) values("+nextid+", pack_string('"+jsonObject.get("firstname").getAsString()+"','jasypt'), pack_string('"+jsonObject.get("lastname").getAsString()+"','jasypt'), "
								+ "pack_string('"+jsonObject.get("login").getAsString()+"','jasypt'),pack_string('"+jsonObject.get("email").getAsString()+"','jasypt'),pack_string('"+jsonObject.get("phone").getAsString()+"','jasypt'),pack_string('"+jsonObject.get("mobile").getAsString()+"','jasypt'),0, "
								+ "pack_string('"+jsonObject.get("location").getAsString()+"','jasypt'), DECODE(MD5('"+pass+"'), 'hex'),'f',1,"+jsonObject.get("roleid").getAsString()+",'t')");	
						auditLog =auditLog+" : "+jsonObject.get("login").getAsString()							
								+ " , First Name : "+jsonObject.get("firstname").getAsString()
								+ " ,  Department Name : "+jsonObject.get("lastname").getAsString()
								+ " ,  Email address : "+jsonObject.get("email").getAsString()
								+ " , Phone Number : "+jsonObject.get("phone").getAsString()
								+ " , Mobile : "+jsonObject.get("mobile").getAsString()
								+ " , Location : "+jsonObject.get("location").getAsString()
								+ " , Role ID : "+name;
						if ( d == 1) {
							log.debug("user created successfully..!");
							result = mapper.writeValueAsString(new SaveResponseBean("200", "User created successfully..!"));
							WriteAudit.write(auditLog+"  was successfully Created by Current user :"+jsonObject.get("currentuser"));
						}else {
							result = mapper.writeValueAsString(new SaveResponseBean("500", "Unable to create user"));
							WriteAudit.write(auditLog+ "Creation failed. Current user :"+jsonObject.get("currentuser"));
						}
					}
				}else {
					//DB connection is null
					result = mapper.writeValueAsString(new SaveResponseBean("500", "Internal Error. Unable to get DB connection."));
				}
			}
		} catch (Exception e) {
			log.error("Error on parsing post data response. ",e);
			result = mapper.writeValueAsString(new SaveResponseBean("500", e.getMessage()));
		}
		log.debug("Create user Response :"+result.replace("\\", ""));
		return result.replace("\\", "");
	}
	
	

	
}
