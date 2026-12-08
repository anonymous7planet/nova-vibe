package com.nova.anonymousplanet.auth.domain.member;

import com.nova.anonymousplanet.core.id.UuidGenerators;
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
 * 회원 계정.
 * <ul>
 *   <li>id   : 내부 PK (auto_increment). 서비스 밖으로 절대 노출하지 않는다.</li>
 *   <li>uuid : 외부 ID (UUID v7). API 응답, JWT sub, 다른 서비스 참조에 사용한다.</li>
 * </ul>
 */
@Getter
@Entity
@Table(name = "members")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MemberEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private UUID uuid;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    /** {bcrypt}... 형식의 해시 */
    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 3)
    private MemberRoleCode role;

    @Column(nullable = false, length = 3)
    private MemberStatusCode status;

    @Builder
    private MemberEntity(String email, String encodedPassword, MemberRoleCode role) {
        this.uuid = UuidGenerators.v7();
        this.email = email;
        this.password = encodedPassword;
        this.role = role == null ? MemberRoleCode.USER : role;
        this.status = MemberStatusCode.ACTIVE;
    }

    public boolean isActive() {
        return status == MemberStatusCode.ACTIVE;
    }
}
