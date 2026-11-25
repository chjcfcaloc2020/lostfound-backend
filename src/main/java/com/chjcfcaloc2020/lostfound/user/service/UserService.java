package com.chjcfcaloc2020.lostfound.user.service;

import com.chjcfcaloc2020.lostfound.user.dto.UserResponse;
import com.chjcfcaloc2020.lostfound.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponse getById(UUID id) {
        return userRepository.findById(id).map(UserResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Không tìm thấy người dùng có id=" + id));
    }
}
