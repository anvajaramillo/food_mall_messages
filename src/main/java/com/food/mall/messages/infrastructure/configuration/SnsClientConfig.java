package com.food.mall.messages.infrastructure.configuration;

import com.food.mall.messages.infrastructure.configuration.properties.AwsProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sns.SnsClient;

@Configuration
@EnableConfigurationProperties(AwsProperties.class)
public class SnsClientConfig {

    // the default chain checks environment variables first, then the named profile
    //destroyMethod = "close" -> close connections to aws calling close method from SnsClient
    @Bean(destroyMethod = "close")
    public SnsClient snsClient(AwsProperties awsProperties) {
        return SnsClient.builder()
                .region(Region.of(awsProperties.region()))
                .credentialsProvider(DefaultCredentialsProvider.builder()
                        .profileName(awsProperties.profile())
                        .build())
                .build();
    }
}
