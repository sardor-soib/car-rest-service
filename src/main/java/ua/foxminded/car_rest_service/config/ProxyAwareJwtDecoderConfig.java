package ua.foxminded.car_rest_service.config;

import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpHost;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.web.client.RestTemplate;

@Configuration
@EnableConfigurationProperties({ProxyProperties.class, Auth0Properties.class})
public class ProxyAwareJwtDecoderConfig {
    private static final Logger logger = LoggerFactory.getLogger(ProxyAwareJwtDecoderConfig.class);

    private final ProxyProperties proxyProperties;
    private final Auth0Properties auth0Properties;

    public ProxyAwareJwtDecoderConfig(ProxyProperties proxyProperties, Auth0Properties auth0Properties) {
        this.proxyProperties = proxyProperties;
        this.auth0Properties = auth0Properties;
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        String jwksUrl = auth0Properties.getJwksUrl();
        if (jwksUrl == null || jwksUrl.isEmpty()) {
            throw new IllegalStateException("auth0.jwks-url must be set in application.yml");
        }

        logger.info("Configuring JWT decoder with JWKS URL: {}", jwksUrl);
        logger.info("Proxy configuration: host={}, port={}, configured={}",
                proxyProperties.getHost(), proxyProperties.getPort(), proxyProperties.isConfigured());

        RestTemplate restTemplate;

        if (proxyProperties.isConfigured()) {
            logger.info("Using proxy configuration for JWT decoder");
            BasicCredentialsProvider credsProvider = new BasicCredentialsProvider();
            if (proxyProperties.getUser() != null && proxyProperties.getPass() != null) {
                logger.info("Configuring proxy authentication");
                credsProvider.setCredentials(
                        new AuthScope(proxyProperties.getHost(), proxyProperties.getPort()),
                        new UsernamePasswordCredentials(proxyProperties.getUser(), proxyProperties.getPass().toCharArray())
                );
            }

            HttpHost proxy = new HttpHost(proxyProperties.getHost(), proxyProperties.getPort());
            CloseableHttpClient httpClient = HttpClients.custom()
                    .setProxy(proxy)
                    .setDefaultCredentialsProvider(credsProvider)
                    .build();

            HttpComponentsClientHttpRequestFactory requestFactory =
                    new HttpComponentsClientHttpRequestFactory(httpClient);
            requestFactory.setConnectTimeout(10000); // 10 seconds timeout
            requestFactory.setConnectionRequestTimeout(10000);

            restTemplate = new RestTemplate(requestFactory);
            logger.info("RestTemplate configured with proxy settings");
        } else {
            logger.info("Using default RestTemplate without proxy");
            restTemplate = new RestTemplate();
        }

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwksUrl)
                .restOperations(restTemplate)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefault());
        return decoder;
    }
}
