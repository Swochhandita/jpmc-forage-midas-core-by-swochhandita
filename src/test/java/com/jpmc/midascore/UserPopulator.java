package com.jpmc.midascore;

import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UserPopulator {
    @Autowired
    private UserRepository userRepository;

    public void populate() {
        if (userRepository.findByName("waldorf") == null) {
            userRepository.save(new UserRecord("waldorf", 1000.0f));
        }
    }

    public UserRepository getUserRepository() {
        return userRepository;
    }
}