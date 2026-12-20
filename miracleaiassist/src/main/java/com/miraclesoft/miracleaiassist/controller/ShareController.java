
package com.miraclesoft.miracleaiassist.controller;

import com.miraclesoft.miracleaiassist.dto.request.ShareRequest;
import com.miraclesoft.miracleaiassist.dto.response.ShareResponse;
import com.miraclesoft.miracleaiassist.dto.response.SharedContentResponse;
import com.miraclesoft.miracleaiassist.service.ShareService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shares")
public class ShareController {

    private final ShareService shareService;

    public ShareController(ShareService shareService) {
        this.shareService = shareService;
    }

    @PostMapping
    public ResponseEntity<ShareResponse> createShareLink(
            @Valid @RequestBody ShareRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        ShareResponse response = shareService.createShareLink(
                request,
                jwt.getSubject()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/public/{token}")
    public ResponseEntity<SharedContentResponse> getPublicShare(
            @PathVariable String token) {

        return ResponseEntity.ok(
                shareService.getPublicShare(token)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> revokeShare(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        shareService.revokeShare(
                id,
                jwt.getSubject()
        );

        return ResponseEntity.noContent().build();
    }
}
