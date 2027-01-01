package io.github.roony11_1.tareas_service.users.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.roony11_1.tareas_service.users.api.dto.request.UpdateProfileRequest;
import io.github.roony11_1.tareas_service.users.api.dto.response.UserProfileResponse;
import io.github.roony11_1.tareas_service.users.api.dto.response.UserResponse;
import io.github.roony11_1.tareas_service.users.core.application.handlers.GetProfileHandler;
import io.github.roony11_1.tareas_service.users.core.application.handlers.UpdateProfileHandler;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/users")
public class UserController 
{
    private final GetProfileHandler getProfileHandler;
    private final UpdateProfileHandler updateProfileHandler;

    public UserController(GetProfileHandler getProfileHandler, UpdateProfileHandler updateProfileHandler)
    {
        this.getProfileHandler = getProfileHandler;
        this.updateProfileHandler = updateProfileHandler;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getProfile()
    {
        var profile = UserResponse.from(getProfileHandler.getProfile());

        return ResponseEntity.ok(profile);
    }

    @PatchMapping("/me")
    public ResponseEntity<UserProfileResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest request)
    {
        var updateProfile = UserProfileResponse.from(updateProfileHandler.updateProfile(request).getProfile());

        return ResponseEntity.ok(updateProfile);
    }
}