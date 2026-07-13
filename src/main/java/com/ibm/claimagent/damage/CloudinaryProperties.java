package com.ibm.claimagent.damage;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "cloudinary")
public class CloudinaryProperties {

    /** Cloudinary cloud name (e.g. nty0rzhc) */
    private String cloudName;

    /** Cloudinary API key */
    private String apiKey;

    /** Cloudinary API secret — used to sign upload requests */
    private String apiSecret;
}
