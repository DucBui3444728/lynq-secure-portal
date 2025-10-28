package com.example.demo.controller;

import com.example.demo.dto.AddMeetingMinutesRequest;
import com.example.demo.entity.MeetingMinutes;
import com.example.demo.model.IntegrityLevel;
import com.example.demo.repository.MeetingRepository;
import com.example.demo.security.BibaGuard;
import com.example.demo.security.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Meeting Controller - All operations at SECRET integrity level
 */
@RestController
@RequestMapping("/api/meetings")
@Validated
public class MeetingController {

    private static final IntegrityLevel OBJECT_LEVEL = IntegrityLevel.SECRET;

    private final MeetingRepository meetingRepository;

    public MeetingController(MeetingRepository meetingRepository) {
        this.meetingRepository = meetingRepository;
    }

    /**
     * GET /api/meetings/view_meeting_minutes
     * Read operation - enforces no read down
     */
    @GetMapping("/view_meeting_minutes")
    public ResponseEntity<List<MeetingMinutes>> viewMeetingMinutes() {
        BibaGuard guard = BibaGuard.forCurrentUser();
        guard.enforceRead(OBJECT_LEVEL);

        List<MeetingMinutes> meetings = meetingRepository.findAll();
        return ResponseEntity.ok(meetings);
    }

    /**
     * POST /api/meetings/add_meeting_minutes
     * Write operation - enforces no write up
     */
    @PostMapping("/add_meeting_minutes")
    public ResponseEntity<MeetingMinutes> addMeetingMinutes(@Valid @RequestBody AddMeetingMinutesRequest request) {
        BibaGuard guard = BibaGuard.forCurrentUser();
        guard.enforceWrite(OBJECT_LEVEL);

        String username = SecurityUtil.getCurrentUsername();

        MeetingMinutes minutes = new MeetingMinutes();
        minutes.setBy(username);
        minutes.setText(request.getText());

        MeetingMinutes saved = meetingRepository.save(minutes);

        return ResponseEntity.ok(saved);
    }
}
