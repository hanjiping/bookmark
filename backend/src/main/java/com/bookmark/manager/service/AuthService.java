package com.bookmark.manager.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bookmark.manager.dto.LoginDTO;
import com.bookmark.manager.dto.LoginResponseDTO;
import com.bookmark.manager.dto.RegisterDTO;
import com.bookmark.manager.entity.User;
import com.bookmark.manager.mapper.UserMapper;
import com.bookmark.manager.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    @Resource
    private UserMapper userMapper;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Resource
    private JwtUtil jwtUtil;

    /**
     * 用户注册
     */
    public User register(RegisterDTO registerDTO) {
        // 检查用户名是否已存在
        if (userMapper.existsByUsername(registerDTO.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setEmail(registerDTO.getEmail());
        user.setPhone(registerDTO.getPhone());
        user.setNickname(registerDTO.getNickname() != null ? registerDTO.getNickname() : registerDTO.getUsername());
        user.setRole("USER");
        user.setStatus(1);

        userMapper.insert(user);
        return user;
    }

    /**
     * 用户登录
     */
    public LoginResponseDTO login(LoginDTO loginDTO) {
        log.error("========== 登录请求 ==========");
        log.error("用户名: {}", loginDTO.getUsername());
        log.error("密码长度: {}", loginDTO.getPassword().length());
        log.error("========== 查询用户 ==========");
        
        User user = userMapper.selectByUsername(loginDTO.getUsername());
        if (user == null) {
            log.error("用户不存在: username={}", loginDTO.getUsername());
            throw new RuntimeException("用户名或密码错误");
        }

        log.error("用户信息: id={}, username={}, role={}, status={}", user.getId(), user.getUsername(), user.getRole(), user.getStatus());
        log.error("数据库密码哈希: {}", user.getPassword());
        log.error("数据库密码长度: {}", user.getPassword().length());
        
        // 检查账号状态
        if (user.getStatus() == 0) {
            log.error("账号已被禁用: username={}", loginDTO.getUsername());
            throw new RuntimeException("账号已被禁用，请联系管理员");
        }

        // 验证密码
        log.error("开始验证密码...");
        log.error("输入密码: {}", loginDTO.getPassword());
        log.error("输入密码长度: {}", loginDTO.getPassword().length());
        
        boolean passwordMatches = passwordEncoder.matches(loginDTO.getPassword(), user.getPassword());
        log.error("========== 密码验证结果 ==========");
        log.error("密码验证结果: {}", passwordMatches);
        log.error("输入密码: {}", loginDTO.getPassword());
        log.error("数据库密码哈希: {}", user.getPassword());
        log.error("==================================");
        
        if (!passwordMatches) {
            log.error("密码验证失败: username={}", loginDTO.getUsername());
            throw new RuntimeException("用户名或密码错误");
        }

        // 更新最后登录时间
        user.setLastLoginTime(java.time.LocalDateTime.now());
        userMapper.updateById(user);
        log.error("最后登录时间已更新: username={}", loginDTO.getUsername());

        // 生成Token
        System.out.println("========== 生成Token ==========");
        System.out.println("用户ID: " + user.getId());
        System.out.println("用户名: " + user.getUsername());
        System.out.println("角色: " + user.getRole());
        System.out.println("角色类型: " + (user.getRole() != null ? user.getRole().getClass() : "null"));
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        System.out.println("Token生成成功: " + (token != null && !token.isEmpty()));
        System.out.println("================================");
        log.error("登录成功: username={}, userId={}", user.getUsername(), user.getId());

        return new LoginResponseDTO(
                token,
                user.getUsername(),
                user.getNickname(),
                user.getRole(),
                user.getId()
        );
    }

    /**
     * 获取所有用户（仅管理员）
     */
    public List<User> getAllUsers() {
        return userMapper.selectList(null);
    }

    /**
     * 禁用/启用用户（仅管理员）
     */
    public User updateUserStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        user.setStatus(status);
        userMapper.updateById(user);
        return user;
    }

    /**
     * 删除用户（仅管理员）
     */
    public void deleteUser(Long userId) {
        if (userMapper.selectById(userId) == null) {
            throw new RuntimeException("用户不存在");
        }
        userMapper.deleteById(userId);
    }
}
