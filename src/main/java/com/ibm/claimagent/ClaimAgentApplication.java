package com.ibm.claimagent;

import com.ibm.claimagent.damage.CloudinaryProperties;
import com.ibm.claimagent.damage.IcaProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({CloudinaryProperties.class, IcaProperties.class})
public class ClaimAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClaimAgentApplication.class, args);
    }
}
