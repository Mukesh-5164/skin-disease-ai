package com.skinai.controller;

import com.skinai.dto.history.UserHistoryResponse;
import com.skinai.service.HistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/history")
@RequiredArgsConstructor
public class HistoryController {

    private final HistoryService historyService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<UserHistoryResponse> getUserHistory(@PathVariable UUID userId) {
        UserHistoryResponse response = historyService.getUserHistory(userId);
        return ResponseEntity.ok(response);
    }
}
