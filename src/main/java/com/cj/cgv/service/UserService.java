package com.cj.cgv.service;

import com.cj.cgv.dto.UserDto;
import com.cj.cgv.entity.User;
import com.cj.cgv.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // 값이 비어있는지 검사
    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    public UserDto join(UserDto userDto) {
        if (isEmpty(userDto.getUsername()))
            throw new IllegalArgumentException("아이디를 입력하세요.");

        if (isEmpty(userDto.getPassword()))
            throw new IllegalArgumentException("비밀번호를 입력하세요.");

        if (isEmpty(userDto.getTel()))
            throw new IllegalArgumentException("전화번호를 입력하세요.");

        if (userRepository.existsByUsername(userDto.getUsername()))
            throw new IllegalArgumentException("이미 존재하는 아이디입니다.");

        // 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(userDto.getPassword());

        User user = userDto.toEntity();
        user.setPassword(encodedPassword);
        if (user.getRole() == null || user.getRole().isBlank())
            user.setRole("USER");
        if (user.getTel() == null)
            user.setTel("");

        User savedUser = userRepository.save(user);
        return UserDto.fromEntity(savedUser);
    }

    public UserDto login(String username, String password) {
        return userRepository.findByUsername(username)
                .filter(u -> passwordEncoder.matches(password, u.getPassword()))
                .map(UserDto::fromEntity)
                .orElse(null);
    }

    public Optional<UserDto> getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(UserDto::fromEntity);
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAllByIdDesc().stream()
                .map(UserDto::fromEntity)
                .toList();
    }

    @Transactional
    public void deleteUserById(Long userId) {
        userRepository.deleteById(userId);
    }

    public Map<String, Object> getUserList(String keyword, int page, int pageSize) {
        Page<User> userPage = userRepository.findByKeyword(
                keyword,
                PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "id"))
        );

        List<UserDto> userDtos = userPage.getContent().stream()
                .map(UserDto::fromEntity)
                .toList();

        int totalPage = userPage.getTotalPages();

        return Map.of(
                "users", userDtos,
                "totalPage", totalPage
        );
    }

    public Optional<UserDto> getUserDetail(Long id) {
        return userRepository.findById(id)
                .map(UserDto::fromEntity);
    }

}
