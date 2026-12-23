package com.weemeet.model;

import lombok.Data;
import javax.persistence.*;

@Entity
@Table(name = "users")
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.MEMBER;

    public enum Role {
        MEMBER,
        MODERATOR,
        HEAD_DEPT,
        TEAM_LEAD,
        DEVELOPER,
        QA_ENGINEER,
        DEVOPS
    }
}
