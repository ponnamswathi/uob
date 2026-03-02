/**
 * @author sponnam
 * @createdon 5-Apr-2022
 * @email sponnam@avaya.com
 */

package com.avaya.kafkalistener;

public class KafkaListenerConstants {

//	public static final String SESSION_MAP_FILE= "/opt/AvayaCustom/Kafka/Data/KafkaMapper.dat";
//	public static final String CALLBACK_MAP_FILE= "/opt/AvayaCustom/Kafka/Data/CBDetail.dat";
//	public static final String SESSION_MAP_FILE2= "/opt/AvayaCustom/Kafka/Data/KafkaMapper2.dat";
//	public static final String CALLBACK_MAP_FILE2= "/opt/AvayaCustom/Kafka/Data/CBDetail2.dat";
	private static String kafkaPath = LoadConfig.kafkaProp.getProperty("KAFKAMAPPERPATH");
	public static final String SESSION_MAP_FILE= kafkaPath +"KafkaMapper.dat";
	public static final String CALLBACK_MAP_FILE= kafkaPath +"CBDetail.dat";
	public static final String SESSION_MAP_FILE2= kafkaPath +"KafkaMapper2.dat";
	public static final String CALLBACK_MAP_FILE2= kafkaPath +"CBDetail2.dat";
}
