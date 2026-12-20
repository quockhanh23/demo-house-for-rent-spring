package com.example.testspringweb.models;


import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(indexes = {
        // Danh sách công khai lọc theo status + quận/tỉnh (cũng dùng khi đếm theo phường)
        @Index(name = "idx_house_status_district_province", columnList = "status, district, province"),
        // Top nhà đắt nhất
        @Index(name = "idx_house_status_price", columnList = "status, price"),
        // Nhà của một chủ nhà
        @Index(name = "idx_house_user_created", columnList = "idUser, createdAt")
})
public class House {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(length = 500)
    @Size(max = 500, message = "Địa chỉ tối đa 500 kí tự")
    private String address;
    @Column(length = 100)
    private String province;
    @Column(length = 100)
    private String district;
    @Column(length = 100)
    private String ward;
    private Long categoryId;
    @Column(length = 100)
    @NotNull(message = "Tiêu đề không được để trống")
    @Size(min = 5, max = 100, message = "Tiêu đề phải từ 5 đến 100 kí tự")
    private String title;
    @NotNull(message = "Giá thuê không được để trống")
    @Positive(message = "Giá thuê phải lớn hơn 0")
    private BigDecimal price;
    @NotNull(message = "Số phòng ngủ không được để trống")
    @Min(value = 1, message = "Số phòng ngủ phải từ 1 trở lên")
    private Integer numberOfBedrooms;
    @NotNull(message = "Số phòng tắm không được để trống")
    @Min(value = 1, message = "Số phòng tắm phải từ 1 trở lên")
    private Integer numberOfBathrooms;
    private Boolean withGarden;
    @NotNull(message = "Bạn cần đăng nhập")
    private Long idUser;
    @Column(length = 60)
    private String username;
    private Date createdAt;
    private Date updatedAt;
    @Column(length = 20)
    private String status;
    @Lob
    private String image;
    @Min(value = 1, message = "Diện tích phải lớn hơn 0")
    private Integer acreage;
    @Column(length = 500)
    @Size(max = 500, message = "Mô tả tối đa 500 kí tự")
    private String description;
}
