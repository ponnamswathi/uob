package com.avaya.ewtservice;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.Instant;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DataWriter {
	private static final Logger log = LogManager.getLogger(EWTController.class);
	public static final String WRITE_UUID= "/opt/AvayaCustom/CBACustomServiceID/Data/InfoUUID.dat";
	public static void writeRecord(String reqId, String data) {
			log.info("Writing uuid map in to file..!");
	        try (BufferedWriter bw = new BufferedWriter(new FileWriter(WRITE_UUID, true))) {
	            long now = Instant.now().toEpochMilli();
	            bw.write(reqId +"|"+now + "|" + data);
	            bw.newLine();
	        } catch (IOException e) {
	            e.printStackTrace();
	        }
	    }
	public static String safeRemove(String input, int start, int end) {
        if (input == null) return null;
        StringBuilder sb = new StringBuilder(input);
        // Only delete if range exists
       // System.out.println(sb.length());
        if (start < sb.length() && end > start) {
            int safeStart = Math.max(0, start);
            int safeEnd = Math.min(end, sb.length());
            sb.replace(safeStart, safeEnd,"    ");
        }
        return sb.toString(); 
    }
	
	/*
	 * public static void main(String[] args) { System.out.println(
	 * safeRemove("Test Rest             317405010191000112345678903  BM             0001B47B8A0001"
	 * ,66,70)); }
	 */
}

