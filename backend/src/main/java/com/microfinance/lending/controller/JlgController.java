package com.microfinance.lending.controller;

import com.microfinance.lending.dto.*;
import com.microfinance.lending.service.JlgService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/jlg")
public class JlgController {

    private final JlgService jlgService;

    public JlgController(JlgService jlgService) {
        this.jlgService = jlgService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<JlgResponse> createJlg(@Valid @RequestBody CreateJlgRequest request,
                                                 Authentication authentication) {
        JlgResponse response = jlgService.createJlg(request, authentication.getName());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN')")
    public ResponseEntity<JlgResponse> getJlg(@PathVariable("id") UUID id) {
        JlgResponse response = jlgService.getJlg(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN')")
    public ResponseEntity<Page<JlgResponse>> searchJlgs(Pageable pageable) {
        return ResponseEntity.ok(jlgService.searchJlgs(pageable));
    }

    @PostMapping("/{id}/members")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Void> addMember(@PathVariable("id") UUID id,
                                          @Valid @RequestBody AddMemberRequest request,
                                          Authentication authentication) {
        jlgService.addMember(id, request, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/members/{borrowerId}")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Void> removeMember(@PathVariable("id") UUID id,
                                             @PathVariable("borrowerId") UUID borrowerId,
                                             Authentication authentication) {
        jlgService.removeMember(id, borrowerId, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/leader")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Void> assignLeader(@PathVariable("id") UUID id,
                                             @Valid @RequestBody AssignLeaderRequest request,
                                             Authentication authentication) {
        jlgService.assignLeader(id, request, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/grt")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Void> recordGrt(@PathVariable("id") UUID id,
                                          @Valid @RequestBody GrtRequest request,
                                          Authentication authentication) {
        jlgService.recordGrt(id, request, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/cohesion")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Void> recordCohesion(@PathVariable("id") UUID id,
                                               @Valid @RequestBody CohesionRequest request,
                                               Authentication authentication) {
        jlgService.recordCohesion(id, request, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/meetings")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Void> createMeeting(@PathVariable("id") UUID id,
                                              @Valid @RequestBody CreateMeetingRequest request,
                                              Authentication authentication) {
        jlgService.createMeeting(id, request, authentication.getName());
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @PostMapping("/{id}/meetings/{meetingId}/attendance")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Void> recordAttendance(@PathVariable("id") UUID id,
                                                 @PathVariable("meetingId") UUID meetingId,
                                                 @Valid @RequestBody RecordAttendanceRequest request,
                                                 Authentication authentication) {
        jlgService.recordAttendance(id, meetingId, request, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/consensus")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Void> recordConsensus(@PathVariable("id") UUID id,
                                                @Valid @RequestBody ConsensusRequest request,
                                                Authentication authentication) {
        jlgService.recordConsensus(id, request, authentication.getName());
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @PostMapping("/{id}/guarantees")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Void> recordGuarantee(@PathVariable("id") UUID id,
                                                @Valid @RequestBody GuaranteeRequest request,
                                                Authentication authentication) {
        jlgService.recordGuarantee(id, request, authentication.getName());
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @PutMapping("/{id}/graduate")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Void> markGroupGraduated(@PathVariable("id") UUID id,
                                                   Authentication authentication) {
        jlgService.markGroupGraduated(id, authentication.getName());
        return ResponseEntity.ok().build();
    }
}
