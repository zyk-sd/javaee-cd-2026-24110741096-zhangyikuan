package com.example.gamecompanion.controller;

import com.example.gamecompanion.model.User;
import com.example.gamecompanion.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/**
 * 登录 / 退出控制器。
 */
@Controller
public class AuthController {

    /** 统一失败文案：不区分「账号不存在」与「密码错误」，避免账号枚举 */
    private static final String LOGIN_FAILED = "用户名或密码错误";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    /** 账号不存在时也跑一次 BCrypt 比对，让两条分支耗时接近，避免时序侧信道 */
    private final String timingDummyHash;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.timingDummyHash = passwordEncoder.encode("__timing_dummy__");
    }

    /** 打开登录页；如果已经登录则直接回到首页 */
    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (session.getAttribute("loginUser") != null) {
            return "redirect:/";
        }
        return "login";
    }

    /**
     * 处理登录表单：
     * 1. 根据用户名查询账号；
     * 2. 校验密码与账号状态；
     * 3. 登录成功把用户对象存入 Session（键名 loginUser），跳转首页；
     * 4. 失败则回到登录页并提示错误。
     */
    @PostMapping("/login")
    public String doLogin(@RequestParam("username") String username,
                          @RequestParam("password") String password,
                          HttpSession session,
                          Model model) {
        String name = username == null ? "" : username.trim();
        Optional<User> userOpt = userRepository.findByUsername(name);

        String rawPassword = password == null ? "" : password;

        if (userOpt.isEmpty()) {
            // 故意做一次等价耗时的比对，避免通过响应时间判断账号是否存在
            passwordEncoder.matches(rawPassword, timingDummyHash);
            model.addAttribute("error", LOGIN_FAILED);
            model.addAttribute("username", name);
            return "login";
        }

        User user = userOpt.get();
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            model.addAttribute("error", LOGIN_FAILED);
            model.addAttribute("username", name);
            return "login";
        }
        if (Boolean.FALSE.equals(user.getEnabled())) {
            model.addAttribute("error", "该账号已被禁用，请联系管理员");
            model.addAttribute("username", name);
            return "login";
        }

        session.setAttribute("loginUser", user);
        return "redirect:/";
    }

    /** 退出登录：销毁 Session 并回到登录页 */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
