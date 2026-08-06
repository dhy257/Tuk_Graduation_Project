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
public class    AuthController {

    @Autowired
    private UserService userService;

    /**
     * 회원가입 (이메일 중복 체크 + pushToken, timezone 포함)
     * - HEAD: pushToken/timezone 처리
     * - develop: UserResponseDTO 사용, 예외 처리
     */
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> signup(@RequestBody User user) {
        try {
            // userService에 pushToken, timezone까지 전달하는 메서드가 구현돼 있어야 합니다.
            User registeredUser = userService.registerUser(
                    user.getUsername(),
                    user.getEmail(),
                    user.getPassword(),
                    user.getPushToken(),
                    user.getTimezone()
            );

            // 가입 성공 시 DTO로 변환하여 응답
            UserResponseDTO responseDTO = new UserResponseDTO(
                    registeredUser.getUserId(),
                    registeredUser.getUsername(),
                    registeredUser.getEmail(),
                    "✅ 회원가입 성공!"
            );
            return ResponseEntity.ok(responseDTO);

        } catch (RuntimeException e) {
            // 예외 발생 시 메시지 반환
            return ResponseEntity.badRequest().body(
                    new UserResponseDTO(null, null, null, e.getMessage())
            );
        }
    }

    /**
     * 로그인
     * - develop 측 JSON 응답 형식 채택
     * - HEAD에서 세션을 직접 설정했으나, 여기서는 userService.authenticate(...) 내부에서 세션을 설정하거나
     *   반환된 user가 null인지 여부로 로그인 성공/실패를 구분합니다.
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody User user, HttpServletRequest request) {
        User authenticatedUser = userService.authenticate(
                user.getEmail(),
                user.getPassword(),
                request
        );

        // 로그인 실패 시
        if (authenticatedUser == null) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "❌ 이메일 또는 비밀번호가 잘못되었습니다.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
        }

        // 로그인 성공 시
        Map<String, Object> response = new HashMap<>();
        response.put("id", authenticatedUser.getUserId());
        response.put("username", authenticatedUser.getUsername());
        response.put("email", authenticatedUser.getEmail());
        return ResponseEntity.ok(response);
    }

    /**
     * 로그아웃
     * - develop 쪽 방식(UserResponseDTO 반환)과 HEAD 쪽 메시지("로그아웃 성공!")를 합침
     */
    @PostMapping("/logout")
    public ResponseEntity<UserResponseDTO> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false); // 기존 세션 가져오기(없으면 null)

        if (session != null) {
            session.invalidate(); // 세션 무효화
            return ResponseEntity.ok(
                    new UserResponseDTO(null, null, null, "✅ 로그아웃 성공!")
            );
        } else {
            return ResponseEntity.badRequest().body(
                    new UserResponseDTO(null, null, null, "❌ 현재 로그인된 세션이 없습니다.")
            );
        }
    }
}
