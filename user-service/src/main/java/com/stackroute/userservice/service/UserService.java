package com.stackroute.userservice.service;

import com.stackroute.userservice.exceptions.EmailIdAlreadyExistException;
import com.stackroute.userservice.exceptions.EmailIdNotExistException;
import com.stackroute.userservice.model.User;

public interface UserService {
    User saveUser(User user) throws EmailIdAlreadyExistException;

    User getUserByEmail(String email) throws EmailIdNotExistException;

    void deleteUserByEmailId(String email) throws EmailIdNotExistException;

    User updateUserByEmailId(String email, User update) throws EmailIdNotExistException;

    /** @return false if the current password is wrong */
    boolean changePassword(String email, String currentPassword, String newPassword) throws EmailIdNotExistException;

    /** @return the user if the credentials are correct, otherwise null */
    User validateUser(String email, String rawPassword);
}
