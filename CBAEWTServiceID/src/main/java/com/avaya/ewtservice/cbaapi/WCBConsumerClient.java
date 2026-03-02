package com.avaya.ewtservice.cbaapi;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.net.URL;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.UUID;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.xml.namespace.QName;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.soap.MessageFactory;
import javax.xml.soap.MimeHeaders;
import javax.xml.soap.SOAPBody;
import javax.xml.soap.SOAPConnection;
import javax.xml.soap.SOAPConnectionFactory;
import javax.xml.soap.SOAPElement;
import javax.xml.soap.SOAPEnvelope;
import javax.xml.soap.SOAPException;
import javax.xml.soap.SOAPHeader;
import javax.xml.soap.SOAPMessage;
import javax.xml.soap.SOAPPart;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import com.avaya.encrypt.TripleDes;
import com.avaya.ewtservice.LoadConfig;
/**
 * @author sponnam
 *
 */
public class WCBConsumerClient {
	private final static Logger log = LoggerFactory.getLogger(WCBConsumerClient.class);
	//	static String strError = "";


	private static void loadConfigData() throws IOException {
		log.debug("Property Loaded webServiceURL :" + LoadConfig.ewtProp.getProperty("wcb.url"));
		log.debug("Property Loaded user :" + LoadConfig.ewtProp.getProperty("wcb.username"));
		log.debug("Property Loaded serverURI :" + LoadConfig.ewtProp.getProperty("wcb.serverURI"));
	}

