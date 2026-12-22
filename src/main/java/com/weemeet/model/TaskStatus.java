package com.weemeet.model;

import lombok.Data;
import javax.persistence.*;

@Entity
@Table(name = "statuses")
@Data
public class TaskStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Integer displayOrder = 0;

    private String badgeStyle;
}
