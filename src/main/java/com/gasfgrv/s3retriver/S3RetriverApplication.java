package com.gasfgrv.s3retriver;

import com.gasfgrv.s3retriver.infra.properties.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(AppProperties.class)
public class S3RetriverApplication {

    static void main(String[] args) {
        SpringApplication.run(S3RetriverApplication.class, args);
    }

}
