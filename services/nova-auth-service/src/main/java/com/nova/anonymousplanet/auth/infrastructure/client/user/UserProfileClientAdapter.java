package com.nova.anonymousplanet.auth.infrastructure.client.user;

import com.nova.anonymousplanet.auth.domain.member.UserProfilePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserProfileClientAdapter implements UserProfilePort {

    private final UserProfileClient userProfileClient;

    @Override
    public void createProfile(UUID memberUuid, String email, String name) {
        userProfileClient.createProfile(new UserProfileClient.CreateProfileRequest(memberUuid, email, name));
    }
}
