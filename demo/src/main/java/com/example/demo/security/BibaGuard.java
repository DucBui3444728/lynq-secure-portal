package com.example.demo.security;

import com.example.demo.model.IntegrityLevel;
import org.springframework.security.access.AccessDeniedException;

/**
 * Enforces Biba Integrity Model rules:
 * - No read down: higher-level subjects cannot read lower-level objects
 * - No write up: lower-level subjects cannot write to higher-level objects
 */
public class BibaGuard {

    private final IntegrityLevel subjectLevel;

    public BibaGuard(IntegrityLevel subjectLevel) {
        this.subjectLevel = subjectLevel;
    }

    /**
     * Enforce read access: subject cannot read objects at a lower integrity level
     * 
     * @param objectLevel the integrity level of the object to read
     * @throws AccessDeniedException if Biba read-down rule is violated
     */
    public void enforceRead(IntegrityLevel objectLevel) {
        // No read down: subjectLevel must be <= objectLevel
        if (!subjectLevel.isLowerOrEqualTo(objectLevel)) {
            throw new AccessDeniedException(
                    String.format("Biba violation: no read down. Subject level %s cannot read object level %s",
                            subjectLevel, objectLevel));
        }
    }

    /**
     * Enforce write access: subject cannot write to objects at a higher integrity
     * level
     * 
     * @param objectLevel the integrity level of the object to write
     * @throws AccessDeniedException if Biba write-up rule is violated
     */
    public void enforceWrite(IntegrityLevel objectLevel) {
        // No write up: subjectLevel must be >= objectLevel
        if (!subjectLevel.isHigherOrEqualTo(objectLevel)) {
            throw new AccessDeniedException(
                    String.format("Biba violation: no write up. Subject level %s cannot write to object level %s",
                            subjectLevel, objectLevel));
        }
    }

    /**
     * Create a BibaGuard for the current user's integrity level
     */
    public static BibaGuard forCurrentUser() {
        IntegrityLevel level = SecurityUtil.getCurrentIntegrityLevel();
        return new BibaGuard(level);
    }
}
