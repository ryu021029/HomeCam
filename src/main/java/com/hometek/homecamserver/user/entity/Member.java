package com.hometek.homecamserver.user.entity;

import com.hometek.homecamserver.common.entity.TimeStamped;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "t_member",
        indexes = {
                @Index(name = "ix_member_user_id", columnList = "userId", unique = true)
        })
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@DynamicInsert
@DynamicUpdate
public class Member extends TimeStamped {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Size(min = 4, max = 255, message = "Minimum username length: 4 characters")
    @Column(name = "userId", unique = true, nullable = false, length = 255)
    @Comment("운영자 아이디")
    private String userId;

    @Column(name = "userName", nullable = false, length = 100)
    @Comment("이름")
    private String userName;

    @Size(min = 8, message = "Minimum password length: 8 characters")
    @Column(name = "password", nullable = false, length = 255)
    @Comment("비밀번호")
    private String password;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "t_member_roles",
            joinColumns = @JoinColumn(name = "member_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "member_roles", length = 50, nullable = false)
    @Comment("운영자 구분")
    @Builder.Default
    private List<MemberRole> memberRoles = new LinkedList<>();
}
