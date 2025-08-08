package com.cj.cgv.controller;

import com.cj.cgv.dto.UserDto;
import com.cj.cgv.repository.UserRepository;
import com.cj.cgv.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;

    @PostMapping("/join")
    public ResponseEntity<UserDto> join(@Valid @RequestBody UserDto userDto) {
        UserDto savedUser = userService.join(userDto);
        return ResponseEntity.ok(savedUser);
    }
}
