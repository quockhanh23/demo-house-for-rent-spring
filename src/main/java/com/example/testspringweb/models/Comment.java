package com.example.testspringweb.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
        @Index(name = "idx_comment_house_created", columnList = "idHouse, createdAt")
})
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(length = 500)
    @NotNull(message = "Nội dung bình luận không được để trống")
    @Size(max = 500, message = "Nội dung bình luận tối đa 500 kí tự")
    private String content;
    @NotNull(message = "Bạn cần đăng nhập")
    private Long idUser;
    @Column(length = 60)
    private String username;
    @NotNull(message = "Không tìm thấy nhà")
    private Long idHouse;
    private Date createdAt;
    private Date updatedAt;
    @Column(length = 20)
    private String status;
}
