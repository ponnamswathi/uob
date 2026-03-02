package com.uob;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.avaya.kafkalistener.KafkaConsumer;

public class CustomLogWriter {

	private static final Logger log = LoggerFactory.getLogger(CustomLogWriter.class);
	
	public static void writeInfo(String msg) {
		log.info(msg);
	}
	public static void writeDebug(String msg) {
		log.debug(msg);
	}
}
