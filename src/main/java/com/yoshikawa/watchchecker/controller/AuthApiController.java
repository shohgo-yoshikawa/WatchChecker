
package com.yoshikawa.watchchecker.controller;

import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yoshikawa.watchchecker.domain.Admin;
import com.yoshikawa.watchchecker.mapper.AdminMapper;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthApiController {

    private final AdminMapper adminMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    // ログイン
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Map<String, String> request,
            HttpSession session) {

        String loginId = request.get("loginId");
        String loginPass = request.get("loginPass");

        // 入力チェック
        if (loginId == null || loginId.isBlank()
                || loginPass == null || loginPass.isBlank()) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of("message", "ログインIDとパスワードを入力してください"));
        }

        // ログインIDから管理者情報を取得
        Admin admin = adminMapper.findByLoginId(loginId);

        // パスワードを照合
        if (admin == null
                || admin.getLoginPass() == null
                || !passwordEncoder.matches(loginPass, admin.getLoginPass())) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "ログインIDまたはパスワードが正しくありません"));
        }

        // ログイン状態をセッションに保存
        session.setAttribute("loginAdmin", admin);

        // ログイン成功
        return ResponseEntity.ok(
                Map.of(
                        "id", admin.getId(),
                        "loginId", admin.getLoginId(),
                        "message", "ログインしました"
                )
        );
    }

    // ログイン状態の確認
    @GetMapping("/me")
    public ResponseEntity<?> getLoginUser(HttpSession session) {

        Admin admin = (Admin) session.getAttribute("loginAdmin");

        if (admin == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "ログインしていません"));
        }

        // パスワードは返さず、必要な情報だけ返す
        return ResponseEntity.ok(
                Map.of(
                        "id", admin.getId(),
                        "loginId", admin.getLoginId()
                )
        );
    }

    // ログアウト
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpSession session) {

        // セッションを破棄
        session.invalidate();

        return ResponseEntity.noContent().build();
    }
}
