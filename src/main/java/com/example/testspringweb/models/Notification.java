package com.example.testspringweb.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(indexes = {
        @Index(name = "idx_notification_user_created", columnList = "idUser, createdAt")
})
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long idUser;
    @Column(length = 200)
    private String content;
    private Date createdAt;
    private Date updatedAt;
    @Column(length = 20)
    private String status;
    @Column(length = 50)
    private String action;
    private Long idHouse;
}
