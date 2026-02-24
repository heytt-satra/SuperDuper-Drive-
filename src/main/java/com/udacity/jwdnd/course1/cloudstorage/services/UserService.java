package com.udacity.jwdnd.course1.cloudstorage.services;

import com.udacity.jwdnd.course1.cloudstorage.mapper.UserMapper;
import com.udacity.jwdnd.course1.cloudstorage.model.User;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final HashService hashService;

    public UserService(UserMapper userMapper, HashService hashService) {
        this.userMapper = userMapper;
        this.hashService = hashService;
    }

    public User getUser(String username) {
        return userMapper.getUser(username);
    }

    public Integer getUserId(String username) {
        return userMapper.getUserId(username);
    }

    public boolean isUsernameAvailable(String username) {
        return userMapper.getUser(username) == null;
    }

    public boolean createUser(User signupUser) {
        if (!isUsernameAvailable(signupUser.getUsername())) {
            return false;
        }

        SecureRandom random = new SecureRandom();
        byte[] saltBytes = new byte[16];
        random.nextBytes(saltBytes);
        String encodedSalt = Base64.getEncoder().encodeToString(saltBytes);
        String hashedPassword = hashService.getHashedValue(signupUser.getPassword(), encodedSalt);

        User user = new User();
        user.setUsername(signupUser.getUsername());
        user.setSalt(encodedSalt);
        user.setPassword(hashedPassword);
        user.setFirstName(signupUser.getFirstName());
        user.setLastName(signupUser.getLastName());

        return userMapper.insertUser(user) > 0;
    }
}
