package com.example.demo.controller;

import com.example.demo.dto.SubmitTimesheetRequest;
import com.example.demo.entity.TimesheetEntry;
import com.example.demo.model.IntegrityLevel;
import com.example.demo.repository.TimesheetRepository;
import com.example.demo.security.BibaGuard;
import com.example.demo.security.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Timesheet Controller - All operations at TOP_SECRET integrity level
 */
@RestController
@RequestMapping("/api/timesheet")
@Validated
public class TimesheetController {

    private static final IntegrityLevel OBJECT_LEVEL = IntegrityLevel.TOP_SECRET;

    private final TimesheetRepository timesheetRepository;

    public TimesheetController(TimesheetRepository timesheetRepository) {
        this.timesheetRepository = timesheetRepository;
    }

    /**
     * GET /api/timesheet/audit_timesheets
     * Read operation - enforces no read down
     */
    @GetMapping("/audit_timesheets")
    public ResponseEntity<List<TimesheetEntry>> auditTimesheets() {
        BibaGuard guard = BibaGuard.forCurrentUser();
        guard.enforceRead(OBJECT_LEVEL);

        List<TimesheetEntry> timesheets = timesheetRepository.findAll();
        return ResponseEntity.ok(timesheets);
    }

    /**
     * POST /api/timesheet/submit_timesheet
     * Write operation - enforces no write up
     */
    @PostMapping("/submit_timesheet")
    public ResponseEntity<TimesheetEntry> submitTimesheet(@Valid @RequestBody SubmitTimesheetRequest request) {
        BibaGuard guard = BibaGuard.forCurrentUser();
        guard.enforceWrite(OBJECT_LEVEL);

        String username = SecurityUtil.getCurrentUsername();

        TimesheetEntry entry = new TimesheetEntry();
        entry.setBy(username);
        entry.setHours(request.getHours());
        entry.setNote(request.getNote());

        TimesheetEntry saved = timesheetRepository.save(entry);

        return ResponseEntity.ok(saved);
    }
}
