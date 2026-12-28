package com.hzu.fallguard.controller;

import com.hzu.fallguard.entity.SysUser;
import com.hzu.fallguard.interceptor.AuthInterceptor;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 页面路由：返回 Thymeleaf 视图，并统一注入当前登录用户。
 */
@Controller
public class PageController {

    @ModelAttribute("currentUser")
    public SysUser currentUser(HttpSession session) {
        Object value = session.getAttribute(AuthInterceptor.SESSION_USER);
        return value instanceof SysUser ? (SysUser) value : null;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/monitor")
    public String monitor() {
        return "monitor";
    }

    @GetMapping("/elder")
    public String elder() {
        return "elder";
    }

    @GetMapping("/device")
    public String device() {
        return "device";
    }

    @GetMapping("/event")
    public String event() {
        return "event";
    }

    @GetMapping("/event/{id}")
    public String eventDetail(@PathVariable Long id, Model model) {
        model.addAttribute("eventId", id);
        return "event_detail";
    }

    @GetMapping("/alert")
    public String alert() {
        return "alert";
    }

    @GetMapping("/replay")
    public String replay() {
        return "replay";
    }

    @GetMapping("/stat")
    public String stat() {
        return "stat";
    }

    @GetMapping("/log")
    public String log() {
        return "log";
    }

    @GetMapping("/user")
    public String user() {
        return "user";
    }
}
