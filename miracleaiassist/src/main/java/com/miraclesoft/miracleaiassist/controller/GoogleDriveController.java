
package com.miraclesoft.miracleaiassist.controller;

import com.miraclesoft.miracleaiassist.service.GoogleDriveService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/google-drive")
public class GoogleDriveController {

    private final GoogleDriveService googleDriveService;

    public GoogleDriveController(
            GoogleDriveService googleDriveService) {
        this.googleDriveService = googleDriveService;
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Boolean>> getConnectionStatus(
            @AuthenticationPrincipal UserDetails userDetails) {

        boolean connected = googleDriveService.isConnected(
                userDetails.getUsername());

        return ResponseEntity.ok(
                Map.of("connected", connected));
    }

    @DeleteMapping("/disconnect")
    public ResponseEntity<Void> disconnect(
            @AuthenticationPrincipal UserDetails userDetails) {

        googleDriveService.disconnect(userDetails.getUsername());

        return ResponseEntity.noContent().build();
    }
}