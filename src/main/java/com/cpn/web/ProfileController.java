package com.cpn.web;

import com.cpn.application.profile.ProfileService;
import com.cpn.application.profile.dto.DiscoverableProfileDto;
import com.cpn.application.profile.dto.UpdateProfilePrivacyRequest;
import com.cpn.application.profile.dto.UpdateProfessionalProfileRequest;
import com.cpn.domain.profile.model.Profile;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController("cpnDiscoverableProfileController")
@RequestMapping("/api/v1/cpn/profiles")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    // Default mock user ID for local development / session
    private static final UUID CURRENT_USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @GetMapping("/me")
    public ResponseEntity<DiscoverableProfileDto> getMyProfile() {
        return ResponseEntity.ok(profileService.getMyDiscoverableProfile(CURRENT_USER_ID));
    }

    @PutMapping("/me")
    public ResponseEntity<Profile> updateMyProfile(@RequestBody UpdateProfessionalProfileRequest request) {
        return ResponseEntity.ok(profileService.updateProfessionalProfile(CURRENT_USER_ID, request));
    }

    @PutMapping("/me/privacy")
    public ResponseEntity<Profile> updateMyPrivacy(@RequestBody UpdateProfilePrivacyRequest request) {
        return ResponseEntity.ok(profileService.updatePrivacySettings(CURRENT_USER_ID, request));
    }

    @GetMapping("/discovery")
    public ResponseEntity<List<DiscoverableProfileDto>> getDiscoverableProfiles(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean mentor,
            @RequestParam(required = false) Boolean freelancer,
            @RequestParam(required = false) Boolean academy) {
        return ResponseEntity.ok(profileService.searchDiscoverableProfiles(query, category, mentor, freelancer, academy));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<Profile> getProfile(@PathVariable UUID userId) {
        return ResponseEntity.ok(profileService.getProfileByUserId(userId));
    }
}
