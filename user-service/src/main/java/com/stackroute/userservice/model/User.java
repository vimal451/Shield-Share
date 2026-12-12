package com.stackroute.userservice.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @Column(name = "email", length = 128)
    @NotBlank
    @Email
    private String emailId;

    /** Stored as a BCrypt hash. Accepted from clients but never serialised back to them. */
    @Column(name = "password", length = 100)
    @NotBlank
    @ToString.Exclude
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @Column(name = "username", length = 128, unique = true)
    private String userName;

    @Column(name = "mobile_number", length = 128)
    private String mobileNumber;

    @Column(name = "location", length = 128)
    private String location;
}
