package com.example.testspringweb.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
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
        // Lịch của nhà (kiểm tra trùng lịch, khách đang ở) và lịch sử đơn theo nhà
        @Index(name = "idx_tx_house_status", columnList = "idHouse, status"),
        // Lịch sử đặt thuê của khách
        @Index(name = "idx_tx_guest_house", columnList = "idUserGuest, idHouse"),
        // Thu nhập theo tháng của chủ nhà
        @Index(name = "idx_tx_host_status_updated", columnList = "idUserHost, status, updatedAt")
})
public class Transactional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull(message = "Không tìm thấy nhà")
    private Long idHouse;
    private Long idUserHost;
    @NotNull(message = "Bạn cần đăng nhập")
    private Long idUserGuest;
    @Column(length = 150)
    private String fullNameUserGuest;
    @Column(length = 20)
    private String status;
    private Date createdAt;
    private Date updatedAt;
    @NotNull(message = "Bạn chưa chọn ngày bắt đầu thuê")
    private Date startTime;
    @NotNull(message = "Bạn chưa chọn ngày kết thúc")
    private Date endTime;
    private Date checkInTime;
    private Date checkOutTime;
    // Giá thuê tháng chốt lúc đặt: chủ nhà sửa giá sau đó không ảnh hưởng đơn này
    private BigDecimal monthlyPrice;
    private BigDecimal totalAmountExpected;
    private BigDecimal totalAmountActual;
    private int totalDay;
    private String cancelReason;
}
