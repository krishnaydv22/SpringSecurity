package com.io.SpringSecurity.config.security;

import com.io.SpringSecurity.entity.Role;
import io.jsonwebtoken.*;
import io.jsonwebtoken.impl.lang.Bytes;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Slf4j
public class JwtUtils {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long expiryTime;

    public SecretKey getSignInKey(){
        byte[] bytes = secretKey.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(bytes);

    }

    public String generateToken(String email, Set<Role> roles){
        Map<String , Object> claims = new HashMap<>();
        claims.put("email", email);
        claims.put("roles",roles.stream().map(Role::name).collect(Collectors.toList()));
        return createToken(claims);
    }

    private String createToken(Map<String, Object> claims){
        return Jwts.builder()
                .claims(claims)
                .subject(claims.get("email").toString())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiryTime))
                .signWith( getSignInKey())
                .compact();
    }



    public Claims extractClaims(String token) throws JwtException {
        try {
            return Jwts.parser().verifyWith(getSignInKey()).build().parseSignedClaims(token).getPayload();
        } catch (SignatureException e) {
            throw new JwtException("Invalid JWT signature");
        }
        catch (MalformedJwtException e) {
            throw new JwtException("Invalid JWT token");
        }
        catch (ExpiredJwtException e) {
            throw new JwtException("JWT token has expired");
        }
        catch (UnsupportedJwtException e) {
            throw new JwtException("Unsupported JWT token");
        }
        catch (Exception e) {
            throw new JwtException("Invalid JWT token");
        }
    }

    public String extractEmail(String token) {
        log.info("tken .." + token);
        return  extractClaims(token).getSubject();
    }

    public Date extractExpiration(String token) {
        return extractClaims(token).getExpiration();
    }

    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public Boolean validateToken(String token, UserDetails userDetails) {
        try {
            final String email = extractEmail(token);
            boolean isTokenExpired = isTokenExpired(token);

            boolean usernameMatches = email.equals(userDetails.getUsername());
            return usernameMatches && !isTokenExpired;
        } catch (Exception e) {
            return false;
        }
    }




}
