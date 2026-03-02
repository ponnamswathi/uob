package com.avaya.ewtservice;

/**
 * @author sponnam
 * @createdon Dec 12, 2022
 *
 */
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.PropertySource;

@SpringBootApplication
@ComponentScan (basePackages = {"com.avaya.ewtservice"})
@PropertySource("file:./application.properties")
public class CBAEWTServiceIDBoot extends SpringBootServletInitializer{

    public static void main(String[] args) {
        SpringApplication.run(CBAEWTServiceIDBoot.class, args);
    }
}
