package com.hzu.fallguard.service.alert;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * 邮件预警服务：预警升级时向家属发送邮件通知，未启用时仅记录日志。
 */
@Service
public class MailAlertService {

    private static final Logger log = LoggerFactory.getLogger(MailAlertService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${fallguard.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${fallguard.mail.from:noreply@fallguard.local}")
    private String from;

    public boolean sendAlertMail(String to, String subject, String content) {
        if (!mailEnabled || mailSender == null) {
            log.info("邮件发送未启用，仅记录待发通知: to={}, subject={}", to, subject);
            return false;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);
            mailSender.send(message);
            return true;
        } catch (Exception e) {
            log.warn("预警邮件发送失败: {}", e.getMessage());
            return false;
        }
    }
}
