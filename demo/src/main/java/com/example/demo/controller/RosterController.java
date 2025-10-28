package com.example.demo.controller;

import com.example.demo.dto.RosterShiftRequest;
import com.example.demo.entity.RosterShift;
import com.example.demo.model.IntegrityLevel;
import com.example.demo.repository.RosterRepository;
import com.example.demo.security.BibaGuard;
import com.example.demo.security.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Roster Controller - All operations at UNCLASSIFIED integrity level
 */
@RestController
@RequestMapping("/api/roster")
@Validated
public class RosterController {

    private static final IntegrityLevel OBJECT_LEVEL = IntegrityLevel.UNCLASSIFIED;

    private final RosterRepository rosterRepository;

    public RosterController(RosterRepository rosterRepository) {
        this.rosterRepository = rosterRepository;
    }

    /**
     * GET /api/roster/view_roster
     * Read operation - enforces no read down
     */
    @GetMapping("/view_roster")
    public ResponseEntity<List<RosterShift>> viewRoster() {
        BibaGuard guard = BibaGuard.forCurrentUser();
        guard.enforceRead(OBJECT_LEVEL);

        List<RosterShift> shifts = rosterRepository.findAll();
        return ResponseEntity.ok(shifts);
    }

    /**
     * POST /api/roster/roster_shift
     * Write operation - enforces no write up
     */
    @PostMapping("/roster_shift")
    public ResponseEntity<RosterShift> rosterShift(@Valid @RequestBody RosterShiftRequest request) {
        BibaGuard guard = BibaGuard.forCurrentUser();
        guard.enforceWrite(OBJECT_LEVEL);

        String username = SecurityUtil.getCurrentUsername();

        RosterShift shift = new RosterShift();
        shift.setBy(username);
        shift.setShift(request.getShift());

        RosterShift saved = rosterRepository.save(shift);

        return ResponseEntity.ok(saved);
    }
}
