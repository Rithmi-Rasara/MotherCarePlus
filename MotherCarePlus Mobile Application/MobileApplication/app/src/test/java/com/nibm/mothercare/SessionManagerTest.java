package com.nibm.mothercare;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SessionManagerTest {

    private static String createUnsignedJwt(String payloadJson) {
        String header = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
        return header + "." + payload + ".testSignature";
    }

    @Test
    public void roleHelpers_onlyAllowMotherAndMidwifeForPersistentLogin() {
        assertTrue(SessionManager.isMotherRole("MOTHER"));
        assertTrue(SessionManager.isMotherRole("mother"));
        assertTrue(SessionManager.isMotherRole("PREGNANT_MOTHER"));
        assertTrue(SessionManager.isMotherRole("pregnant_mother"));
        assertFalse(SessionManager.isMotherRole("MIDWIFE"));

        assertTrue(SessionManager.isMidwifeRole("MIDWIFE"));
        assertTrue(SessionManager.isMidwifeRole("midwife"));
        assertFalse(SessionManager.isMidwifeRole("MOTHER"));

        assertTrue(SessionManager.isPersistentLoginRole("MOTHER"));
        assertTrue(SessionManager.isPersistentLoginRole("PREGNANT_MOTHER"));
        assertTrue(SessionManager.isPersistentLoginRole("MIDWIFE"));
        assertFalse(SessionManager.isPersistentLoginRole("ADMIN"));
        assertFalse(SessionManager.isPersistentLoginRole("DOCTOR"));
        assertFalse(SessionManager.isPersistentLoginRole(""));
        assertFalse(SessionManager.isPersistentLoginRole(null));
    }

    @Test
    public void jwtExpiration_correctlyDetectsValidAndExpiredTokens() {
        long nowMillis = 1_750_000_000_000L;
        long futureExpSeconds = (nowMillis + 3_600_000L) / 1000L;
        long pastExpSeconds = (nowMillis - 60_000L) / 1000L;

        String validJwt = createUnsignedJwt("{\"sub\":\"mother@example.com\",\"role\":\"MOTHER\",\"exp\":" + futureExpSeconds + "}");
        String expiredJwt = createUnsignedJwt("{\"sub\":\"mother@example.com\",\"role\":\"MOTHER\",\"exp\":" + pastExpSeconds + "}");

        assertTrue(SessionManager.isTokenStructurallyValid(validJwt));
        assertEquals(futureExpSeconds * 1000L, SessionManager.extractJwtExpirationMillis(validJwt));
        assertFalse(SessionManager.isTokenExpired(validJwt, 0L, nowMillis));

        assertTrue(SessionManager.isTokenStructurallyValid(expiredJwt));
        assertTrue(SessionManager.isTokenExpired(expiredJwt, 0L, nowMillis));
    }

    @Test
    public void evaluateSessionState_handlesMotherMidwifeExpiredAndInvalidRoles() {
        long nowMillis = 1_750_000_000_000L;
        long futureExpSeconds = (nowMillis + 3_600_000L) / 1000L;
        long pastExpSeconds = (nowMillis - 60_000L) / 1000L;

        String validMotherJwt = createUnsignedJwt("{\"sub\":\"m@example.com\",\"role\":\"MOTHER\",\"exp\":" + futureExpSeconds + "}");
        String validMidwifeJwt = createUnsignedJwt("{\"sub\":\"mw@example.com\",\"role\":\"MIDWIFE\",\"exp\":" + futureExpSeconds + "}");
        String expiredJwt = createUnsignedJwt("{\"sub\":\"mw@example.com\",\"role\":\"MIDWIFE\",\"exp\":" + pastExpSeconds + "}");

        assertEquals(
                SessionManager.SessionState.VALID_MOTHER,
                SessionManager.evaluateSessionState(validMotherJwt, "MOTHER", 10, 5, 0L, nowMillis)
        );
        assertEquals(
                SessionManager.SessionState.VALID_MOTHER,
                SessionManager.evaluateSessionState(validMotherJwt, "PREGNANT_MOTHER", 10, 5, 0L, nowMillis)
        );
        assertEquals(
                SessionManager.SessionState.NONE,
                SessionManager.evaluateSessionState(validMotherJwt, "MOTHER", 10, 0, 0L, nowMillis)
        );
        assertEquals(
                SessionManager.SessionState.VALID_MIDWIFE,
                SessionManager.evaluateSessionState(validMidwifeJwt, "MIDWIFE", 22, 0, 0L, nowMillis)
        );
        assertEquals(
                SessionManager.SessionState.EXPIRED,
                SessionManager.evaluateSessionState(expiredJwt, "MIDWIFE", 22, 0, 0L, nowMillis)
        );
        assertEquals(
                SessionManager.SessionState.EXPIRED,
                SessionManager.evaluateSessionState("not-a-jwt", "MOTHER", 10, 5, 0L, nowMillis)
        );
        assertEquals(
                SessionManager.SessionState.NONE,
                SessionManager.evaluateSessionState(validMotherJwt, "ADMIN", 1, 0, 0L, nowMillis)
        );
        assertEquals(
                SessionManager.SessionState.NONE,
                SessionManager.evaluateSessionState(validMotherJwt, "DOCTOR", 2, 0, 0L, nowMillis)
        );
        assertEquals(
                SessionManager.SessionState.NONE,
                SessionManager.evaluateSessionState("", "MOTHER", 10, 5, 0L, nowMillis)
        );
        assertEquals(
                SessionManager.SessionState.EXPIRED,
                SessionManager.evaluateSessionState(
                        createUnsignedJwt("{\"sub\":\"m@example.com\",\"role\":\"MOTHER\"}"),
                        "MOTHER",
                        10,
                        5,
                        nowMillis - 1000L,
                        nowMillis
                )
        );
        assertFalse(SessionManager.isTokenStructurallyValid("header.payload"));
        assertFalse(SessionManager.isTokenStructurallyValid("a.b.c"));
    }
}
