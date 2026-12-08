package com.nova.anonymousplanet.user.domain.user;

import com.nova.anonymousplanet.persistence.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * 회원 프로필.
 * <ul>
 *   <li>id         : 내부 PK (auto_increment). 서비스 밖으로 노출하지 않는다.</li>
 *   <li>memberUuid : 회원 외부 ID. auth-service가 가입 시 발급한 값을 그대로 사용한다.</li>
 * </ul>
 */
@Getter
@Entity
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private UUID memberUuid;

    @Column(nullable = false, length = 100)
    private String email;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false, length = 3)
    private UserStatusCode status;

    @Builder
    private UserEntity(UUID memberUuid, String email, String name) {
        this.memberUuid = memberUuid;
        this.email = email;
        this.name = name;
        this.status = UserStatusCode.ACTIVE;
    }

    public void changeName(String name) {
        this.name = name;
    }
}
