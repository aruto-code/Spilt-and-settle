package com.splitsettle.controller;

import com.splitsettle.dto.CreateGroupRequest;
import com.splitsettle.dto.SettlementSuggestion;
import com.splitsettle.model.Group;
import com.splitsettle.service.ExpenseService;
import com.splitsettle.service.GroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;
    private final ExpenseService expenseService;

    // POST /api/groups — create a group
    @PostMapping
    public ResponseEntity<Group> createGroup(@Valid @RequestBody CreateGroupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(groupService.createGroup(request));
    }

    // GET /api/groups/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Group> getGroup(@PathVariable Long id) {
        return ResponseEntity.ok(groupService.getGroupById(id));
    }

    // GET /api/groups?userId=1 — all groups for a user
    @GetMapping
    public ResponseEntity<List<Group>> getGroupsForUser(@RequestParam Long userId) {
        return ResponseEntity.ok(groupService.getGroupsForUser(userId));
    }

    // POST /api/groups/{id}/members/{userId} — add a member
    @PostMapping("/{id}/members/{userId}")
    public ResponseEntity<Group> addMember(@PathVariable Long id, @PathVariable Long userId) {
        return ResponseEntity.ok(groupService.addMember(id, userId));
    }

    /**
     * GET /api/groups/{id}/settle
     *
     * THE KEY ENDPOINT — runs the debt simplification algorithm and returns
     * the minimum set of payments to settle all debts in the group.
     *
     * This is what makes the project interesting to talk about in interviews.
     */
    @GetMapping("/{id}/settle")
    public ResponseEntity<SettlementSuggestion> getSettlements(@PathVariable Long id) {
        return ResponseEntity.ok(expenseService.calculateSettlements(id));
    }
}
