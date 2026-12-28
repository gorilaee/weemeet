package com.weemeet.model;

import lombok.Data;
import javax.persistence.*;

@Entity
@Table(name = "mail_configs")
@Data
public class MailConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String host = "smtp.gmail.com";

    @Column(nullable = false)
    private Integer port = 587;

    private String username;

    private String password;

    @Column(name = "from_email")
    private String fromEmail = "noreply@weemeet.internal";

    @Column(name = "head_dept_email")
    private String headDeptEmail = "head.dept@weemeet.internal";

    @Column(name = "app_base_url")
    private String appBaseUrl = "http://localhost:8080/weemeet";

    @Column(nullable = false)
    private Boolean enabled = false;
}
