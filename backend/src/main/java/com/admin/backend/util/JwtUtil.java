package com.admin.backend.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

// @Component 让 Spring 管理这个类，其他地方可以用 @Autowired 注入
@Component
public class JwtUtil {

    // 从 application.yml 读取配置
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    // 生成 token，把用户名存进去
    public String generateToken(String username) {
        Key key = Keys.hmacShaKeyFor(secret.getBytes());
        return Jwts.builder()
                .setSubject(username)          // token 里存谁的信息
                .setIssuedAt(new Date())        // 签发时间
                .setExpiration(new Date(System.currentTimeMillis() + expiration))  // 过期时间
                .signWith(key, SignatureAlgorithm.HS256)  // 用密钥签名，防止篡改
                .compact();
    }

    // 从 token 里取出用户名
    public String getUsernameFromToken(String token) {
        Key key = Keys.hmacShaKeyFor(secret.getBytes());
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();
    }

    // 验证 token 是否有效（没过期 + 签名正确）
    public boolean validateToken(String token) {
        try {
            getUsernameFromToken(token);
            return true;
        } catch (Exception e) {
            // token 过期或被篡改时会抛异常，返回 false
            return false;
        }
    }
}
