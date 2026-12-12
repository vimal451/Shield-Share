package com.stackroute.adminservice;

import com.stackroute.common.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:admin;MODE=MySQL",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "jwt.secret=test-secret-test-secret-test-secret-12"})
@AutoConfigureMockMvc
class AdminServiceApplicationTests {

    @Autowired MockMvc mvc;
    @Autowired JwtUtil jwt;

    @Test
    void anonymousIsRejected() throws Exception {
        mvc.perform(get("/admin/")).andExpect(status().isUnauthorized());
    }

    @Test
    void garbageTokenIsRejected() throws Exception {
        mvc.perform(get("/admin/").header("Authorization", "Bearer nope")).andExpect(status().isUnauthorized());
    }

    @Test
    void validTokenReachesDashboard() throws Exception {
        mvc.perform(get("/admin/").header("Authorization", "Bearer " + jwt.generate("root")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void unfinishedEndpointsAnswer501NotEmpty200() throws Exception {
        mvc.perform(get("/admin/history").header("Authorization", "Bearer " + jwt.generate("root")))
                .andExpect(status().isNotImplemented());
    }
}
