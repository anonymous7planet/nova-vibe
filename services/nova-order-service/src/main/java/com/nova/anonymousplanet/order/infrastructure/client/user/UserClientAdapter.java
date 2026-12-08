package com.nova.anonymousplanet.order.infrastructure.client.user;

import com.nova.anonymousplanet.core.exception.BaseException;
import com.nova.anonymousplanet.core.exception.CommonErrorCode;
import com.nova.anonymousplanet.order.domain.order.UserPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserClientAdapter implements UserPort {

    private final UserClient userClient;

    @Override
    public Optional<OrderUserInfo> findUser(UUID memberUuid) {
        try {
            UserClientResponseDto user = userClient.getUser(memberUuid).data();
            return Optional.ofNullable(user).map(u -> new OrderUserInfo(u.memberUuid(), u.name()));
        } catch (BaseException e) {
            // nova-client의 FeignErrorDecoder가 404를 RESOURCE_NOT_FOUND로 변환한다
            if (e.getErrorCode() == CommonErrorCode.RESOURCE_NOT_FOUND) {
                return Optional.empty();
            }
            throw e;
        }
    }
}
