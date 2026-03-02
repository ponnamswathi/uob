package com.avaya.ewtservice;

/**
 * @author sponnam
 * @createdon Dec 12, 2022
 *
 */

import java.io.IOException;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.avaya.ewtservice.bean.GetStatusBean;
import com.avaya.ewtservice.bean.PingBean;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;


@RestController
@RequestMapping("/avaya")
public class EWTController {

	private static final Logger log = LogManager.getLogger(EWTController.class);
	ObjectMapper mapper = new ObjectMapper();

	@RequestMapping(value ="/ewt/ping", method = RequestMethod.GET, produces = "application/json")
	public String pingtest() {
		log.debug("Ping request received for EWT Service.");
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
	@RequestMapping(value ="/ewt/getavailabilitystatus", method = RequestMethod.GET, produces = "application/json")
	public String getAvailabilityStatus() throws IOException {
		String result = "";
			try {
				result = mapper.writeValueAsString(LocalMemory.availabilityMapID);
			} catch (Exception e) {
				log.error("Error on parsing getStatus response. ",e);
				result = mapper.writeValueAsString(new GetStatusBean("500", e.getMessage(), "", "", "", "", "",""));
			}
			log.debug("Get Current Availability Status response :"+result.replace("\\", ""));
			return result.replace("\\", "");
	}

	@CrossOrigin(origins = "*", allowedHeaders = "*")
	@RequestMapping(value ="/ewt/getprocessstatus", method = RequestMethod.GET, produces = "application/json")
	public String getProcessStatus() throws IOException {
		String result = "";
			try {
				result = mapper.writeValueAsString(LocalMemory.processMapID);
			} catch (Exception e) {
				log.error("Error on parsing getStatus response. ",e);
				result = mapper.writeValueAsString(new GetStatusBean("500", e.getMessage(), "", "", "", "", "",""));
			}
			log.debug("Get Current Processing Status response :"+result.replace("\\", ""));
			return result.replace("\\", "");
	}
	
	}
