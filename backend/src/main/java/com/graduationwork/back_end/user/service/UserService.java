package com.graduationwork.back_end.user.service;

import com.graduationwork.back_end.user.User;
import com.graduationwork.back_end.user.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    // 회원가입 (이메일 중복 체크 추가)
    public User registerUser(String username, String email, String password) {
        // 이메일 중복 체크
        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("❌ 이미 등록된 이메일입니다.");
        }

        // 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(password);

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(encodedPassword);


        // DB에 저장
        return userRepository.save(user);
    }

    // 로그인 (세션 저장 추가, 비밀번호 오류 메시지 개선)
    public User authenticate(String email, String password, HttpServletRequest request) {
        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isEmpty()) {
            throw new RuntimeException("❌ 이메일을 찾을 수 없습니다.");
        }

        User user = optionalUser.get();

        // 비밀번호 확인
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("❌ 비밀번호가 일치하지 않습니다.");
        }

        // 세션에 사용자 정보 저장 (로그아웃을 위해 필요)
        HttpSession session = request.getSession(true);
        session.setAttribute("user", user);
        System.out.println("✅ [UserService] 사용자 로그인 성공! 세션 저장 완료 (user_id: " + user.getUserId() + ")");

        return user;  // 로그인 성공 시 User 객체 반환
    }

    // 로그아웃 (세션 삭제)
    public void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();  // 세션 무효화
            System.out.println("✅ [UserService] 사용자 로그아웃 완료!");
        }
    }
}
