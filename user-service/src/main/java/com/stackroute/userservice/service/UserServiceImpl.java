package com.stackroute.userservice.service;

import com.stackroute.userservice.exceptions.EmailIdAlreadyExistException;
import com.stackroute.userservice.exceptions.EmailIdNotExistException;
import com.stackroute.userservice.model.User;
import com.stackroute.userservice.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User saveUser(User user) throws EmailIdAlreadyExistException {
        if (userRepository.existsById(user.getEmailId())) {
            throw new EmailIdAlreadyExistException("Invalid Email Id. Email Id Already Exist.");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Override
    public User getUserByEmail(String email) throws EmailIdNotExistException {
        return userRepository.findById(email).orElseThrow(() -> new EmailIdNotExistException("Email Id Not exist"));
    }

    @Override
    public void deleteUserByEmailId(String email) throws EmailIdNotExistException {
        if (!userRepository.existsById(email)) {
            throw new EmailIdNotExistException("Email Id Not exist");
        }
        userRepository.deleteById(email);
    }

    /** The e-mail (primary key) is never changed; a blank password keeps the current one. */
    @Override
    public User updateUserByEmailId(String email, User update) throws EmailIdNotExistException {
        User existing = getUserByEmail(email);
        existing.setLocation(update.getLocation());
        existing.setUserName(update.getUserName());
        existing.setMobileNumber(update.getMobileNumber());
        if (update.getPassword() != null && !update.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(update.getPassword()));
        }
        return userRepository.save(existing);
    }

    @Override
    public boolean changePassword(String email, String currentPassword, String newPassword) throws EmailIdNotExistException {
        User user = getUserByEmail(email);
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            return false;
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return true;
    }

    @Override
    public User validateUser(String email, String rawPassword) {
        return userRepository.findById(email)
                .filter(u -> passwordEncoder.matches(rawPassword, u.getPassword()))
                .orElse(null);
    }
}
