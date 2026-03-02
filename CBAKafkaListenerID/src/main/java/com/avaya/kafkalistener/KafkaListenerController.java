/**
 * @author sponnam
 * @createdon 5-Apr-2022
 * @email sponnam@avaya.com
 */

package com.avaya.kafkalistener;

import java.io.IOException;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.avaya.kafkalistener.bean.GetDataResponseBean;
import com.avaya.kafkalistener.bean.PingBean;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;


@RestController
@RequestMapping("/Avaya")
public class KafkaListenerController {

	private static final Logger log = LogManager.getLogger(KafkaListenerController.class);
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


	@RequestMapping(value ="/getsessionmapdata", method = RequestMethod.GET, produces = "application/json")
	public String getsessionmapdata() throws IOException, KeyManagementException, UnrecoverableKeyException, NoSuchAlgorithmException, CertificateException, KeyStoreException {
		String result = null;
		try {
			ObjectMapper mapper = new ObjectMapper();
			result = mapper.writeValueAsString(SessionMap.sessionMap);
		} catch (Exception e) {
			log.error("Error while fetching SessionMap response. ",e);
		}
		return result;
	}
	
	@RequestMapping(value ="/getcbcachedata", method = RequestMethod.GET, produces = "application/json")
	public String getcbcachedata() throws IOException, KeyManagementException, UnrecoverableKeyException, NoSuchAlgorithmException, CertificateException, KeyStoreException {
		String result = null;
		try {
			ObjectMapper mapper = new ObjectMapper();
			result = mapper.writeValueAsString(SessionMap.cbDetails);
			//Swathi changed for HA
			result = result+mapper.writeValueAsString(SessionMap.cbDetails2);
		} catch (Exception e) {
			log.error("Error while fetching cbDetails map. ",e);
		}
		return result;
	}
	//Added on 25-Jul-2022
	@CrossOrigin(origins = "*", allowedHeaders = "*")
	@RequestMapping(value ="/getcalldetail", method = RequestMethod.GET, produces = "application/json")
	public String getdata(@RequestParam(value="ucid", defaultValue="") String ucid) throws IOException {
		String result = "";
		try {
			log.debug("GetcallDetail request receive for Unique id :"+ucid);
			/*if(SessionMap.cbDetails.get(ucid) == null) {
				result = mapper.writeValueAsString(new GetDataResponseBean("404", "Data Not found", "", "", "", "", "",""));
			}else {
				result = mapper.writeValueAsString(new GetDataResponseBean("200", "success",SessionMap.cbDetails.get(ucid).getCallbackid(),SessionMap.cbDetails.get(ucid).getChanneltype(), SessionMap.cbDetails.get(ucid).getScheduleddatetime(), SessionMap.cbDetails.get(ucid).getUcidofoutboundcall(), SessionMap.cbDetails.get(ucid).getPhonenumber(), SessionMap.cbDetails.get(ucid).getConfigid()));  
			}*/
			//Swathi changed for HA
			if(SessionMap.cbDetails.get(ucid) != null) {
				result = mapper.writeValueAsString(new GetDataResponseBean("200", "success",SessionMap.cbDetails.get(ucid).getCallbackid(),SessionMap.cbDetails.get(ucid).getChanneltype(), SessionMap.cbDetails.get(ucid).getScheduleddatetime(), SessionMap.cbDetails.get(ucid).getUcidofoutboundcall(), SessionMap.cbDetails.get(ucid).getPhonenumber(), SessionMap.cbDetails.get(ucid).getConfigid(),SessionMap.cbDetails.get(ucid).getInstructionID()));
			}else if(SessionMap.cbDetails2.get(ucid) != null) {
				result = mapper.writeValueAsString(new GetDataResponseBean("200", "success",SessionMap.cbDetails2.get(ucid).getCallbackid(),SessionMap.cbDetails2.get(ucid).getChanneltype(), SessionMap.cbDetails2.get(ucid).getScheduleddatetime(), SessionMap.cbDetails2.get(ucid).getUcidofoutboundcall(), SessionMap.cbDetails2.get(ucid).getPhonenumber(), SessionMap.cbDetails2.get(ucid).getConfigid(),SessionMap.cbDetails.get(ucid).getInstructionID()));
			}else {
				result = mapper.writeValueAsString(new GetDataResponseBean("404", "Data Not found", "", "", "", "", "","",""));  
			}
			
		}catch (Exception e) {
			log.error("Error on parsing getdata response. ",e);
			result = mapper.writeValueAsString(new GetDataResponseBean("500", e.getMessage(), "", "", "", "", "","",""));
		}
		return result;
	}

}
