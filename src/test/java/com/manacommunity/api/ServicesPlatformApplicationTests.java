package com.manacommunity.api;

import com.manacommunity.servicesplatform.ManaServicesPlatformApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = ManaServicesPlatformApplication.class)
@ActiveProfiles("test")
class ServicesPlatformApplicationTests {

    @Test
    void contextLoads() {
    }

}
