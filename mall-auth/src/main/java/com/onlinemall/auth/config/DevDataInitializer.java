package com.onlinemall.auth.config;

import com.onlinemall.auth.domain.AuthUser;
import com.onlinemall.auth.mapper.AuthUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 开发环境数据种子配置：在库中无 admin 用户时插入默认管理员（密码 123456）。
 * <p>生产环境建议使用 {@code spring.profiles.active=prod} 关闭本类，或改为正式迁移脚本。
 */
@Configuration
@Profile("!prod")
@RequiredArgsConstructor
@Slf4j
public class DevDataInitializer {

    private final AuthUserMapper authUserMapper;
    private final PasswordEncoder passwordEncoder;

    @Bean
    /**
     * 业务方法：seedDefaultAdmin。
     */
    public CommandLineRunner seedDefaultAdmin() {
        return args -> {
            if (authUserMapper.countByUsername("admin") > 0) {
                return;
            }
            AuthUser u = new AuthUser();
            u.setUsername("admin");
            u.setPasswordHash(passwordEncoder.encode("123456"));
            u.setNickname("管理员");
            u.setStatus(1);
            authUserMapper.insert(u);
            log.info("已初始化默认用户 admin / 123456，请及时修改密码");
        };
    }
}