	public static  HashMap<String, String> getWCBResponse(String  methodName,String param1, String param2,String param3,String param4)  {
		HashMap<String, String> getValue = new HashMap<>();
		SOAPMessage soapResponse = null;
		try {
			loadConfigData();
			//webServiceURL = "http://10.133.88.20:8446/webcallback/WebCallback50";
			TrustManager[] trustAllCerts = new TrustManager[] { 
					(TrustManager) new X509TrustManager() {
						public java.security.cert.X509Certificate[] getAcceptedIssuers() { return null; }
						public void checkClientTrusted(X509Certificate[] certs, String authType) { }
						public void checkServerTrusted(X509Certificate[] certs, String authType) { }
					} 
			};           		 

			SSLContext sc = SSLContext.getInstance("SSL");//TLSv1.2
			sc.init(null, trustAllCerts, new java.security.SecureRandom()); 
			SSLSocketFactory sockFact = sc.getSocketFactory();
			// Add ssl context to https connection
			HttpsURLConnection.setDefaultSSLSocketFactory(sockFact);
			// Create all-trusting host name verifier
			HostnameVerifier allHostsValid = new HostnameVerifier() {
				public boolean verify(String hostname, SSLSession session) {
					return true;
				}
			};
			// Install the all-trusting host verifier
			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);

			/* End of the fix*/
			// Create SOAP Connection
			SOAPConnectionFactory sfc = SOAPConnectionFactory.newInstance();
			SOAPConnection soapConnection = sfc.createConnection();	 
			URL obj = new URL(LoadConfig.ewtProp.getProperty("wcb.url"));//"https://10.133.88.20:8446/webcallback/WebCallback50");
			log.debug("Calling Method :" + methodName);
			SOAPMessage msg =  createSOAPRequest(methodName,param1, param2,param3,param4);
			// Send SOAP Message to SOAP Server	       
			try{
				log.debug("Web API call.");
				//soapConnection.call(msg, obj).WRITE_XML_DECLARATION;
				soapResponse = soapConnection.call(msg, obj);
				msg.writeTo(System.out);
				//soapResponse.writeTo(System.out);
				if(soapResponse!=null && !soapResponse.equals("")) {
					log.debug(methodName+" Calling parseResponseXML.");
					String msg1 = printSOAPResponse(soapResponse,methodName);
					log.debug(methodName+" Calling printSOAPResponse." +msg1);
					getValue = parseResponseXML(msg1,methodName);
				}else {
					log.debug("Response : "+soapResponse);
					getValue.put("statuscode","999");
					getValue.put("statusdesc","Connection Failure");
				}
			}catch(Exception ex) {
				//log.debug("Response : "+soapResponse);
				//log.debug("Print Response : "+printSOAPResponse(soapResponse,methodName));
				log.error(" soapResponse Failed ::: ",ex);
				if(ex.getMessage().contains("Bad response: (404null")) {
					getValue.put("statuscode","404");
					getValue.put("statusdesc",ex.getMessage());
				}else if(ex.getMessage().contains("General Error")) {
					getValue.put("statuscode","400");
					getValue.put("statusdesc","Callback Pending");
				}else {
					log.error(" soapResponse Message :"+ex.getMessage());
					getValue.put("statuscode","999");
					getValue.put("statusdesc",ex.getMessage());
				}
			}
			finally{
				if (soapConnection!=null){
					try {
						soapConnection.close();
					} catch (SOAPException e){
						log.error(" soapResponse Failed ::: ",e);
						getValue.put("statuscode","999");
						getValue.put("statusdesc",e.getMessage());
					}
				}
			}

		} catch (Exception e) {
			log.error(" getWCBResponse msg ::: ",e.getMessage());
			log.error(" getWCBResponse Failed ::: ",e);
			if(e.getMessage()!=null && !e.getMessage().equals("")) {
				
				if(e.getMessage().contains("Bad response: (404null")) {
					getValue.put("statuscode","404");
					getValue.put("statusdesc","Pending Callback.");
				}else if(e.getMessage().contains("Bad response: (400null")) {
					getValue.put("statuscode","400");
					getValue.put("statusdesc","Pending Callback.");
				}else {
					log.error(" soapResponse Message :"+e.getMessage());
					getValue.put("statuscode","999");
					getValue.put("statusdesc",e.getMessage());
				}
			}else {
				log.error(" soapResponse Message :"+e.getMessage());
				getValue.put("statuscode","999");
				getValue.put("statusdesc",e.getMessage());
			}
		}
		log.debug("Final Response : "+getValue);
		return getValue;
	}

	private static SOAPMessage createSOAPRequest(String method,String param1, String param2,String param3,String param4)  {
		log.debug(" Calling CreateSOAPRequest ::: ");
		MessageFactory messageFactory;
		SOAPMessage soapMessage = null ;
		try {
			messageFactory = MessageFactory.newInstance();

			soapMessage = messageFactory.createMessage();
			SOAPPart soapPart = soapMessage.getSOAPPart();

			SOAPEnvelope envelope = soapPart.getEnvelope();
			envelope.addNamespaceDeclaration("wsu", "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd");
			envelope.addNamespaceDeclaration( "env", "http://schemas.xmlsoap.org/soap/envelop/" );
			SOAPHeader header = soapMessage.getSOAPHeader();

			SOAPElement security = header.addChildElement("Security", "wsse", "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd");
			security.addNamespaceDeclaration("wsu", "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd");

			//security.addAttribute(new QName("soap:mustUnderstand"), "true");
			SOAPElement usernameToken = security.addChildElement("UsernameToken", "wsse");
			usernameToken.addAttribute(new QName("xmlns:wsu"), "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd");

			usernameToken.addAttribute(QName.valueOf("wsu:Id"), "UsernameToken-"+generateString());

			SOAPElement username = usernameToken.addChildElement("Username", "wsse");
			username.addTextNode(LoadConfig.ewtProp.getProperty("wcb.username"));//"webservices");
			//String loginPassword ="Avaya@456";
			SOAPElement password = usernameToken.addChildElement("Password", "wsse");
			password.setAttribute("Type", "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-username-token-profile-1.0#PasswordText");
			TripleDes td = new TripleDes();
			password.addTextNode(td.decrypt(LoadConfig.ewtProp.getProperty("wcb.password")));
			//String serverURI = "http://webcallback.callback.csi.avaya.com/";//http://schemas.xmlsoap.org/soap/http
			envelope.addNamespaceDeclaration("web", LoadConfig.ewtProp.getProperty("wcb.serverURI"));
			// SOAP Body
			createRequestBody(envelope,method,param1, param2,param3,param4);

			MimeHeaders headers = soapMessage.getMimeHeaders();
			//  headers.addHeader("SOAPAction", serverURI  + "getAvailability");
			headers.addHeader("Content-Type", "application/soap+xml;charset=UTF-8");
			//   headers.addHeader("Authorization", "Basic " + new  String(Base64.encode(loginPassword.getBytes())));
			soapMessage.saveChanges();
			/* Print the request message */        	
			//soapMessage.writeTo(System.out);
			/*try {
				printSOAPResponse(soapMessage,method);
			} catch (Exception e) {
				log.error(" createSoapRequest Failed ::: ",e);
			}
			*/
			//log.debug("Request SOAP Message = "+printSOAPResponse(soapMessage,method));	
		} catch (SOAPException se) {
			log.debug(" Error Failed ::: ",se );
		} /*catch (IOException ie) {
			log.debug(" Error Failed ::: ", ie );
		}*/ catch (Exception e) {
			log.debug(" Error Failed ::: ",e );
		}
		return soapMessage;
	}
	private static void createRequestBody(SOAPEnvelope envelope,String methodName,String param1, String param2,String param3,String param4) {
		log.info(" Calling createRequestBody ::: "+methodName);
		// SOAP Body
		SOAPBody soapBody;
		try {
			soapBody = envelope.getBody();
			if(methodName.equalsIgnoreCase("getAvailability")){
				SOAPElement soapBodyElem = soapBody.addChildElement("getAvailability", "web");		        
				SOAPElement soapBodyElem2 = soapBodyElem.addChildElement("configurationId", "web");
				soapBodyElem2.addTextNode(param1);
				SOAPElement soapBodyElem3 = soapBodyElem.addChildElement("timeZone", "web");
				soapBodyElem3.addTextNode(param2);
			}else if(methodName.equalsIgnoreCase("getExpectedWaitTime")){
				SOAPElement soapBodyElem = soapBody.addChildElement("getExpectedWaitTime", "web");		        
				SOAPElement soapBodyElem2 = soapBodyElem.addChildElement("configurationId", "web");
				soapBodyElem2.addTextNode(param1);
			}else if(methodName.equalsIgnoreCase("createImmediateWebCallbackRequest")){
				SOAPElement soapBodyElem = soapBody.addChildElement("createImmediateWebCallbackRequest", "web");		        
				SOAPElement soapBodyElem2 = soapBodyElem.addChildElement("configurationId", "web");
				soapBodyElem2.addTextNode(param1);
				SOAPElement soapBodyElem3 = soapBodyElem.addChildElement("phoneNumber", "web");
				soapBodyElem3.addTextNode(param2);
				SOAPElement soapBodyElem4 = soapBodyElem.addChildElement("timeZone", "web");
				soapBodyElem4.addTextNode(param3);
				SOAPElement soapBodyElem5 = soapBodyElem.addChildElement("uui", "web");
				soapBodyElem5.addTextNode(param4);
			}

		} catch (SOAPException e) {
			log.error(" createRequestBody Failed ::: ",e);
		}
		log.info(" Calling createRequestBody Ended");
	}
	public static String generateString() {
		String uuid = UUID.randomUUID().toString();
		return uuid.replaceAll("-", "");
	}
	/**
	 * Method used to print the SOAP Response
	 */
	private static String printSOAPResponse(SOAPMessage soapResponse,String method)  {
		String returnResponse = "";
		/*
		 * ByteArrayOutputStream out = new ByteArrayOutputStream();
		 * soapResponse.writeTo(out); String strMsg = new String(out.toByteArray());
		 * System.out.print("\nResponse SOAP Message = "+strMsg);
		 */
		/*
		 * TransformerFactory transformerFactory = TransformerFactory.newInstance();
		 * Transformer transformer = transformerFactory.newTransformer(); Source
		 * sourceContent = soapResponse.getSOAPPart().getContent();
		 * System.out.print("\nResponse SOAP Message = "); StreamResult result = new
		 * StreamResult(System.out); transformer.transform(sourceContent, result);
		 */
		//getValue = printSOAPResponse(soapResponse);
		StreamResult sr = new StreamResult();

		ByteArrayOutputStream out = new ByteArrayOutputStream();
		sr.setOutputStream(out);
		try {
			TransformerFactory transformerFactory = TransformerFactory.newInstance();
			Transformer transformer = transformerFactory.newTransformer();
			Source sourceContent = soapResponse.getSOAPPart().getContent();
			transformer.transform(sourceContent, sr);
			//log.debug(method+ " SOAP Message = "+out.toString()); // Commenting since password printed in request.
			returnResponse = out.toString();

		}catch (TransformerException | SOAPException e) {	        	 
			log.error("= printSOAPResponse  = ",e);
		}    
		return returnResponse;
	}

	private static HashMap<String, String> parseResponseXML(String response,String method){
		log.debug("Host Response : "+response);
		String nodeName = "";
		if(method.equalsIgnoreCase("getAvailability")){
			nodeName = "getAvailabilityResponse";
		}else if(method.equalsIgnoreCase("getExpectedWaitTime")){
			nodeName = "getExpectedWaitTimeResponse";
		}else if(method.equalsIgnoreCase("createImmediateWebCallbackRequest")){
			nodeName = "createImmediateWebCallbackRequestResponse";
		}else {
			nodeName = "Nomap";
		}
		log.debug("Response nodeName = "+nodeName);
		HashMap<String, String> responsemap = new HashMap<>();
		DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
		DocumentBuilder dBuilder;
		try {
			dBuilder = dbFactory.newDocumentBuilder();

			InputSource is = new InputSource();
			is.setCharacterStream(new StringReader(response));
			Document doc = dBuilder.parse(is);
			//optional, but recommended
			doc.getDocumentElement().normalize();
			//getAvailabilityResponse				
			NodeList nList = doc.getElementsByTagName("ns1:"+nodeName);
			log.debug("\n---Root getLength()----- "+nList.getLength());
			responsemap.put("statuscode","999");
			responsemap.put("statusdesc","No Data");
			if(nList.getLength()>0){
				NodeList nodes1 = doc.getElementsByTagName("ns1:"+nodeName);
				Node nNode = nodes1.item(0);
				log.debug("\n  Current Element :" + nNode.getNodeName());
				if (nNode.getNodeType() == Node.ELEMENT_NODE) {
					Element eElement = (Element) nNode;
					if(nodeName.equalsIgnoreCase("getAvailabilityResponse")) {						
						log.debug("\n  callbackConfigId :" + eElement.getElementsByTagName("ns2:callbackConfigId").item(0).getTextContent());
						log.debug("\n  immediateEnabled :" + eElement.getElementsByTagName("ns2:immediateEnabled").item(0).getTextContent());
						log.debug("\n  scheduledEnabled :" + eElement.getElementsByTagName("ns2:scheduledEnabled").item(0).getTextContent());
						responsemap.put("callbackConfig", eElement.getElementsByTagName("ns2:callbackConfigId").item(0).getTextContent());
						responsemap.put("immediate", eElement.getElementsByTagName("ns2:immediateEnabled").item(0).getTextContent());
						responsemap.put("scheduled", eElement.getElementsByTagName("ns2:scheduledEnabled").item(0).getTextContent());						
					}else if(nodeName.equalsIgnoreCase("getExpectedWaitTimeResponse")) {
						log.debug("\n  return :" + eElement.getElementsByTagName("ns1:return").item(0).getTextContent());
						responsemap.put("EWTValue", eElement.getElementsByTagName("ns1:return").item(0).getTextContent());
					}else if(method.equalsIgnoreCase("createImmediateWebCallbackRequest")){
						log.debug("\n  nodeIP :" + eElement.getElementsByTagName("ns2:nodeIP").item(0).getTextContent());
						log.debug("\n  requestId  :" + eElement.getElementsByTagName("ns2:requestId").item(0).getTextContent());						
						responsemap.put("nodeIP", eElement.getElementsByTagName("ns2:nodeIP").item(0).getTextContent());
						responsemap.put("requestId", eElement.getElementsByTagName("ns2:requestId").item(0).getTextContent());						
					}else {
						responsemap.put("statuscode","999");
						responsemap.put("statusdesc","Error:Wrong Mapping");
					}
					responsemap.put("statuscode","200");
					responsemap.put("statusdesc","OK");
				}
			}else {
				NodeList nList1 = doc.getElementsByTagName("ns1:NoAvailabilityFound");
				if(nList1.getLength()>0){
					log.debug("\n---Slot Not Available----- "+nList1.getLength());
					responsemap.put("statuscode","998");
					responsemap.put("statusdesc","Slot Not Available");
				}
			}
		}  catch (SAXException e) {
			log.error("SAXException :",e);
			responsemap.put("statuscode","999");
			responsemap.put("statusdesc",e.getMessage());
		} catch (IOException e) {
			log.error("IOException :",e);	
			responsemap.put("statuscode","999");
			responsemap.put("statusdesc",e.getMessage());
		}catch (ParserConfigurationException e) {
			log.error("ParserConfigurationException :",e);	
			responsemap.put("statuscode","999");
			responsemap.put("statusdesc",e.getMessage());
		}catch (Exception e) {
			log.error("Parse XML Exception :",e);	
			responsemap.put("statuscode","999");
			responsemap.put("statusdesc",e.getMessage());
		}
		return responsemap;
	}
}
