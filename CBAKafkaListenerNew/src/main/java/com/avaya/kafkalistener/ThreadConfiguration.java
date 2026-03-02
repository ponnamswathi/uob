/**
 * @author Swathi P
 * @createdon 5-Apr-2022
 * @email sponnam@avaya.com
 */

package com.avaya.kafkalistener;

import java.util.concurrent.ThreadPoolExecutor;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

@Configuration
@EnableAsync
public class ThreadConfiguration {

	private static final Logger log = LogManager.getLogger(ThreadConfiguration.class);

		@Bean
		public ThreadPoolTaskScheduler taskScheduler() {
			 log.info("<<<<<<<<<<<<<<<<<<< Session cleanup thread Started Successfully >>>>>>>>>>>>>>>>>>>>");
			ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler()
			{
		        private static final long serialVersionUID = -1L;
		        @Override
		        public void destroy() {
		            this.getScheduledThreadPoolExecutor().setExecuteExistingDelayedTasksAfterShutdownPolicy(false);
		            super.destroy();//To kill all threads on application shutdown.
		        }
		    };
			scheduler.setPoolSize(1);
			scheduler.setThreadNamePrefix("SessionCleanupThread-");
			//scheduler.setDaemon(true);
			//log.info("Test == " +LoadConfig.SMSConfigMap.get(CBAKafkaConstants.CALLBACK_CONFIGID));
			 scheduler.setWaitForTasksToCompleteOnShutdown(true);
			    scheduler.setAwaitTerminationSeconds(60);
			    scheduler.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
			return scheduler;
		}
	    
}
