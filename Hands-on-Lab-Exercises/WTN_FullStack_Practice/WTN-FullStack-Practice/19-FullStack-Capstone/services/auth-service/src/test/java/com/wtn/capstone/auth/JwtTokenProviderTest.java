package com.wtn.capstone.auth;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {
    @Test
    void testGenerateAndParseJwt() {
        JwtTokenProvider provider = new JwtTokenProvider(
                "WTNFullStackCapstoneSuperSecretKey2026ForHS256JWT!", 60000);
        AppUser user = new AppUser("admin", "admin@wtn.edu", "hashed", "Admin User", "ADMIN");
        String token = provider.generateToken(user);
        var claims = provider.parseToken(token);
        assertEquals("admin", claims.getSubject());
        assertEquals("ADMIN", claims.get("role"));
        assertEquals("admin@wtn.edu", claims.get("email"));
    }
}
