package kz.careerboost.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private static final String SECRET = "TestSecretKeyForCareerBoostJwtTokens123456";
    private final JwtService jwt = new JwtService(SECRET, 60_000);

    @Test void generatedTokenContainsEmail() { assertEquals("user@test.com", jwt.extractEmail(jwt.generate("user@test.com"))); }
    @Test void generatedTokenIsValid() { assertTrue(jwt.isValid(jwt.generate("user@test.com"))); }
    @Test void randomTextIsInvalid() { assertFalse(jwt.isValid("not-a-token")); }
    @Test void nullOrEmptyIsInvalid() { assertFalse(jwt.isValid("")); assertFalse(jwt.isValid(null)); }

    @Test void expiredTokenIsInvalid() {
        JwtService shortLived = new JwtService(SECRET, -1000);
        assertFalse(shortLived.isValid(shortLived.generate("user@test.com")));
    }

    @Test void tokenSignedWithOtherKeyIsInvalid() {
        JwtService other = new JwtService("AnotherSecretKeyThatIsAlsoLongEnough!!", 60_000);
        assertFalse(jwt.isValid(other.generate("user@test.com")));
    }

    @Test void shortSecretIsRejected() {
        assertThrows(IllegalStateException.class, () -> new JwtService("short", 60_000));
    }
}
