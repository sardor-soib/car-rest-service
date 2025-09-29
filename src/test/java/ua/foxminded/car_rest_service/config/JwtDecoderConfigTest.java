package ua.foxminded.car_rest_service.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@TestPropertySource(properties = {
        "auth0.jwks-url=https://test-domain/.well-known/jwks.json",
        "proxy.host=localhost",
        "proxy.port=8888"
})
class JwtDecoderConfigTest {

    @Autowired
    private JwtDecoder jwtDecoder;

    @Autowired
    private ProxyProperties proxyProperties;

    @Autowired
    private Auth0Properties auth0Properties;

    @Test
    void propertiesAreBound() {
        assertEquals("localhost", proxyProperties.getHost());
        assertEquals(8888, proxyProperties.getPort());
        assertEquals("https://test-domain/.well-known/jwks.json", auth0Properties.getJwksUrl());
    }

    @Test
    void jwtDecoderBeanCreated() {
        assertNotNull(jwtDecoder, "JwtDecoder bean should be created");
    }
}