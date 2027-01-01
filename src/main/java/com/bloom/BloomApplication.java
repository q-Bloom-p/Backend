package com.bloom;

import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class BloomApplication {

    public static void main(String[] args) {
        // 서버 환경(UTC 등)과 관계없이 LocalDateTime이 한국 시간으로 기록되도록 고정
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Seoul"));
        SpringApplication.run(BloomApplication.class, args);
    }
}
