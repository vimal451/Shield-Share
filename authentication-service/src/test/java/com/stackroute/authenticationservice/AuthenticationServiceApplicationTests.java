package com.stackroute.authenticationservice;

import com.stackroute.common.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"eureka.client.enabled=false", "jwt.secret=test-secret-test-secret-test-secret-12"})
@AutoConfigureMockMvc
class AuthenticationServiceApplicationTests {

    @Autowired MockMvc mvc;
    @Autowired JwtUtil jwt;

    @Test
    void validTokenIsAccepted() throws Exception {
        mvc.perform(get("/api/auth/validate").header("Authorization", "Bearer " + jwt.generate("a@b.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true))
                .andExpect(jsonPath("$.subject").value("a@b.com"));
    }

    @Test
    void garbageTokenIsRejected() throws Exception {
        mvc.perform(get("/api/auth/validate").header("Authorization", "Bearer garbage"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void missingHeaderIsRejected() throws Exception {
        mvc.perform(get("/api/auth/validate")).andExpect(status().isUnauthorized());
    }
}
