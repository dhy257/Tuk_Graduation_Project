package com.graduationwork.back_end.auth.controller;

import com.graduationwork.back_end.user.User;
import com.graduationwork.back_end.user.dto.UserResponseDTO;
import com.graduationwork.back_end.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class AuthController {

    @Autowired
    private UserService userService;

    // 회원가입 (이메일 중복 체크 포함)
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> signup(@RequestBody User user) {
        try {
            User registeredUser = userService.registerUser(user.getUsername(), user.getEmail(), user.getPassword());
            // DTO 변환 후 반환
            UserResponseDTO responseDTO = new UserResponseDTO(
                    registeredUser.getUserId(),
                    registeredUser.getUsername(),
                    registeredUser.getEmail(),
                    "✅ 회원가입 성공!"
            );
            return ResponseEntity.ok(responseDTO);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new UserResponseDTO(null, null, null, e.getMessage()));
        }
    }

//    // 로그인
//    @PostMapping("/login")
//    public ResponseEntity<String> login(@RequestBody User user) {
//        userService.authenticate(user.getEmail(), user.getPassword());
//        return ResponseEntity.ok("로그인 성공");
//    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody User user, HttpServletRequest request) {
        User authenticatedUser = userService.authenticate(user.getEmail(), user.getPassword(), request);

        if (authenticatedUser == null) {
            // 로그인 실패 시 JSON 응답 보장
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "❌ 이메일 또는 비밀번호가 잘못되었습니다.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
        }

        // 로그인 성공 시 JSON 응답 반환
        Map<String, Object> response = new HashMap<>();
        response.put("id", authenticatedUser.getUserId());
        response.put("username", authenticatedUser.getUsername());
        response.put("email", authenticatedUser.getEmail());

        return ResponseEntity.ok(response);

    }

    // 로그아웃 (세션 삭제)
    @PostMapping("/logout")
    public ResponseEntity<UserResponseDTO> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
            return ResponseEntity.ok(new UserResponseDTO(null, null, null, "✅ 로그아웃 성공!"));
        } else {
            return ResponseEntity.badRequest().body(new UserResponseDTO(null, null, null, "❌ 현재 로그인된 세션이 없습니다."));
        }
    }
}
