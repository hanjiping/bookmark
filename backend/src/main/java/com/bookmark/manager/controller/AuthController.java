package com.bookmark.manager.controller;

import com.bookmark.manager.dto.LoginDTO;
import com.bookmark.manager.dto.LoginResponseDTO;
import com.bookmark.manager.dto.RegisterDTO;
import com.bookmark.manager.entity.User;
import com.bookmark.manager.service.AuthService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Resource
    private AuthService authService;

    @PostMapping("/register")
    public User register(@Valid @RequestBody RegisterDTO registerDTO) {
        return authService.register(registerDTO);
    }

    @PostMapping("/login")
    public LoginResponseDTO login(@Valid @RequestBody LoginDTO loginDTO) {
        return authService.login(loginDTO);
    }

    @GetMapping("/users")
    public List<User> getAllUsers(HttpServletRequest request) {
        checkAdmin(request);
        return authService.getAllUsers();
    }

    @PutMapping("/users/{id}/status")
    public User updateUserStatus(@PathVariable Long id, @RequestParam Integer status, HttpServletRequest request) {
        checkAdmin(request);
        return authService.updateUserStatus(id, status);
    }

    @DeleteMapping("/users/{id}")
    public void deleteUser(@PathVariable Long id, HttpServletRequest request) {
        checkAdmin(request);
        authService.deleteUser(id);
    }

    private void checkAdmin(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        System.out.println("========== 权限检查 ==========");
        System.out.println("当前用户角色: " + role);
        System.out.println("是否为ADMIN: " + "ADMIN".equals(role));
        System.out.println("================================");
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("需要管理员权限（当前角色: " + role + "）");
        }
    }
}
