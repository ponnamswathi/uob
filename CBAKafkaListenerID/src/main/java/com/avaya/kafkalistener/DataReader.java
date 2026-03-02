package com.avaya.kafkalistener;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.*;
import java.util.Optional;

public class DataReader {

	public static final String WRITE_UUID= "/opt/AvayaCustom/CBACustomServiceID/Data/InfoUUID.dat";
	private final static Logger log = LoggerFactory.getLogger(DataReader.class);
    // Find a record by reqId and return the whole data string (pb.getId()|pb.getUui)
    public static Optional<String> findDataByReqId(String reqId) {
        try (BufferedReader br = Files.newBufferedReader(Paths.get(WRITE_UUID))) {
            String line;
            while ((line = br.readLine()) != null) {
                // null-safe split with Apache Commons
                String[] parts = StringUtils.splitPreserveAllTokens(line, '|');
                if (parts.length >= 4 && StringUtils.equals(parts[0], reqId)) {
                    // parts[2] = pb.getId(), parts[3] = pb.getUui
                    return Optional.of(parts[2]+"|"+parts[3]+"|"+parts[4]);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

	/*
	 * public static void main(String[] args) { // Optional<String> result =
	 * findDataByReqId("REQ123"); String[] parts =
	 * StringUtils.splitPreserveAllTokens("123|234|456|4578|4444", '|'); if
	 * (parts.length >= 4 && StringUtils.equals(parts[0], "123")) { // parts[2] =
	 * pb.getId(), parts[3] = pb.getUui String[] parts2
	 * =StringUtils.splitPreserveAllTokens(Optional.of(parts[2]+"|"+parts[3]+"|"+
	 * parts[4]).toString(),"|"); System.out.println(parts2[2]); }
	 * 
	 * }
	 */
    
	/*
	 * public static void main(String[] args) { Optional<String> result = Optional.
	 * of("71351|TESTING 2             999999999999999 9292828229                  00014B24470001                |0001"
	 * ); String
	 * uui="Test Rest             317405010191000112345678903  BM                 B47B8A0001"
	 * ; System.out.println(StringUtils.substring(uui,70, 80)); // Safely unwrap the
	 * Optional String raw = result.orElse("");
	 * 
	 * // Split using '|' and preserve empty tokens if any String[] parts =
	 * StringUtils.splitPreserveAllTokens(raw, '|');
	 * 
	 * for (int i = 0; i < parts.length; i++) { System.out.println( i +" = " +
	 * parts[i] ); } }
	 */
}
