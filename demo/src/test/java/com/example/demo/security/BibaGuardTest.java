package com.example.demo.security;

import com.example.demo.model.IntegrityLevel;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for BibaGuard enforcement logic
 */
class BibaGuardTest {

    @Test
    void testReadAllowed_SameLevelOrLower() {
        // TOP_SECRET user can read TOP_SECRET objects
        BibaGuard topSecretGuard = new BibaGuard(IntegrityLevel.TOP_SECRET);
        assertDoesNotThrow(() -> topSecretGuard.enforceRead(IntegrityLevel.TOP_SECRET));

        // UNCLASSIFIED user can read UNCLASSIFIED objects
        BibaGuard unclassifiedGuard = new BibaGuard(IntegrityLevel.UNCLASSIFIED);
        assertDoesNotThrow(() -> unclassifiedGuard.enforceRead(IntegrityLevel.UNCLASSIFIED));
    }

    @Test
    void testReadDenied_NoReadDown() {
        // TOP_SECRET user cannot read SECRET objects (read down)
        BibaGuard topSecretGuard = new BibaGuard(IntegrityLevel.TOP_SECRET);
        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> topSecretGuard.enforceRead(IntegrityLevel.SECRET));
        assertTrue(exception.getMessage().contains("no read down"));

        // TOP_SECRET user cannot read UNCLASSIFIED objects
        exception = assertThrows(
                AccessDeniedException.class,
                () -> topSecretGuard.enforceRead(IntegrityLevel.UNCLASSIFIED));
        assertTrue(exception.getMessage().contains("no read down"));

        // SECRET user cannot read UNCLASSIFIED objects
        BibaGuard secretGuard = new BibaGuard(IntegrityLevel.SECRET);
        exception = assertThrows(
                AccessDeniedException.class,
                () -> secretGuard.enforceRead(IntegrityLevel.UNCLASSIFIED));
        assertTrue(exception.getMessage().contains("no read down"));
    }

    @Test
    void testReadAllowed_HigherObjectLevel() {
        // UNCLASSIFIED user can read SECRET objects
        BibaGuard unclassifiedGuard = new BibaGuard(IntegrityLevel.UNCLASSIFIED);
        assertDoesNotThrow(() -> unclassifiedGuard.enforceRead(IntegrityLevel.SECRET));

        // UNCLASSIFIED user can read TOP_SECRET objects
        assertDoesNotThrow(() -> unclassifiedGuard.enforceRead(IntegrityLevel.TOP_SECRET));

        // SECRET user can read TOP_SECRET objects
        BibaGuard secretGuard = new BibaGuard(IntegrityLevel.SECRET);
        assertDoesNotThrow(() -> secretGuard.enforceRead(IntegrityLevel.TOP_SECRET));
    }

    @Test
    void testWriteAllowed_SameLevelOrHigher() {
        // TOP_SECRET user can write to TOP_SECRET objects
        BibaGuard guard = new BibaGuard(IntegrityLevel.TOP_SECRET);
        assertDoesNotThrow(() -> guard.enforceWrite(IntegrityLevel.TOP_SECRET));

        // TOP_SECRET user can write to SECRET objects
        assertDoesNotThrow(() -> guard.enforceWrite(IntegrityLevel.SECRET));

        // TOP_SECRET user can write to UNCLASSIFIED objects
        assertDoesNotThrow(() -> guard.enforceWrite(IntegrityLevel.UNCLASSIFIED));
    }

    @Test
    void testWriteDenied_NoWriteUp() {
        // UNCLASSIFIED user cannot write to SECRET objects (write up)
        BibaGuard unclassifiedGuard = new BibaGuard(IntegrityLevel.UNCLASSIFIED);
        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> unclassifiedGuard.enforceWrite(IntegrityLevel.SECRET));
        assertTrue(exception.getMessage().contains("no write up"));

        // UNCLASSIFIED user cannot write to TOP_SECRET objects
        exception = assertThrows(
                AccessDeniedException.class,
                () -> unclassifiedGuard.enforceWrite(IntegrityLevel.TOP_SECRET));
        assertTrue(exception.getMessage().contains("no write up"));

        // SECRET user cannot write to TOP_SECRET objects
        BibaGuard secretGuard = new BibaGuard(IntegrityLevel.SECRET);
        exception = assertThrows(
                AccessDeniedException.class,
                () -> secretGuard.enforceWrite(IntegrityLevel.TOP_SECRET));
        assertTrue(exception.getMessage().contains("no write up"));
    }

    @Test
    void testWriteAllowed_LowerObjectLevel() {
        // UNCLASSIFIED user can write to UNCLASSIFIED objects
        BibaGuard unclassifiedGuard = new BibaGuard(IntegrityLevel.UNCLASSIFIED);
        assertDoesNotThrow(() -> unclassifiedGuard.enforceWrite(IntegrityLevel.UNCLASSIFIED));

        // SECRET user can write to SECRET objects
        BibaGuard secretGuard = new BibaGuard(IntegrityLevel.SECRET);
        assertDoesNotThrow(() -> secretGuard.enforceWrite(IntegrityLevel.SECRET));

        // SECRET user can write to UNCLASSIFIED objects
        assertDoesNotThrow(() -> secretGuard.enforceWrite(IntegrityLevel.UNCLASSIFIED));
    }

    @Test
    void testAdminIntegrityLevel() {
        // Admin should have TOP_SECRET level and all access
        BibaGuard guard = new BibaGuard(IntegrityLevel.TOP_SECRET);

        // Can read TOP_SECRET
        assertDoesNotThrow(() -> guard.enforceRead(IntegrityLevel.TOP_SECRET));

        // Can write to all levels
        assertDoesNotThrow(() -> guard.enforceWrite(IntegrityLevel.TOP_SECRET));
        assertDoesNotThrow(() -> guard.enforceWrite(IntegrityLevel.SECRET));
        assertDoesNotThrow(() -> guard.enforceWrite(IntegrityLevel.UNCLASSIFIED));

        // Cannot read down (even admin follows Biba)
        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> guard.enforceRead(IntegrityLevel.SECRET));
        assertTrue(exception.getMessage().contains("no read down"));
    }
}
