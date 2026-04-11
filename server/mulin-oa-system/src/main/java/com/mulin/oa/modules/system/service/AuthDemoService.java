package com.mulin.oa.modules.system.service;

import com.mulin.oa.modules.system.dto.AuthLoginRequest;
import com.mulin.oa.modules.system.dto.AuthLoginResponse;
import com.mulin.oa.modules.system.dto.UserProfileDto;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class AuthDemoService {

    private static final Long CURRENT_USER_ID = 1L;

    private final JdbcTemplate jdbcTemplate;

    public AuthDemoService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        ensureCurrentUserSeeded();
    }

    public AuthLoginResponse login(AuthLoginRequest request) {
        UserProfileDto userInfo = currentUser();
        return AuthLoginResponse.builder()
                .token("demo-token-" + request.getUsername())
                .userInfo(userInfo)
                .roleCodes(userInfo.getRoleCodes())
                .build();
    }

    public UserProfileDto currentUser() {
        List<UserProfileDto> users = jdbcTemplate.query("""
                SELECT id, username, real_name, user_type, avatar_url
                FROM sys_user
                WHERE id = ?
                """, (rs, rowNum) -> {
            UserProfileDto dto = new UserProfileDto();
            dto.setId(rs.getLong("id"));
            dto.setUsername(rs.getString("username"));
            dto.setRealName(rs.getString("real_name"));
            dto.setUserType(rs.getString("user_type"));
            dto.setDeptName("综合管理部");
            dto.setAvatarUrl(rs.getString("avatar_url"));
            dto.setRoleCodes(List.of("admin", "leader"));
            return dto;
        }, CURRENT_USER_ID);

        if (users.isEmpty()) {
            return fallbackUser();
        }

        UserProfileDto current = users.get(0);
        current.setRealName(normalizeDisplayValue(current.getRealName(), "系统管理员"));
        current.setDeptName(normalizeDisplayValue(current.getDeptName(), "综合管理部"));
        return current;
    }

    public UserProfileDto updateAvatar(String avatarUrl) {
        jdbcTemplate.update("""
                UPDATE sys_user
                SET avatar_url = ?, updated_at = NOW()
                WHERE id = ?
                """, avatarUrl, CURRENT_USER_ID);
        return currentUser();
    }

    private void ensureCurrentUserSeeded() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_user WHERE id = ?",
                Integer.class,
                CURRENT_USER_ID
        );
        if (count != null && count > 0) {
            return;
        }

        jdbcTemplate.update("""
                INSERT INTO sys_user (
                    id, user_type, username, password_hash, real_name, mobile, email, avatar_url, dept_id, status
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                CURRENT_USER_ID,
                "internal",
                "admin",
                "demo-password-hash",
                "系统管理员",
                "13800138000",
                "admin@mulin.local",
                null,
                1L,
                1
        );
    }

    private UserProfileDto fallbackUser() {
        UserProfileDto dto = new UserProfileDto();
        dto.setId(CURRENT_USER_ID);
        dto.setUsername("admin");
        dto.setRealName("系统管理员");
        dto.setUserType("internal");
        dto.setDeptName("综合管理部");
        dto.setAvatarUrl(null);
        dto.setRoleCodes(List.of("admin", "leader"));
        return dto;
    }

    private String normalizeDisplayValue(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }

        if (value.contains("ç") || value.contains("�") || value.contains("?")) {
            return fallback;
        }

        return value;
    }
}
