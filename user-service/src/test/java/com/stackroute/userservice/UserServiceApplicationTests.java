package com.stackroute.userservice;

import com.stackroute.common.security.JwtUtil;
import com.stackroute.userservice.model.User;
import com.stackroute.userservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:users;MODE=MySQL",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "jwt.secret=test-secret-test-secret-test-secret-12"})
@AutoConfigureMockMvc
class UserServiceApplicationTests {

    @Autowired MockMvc mvc;
    @Autowired JwtUtil jwt;
    @Autowired UserRepository repo;

    private static final String JSON = MediaType.APPLICATION_JSON_VALUE;

    private void register(String email, String pwd) throws Exception {
        mvc.perform(post("/user-service/register").contentType(JSON)
                .content("{\"emailId\":\"" + email + "\",\"password\":\"" + pwd + "\",\"userName\":\"" + email + "\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void registerStoresBcryptHashNotPlaintext() throws Exception {
        register("hash@x.com", "Secret#123");
        User u = repo.findById("hash@x.com").orElseThrow();
        assertNotEquals("Secret#123", u.getPassword());
        assertTrue(u.getPassword().startsWith("$2"));
    }

    @Test
    void duplicateRegistrationIsConflict() throws Exception {
        register("dup@x.com", "pw12345");
        mvc.perform(post("/user-service/register").contentType(JSON)
                .content("{\"emailId\":\"dup@x.com\",\"password\":\"pw12345\"}")).andExpect(status().isConflict());
    }

    @Test
    void invalidEmailAndMissingPasswordAreBadRequest() throws Exception {
        mvc.perform(post("/user-service/register").contentType(JSON)
                .content("{\"emailId\":\"nope\",\"password\":\"pw\"}")).andExpect(status().isBadRequest());
        mvc.perform(post("/user-service/register").contentType(JSON)
                .content("{\"emailId\":\"a@b.com\"}")).andExpect(status().isBadRequest());
    }

    @Test
    void loginReturnsTokenOnlyForCorrectPassword() throws Exception {
        register("login@x.com", "pw12345");
        mvc.perform(post("/user-service/login").contentType(JSON)
                .content("{\"emailId\":\"login@x.com\",\"password\":\"pw12345\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty());
        mvc.perform(post("/user-service/login").contentType(JSON)
                .content("{\"emailId\":\"login@x.com\",\"password\":\"wrong\"}")).andExpect(status().isUnauthorized());
        mvc.perform(post("/user-service/login").contentType(JSON)
                .content("{\"emailId\":\"ghost@x.com\",\"password\":\"x\"}")).andExpect(status().isUnauthorized());
    }

    @Test
    void profileNeedsTokenAndNeverReturnsPassword() throws Exception {
        register("me@x.com", "pw12345");
        mvc.perform(get("/user-service/users/me@x.com")).andExpect(status().isUnauthorized());
        mvc.perform(get("/user-service/users/me@x.com").header("Authorization", "Bearer " + jwt.generate("me@x.com")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.emailId").value("me@x.com"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void cannotReadOrChangeSomeoneElsesAccount() throws Exception {
        register("victim@x.com", "pw12345");
        String attacker = "Bearer " + jwt.generate("attacker@x.com");
        mvc.perform(get("/user-service/users/victim@x.com").header("Authorization", attacker)).andExpect(status().isForbidden());
        mvc.perform(delete("/user-service/users/victim@x.com").header("Authorization", attacker)).andExpect(status().isForbidden());
        assertTrue(repo.existsById("victim@x.com"));
    }

    @Test
    void updateKeepsPasswordWhenBlankAndRehashesWhenGiven() throws Exception {
        register("upd@x.com", "pw12345");
        String hash = repo.findById("upd@x.com").orElseThrow().getPassword();
        String auth = "Bearer " + jwt.generate("upd@x.com");
        mvc.perform(put("/user-service/users/upd@x.com").header("Authorization", auth).contentType(JSON)
                .content("{\"emailId\":\"upd@x.com\",\"userName\":\"new\",\"location\":\"Chennai\"}")).andExpect(status().isOk());
        assertEquals(hash, repo.findById("upd@x.com").orElseThrow().getPassword());
        mvc.perform(put("/user-service/users/upd@x.com").header("Authorization", auth).contentType(JSON)
                .content("{\"emailId\":\"upd@x.com\",\"password\":\"newpw123\"}")).andExpect(status().isOk());
        assertNotEquals(hash, repo.findById("upd@x.com").orElseThrow().getPassword());
    }

    @Test
    void unknownUserIs404() throws Exception {
        mvc.perform(get("/user-service/users/none@x.com").header("Authorization", "Bearer " + jwt.generate("none@x.com")))
                .andExpect(status().isNotFound());
    }

    @Test
    void changePasswordChecksCurrentPasswordOnServer() throws Exception {
        register("pw@x.com", "OldPass#1");
        String auth = "Bearer " + jwt.generate("pw@x.com");
        mvc.perform(put("/user-service/users/pw@x.com/password").header("Authorization", auth).contentType(JSON)
                .content("{\"currentPassword\":\"wrong\",\"newPassword\":\"NewPass#1\"}")).andExpect(status().isForbidden());
        mvc.perform(put("/user-service/users/pw@x.com/password").header("Authorization", auth).contentType(JSON)
                .content("{\"currentPassword\":\"OldPass#1\",\"newPassword\":\"NewPass#1\"}")).andExpect(status().isOk());
        mvc.perform(post("/user-service/login").contentType(JSON)
                .content("{\"emailId\":\"pw@x.com\",\"password\":\"NewPass#1\"}")).andExpect(status().isOk());
        mvc.perform(post("/user-service/login").contentType(JSON)
                .content("{\"emailId\":\"pw@x.com\",\"password\":\"OldPass#1\"}")).andExpect(status().isUnauthorized());
    }
}
