package com.hzu.fallguard.controller;

import com.hzu.fallguard.aspect.OperLog;
import com.hzu.fallguard.dto.LoginForm;
import com.hzu.fallguard.dto.Result;
import com.hzu.fallguard.entity.SysUser;
import com.hzu.fallguard.interceptor.AuthInterceptor;
import com.hzu.fallguard.service.RedisService;
import com.hzu.fallguard.service.SysUserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 认证接口：图形验证码、登录、登出与当前用户查询。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final int CAPTCHA_TTL_SECONDS = 120;
    private static final String CAPTCHA_CHARS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private RedisService redisService;

    @GetMapping("/captcha")
    public Result<Map<String, String>> captcha() throws IOException {
        String key = UUID.randomUUID().toString().replace("-", "");
        String text = randomText(4);
        redisService.set(RedisService.KEY_CAPTCHA + key, text, Duration.ofSeconds(CAPTCHA_TTL_SECONDS));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(draw(text), "jpg", out);

        Map<String, String> data = new HashMap<>();
        data.put("captchaKey", key);
        data.put("image", Base64.getEncoder().encodeToString(out.toByteArray()));
        return Result.ok(data);
    }

    @PostMapping("/login")
    @OperLog("登录系统")
    public Result<SysUser> login(@RequestBody LoginForm form, HttpSession session) {
        if (!redisService.verifyCaptcha(form.getCaptchaKey(), form.getCaptcha())) {
            return Result.fail("验证码错误或已过期");
        }
        SysUser user = sysUserService.login(form.getUsername(), form.getPassword());
        if (user == null) {
            return Result.fail("账号或密码错误");
        }
        user.setPasswordHash(null);
        session.setAttribute(AuthInterceptor.SESSION_USER, user);
        return Result.ok(user);
    }

    @PostMapping("/logout")
    @OperLog("退出登录")
    public Result<Void> logout(HttpSession session) {
        session.invalidate();
        return Result.ok();
    }

    @GetMapping("/me")
    public Result<Map<String, Object>> me(HttpSession session) {
        Object value = session.getAttribute(AuthInterceptor.SESSION_USER);
        Map<String, Object> data = new HashMap<>();
        if (value instanceof SysUser user) {
            data.put("username", user.getUsername());
            data.put("realName", user.getRealName());
            data.put("roleCode", user.getRoleCode());
        }
        return Result.ok(data);
    }

    private String randomText(int length) {
        StringBuilder builder = new StringBuilder();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < length; i++) {
            builder.append(CAPTCHA_CHARS.charAt(random.nextInt(CAPTCHA_CHARS.length())));
        }
        return builder.toString();
    }

    private BufferedImage draw(String text) {
        int width = 120;
        int height = 40;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < text.length(); i++) {
            g.setColor(new Color(30 + random.nextInt(90), 30 + random.nextInt(90), 30 + random.nextInt(90)));
            g.drawString(String.valueOf(text.charAt(i)), 14 + i * 24, 28);
        }
        g.setColor(Color.LIGHT_GRAY);
        for (int i = 0; i < 5; i++) {
            g.drawLine(random.nextInt(width), random.nextInt(height),
                    random.nextInt(width), random.nextInt(height));
        }
        g.dispose();
        return image;
    }
}
