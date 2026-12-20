package com.example.testspringweb.repository;

import com.example.testspringweb.models.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionalRepository extends JpaRepository<Transactional, Long> {

    @Query(value = "select * from transactional order by created_at desc, id desc", nativeQuery = true)
    Page<Transactional> getAllTransactionalPage(Pageable pageable);

    @Query(value = "select * from transactional where id_house = :houseId order by created_at desc, id desc", nativeQuery = true)
    Page<Transactional> getAllTransactionalByHouseId(Long houseId, Pageable pageable);

    // Một trang id nhà mà user đã đặt thuê, nhà có đơn mới nhất đứng trước
    @Query(value = "select id_house from transactional where id_user_guest = :idUser group by id_house " +
            "order by max(created_at) desc, max(id) desc",
            countQuery = "select count(distinct id_house) from transactional where id_user_guest = :idUser",
            nativeQuery = true)
    Page<Long> getHouseIdPageByUser(@Param("idUser") Long idUser, Pageable pageable);

    @Query(value = "select * from transactional where id_user_guest = :idUser and id_house in (:houseIds) " +
            "order by created_at desc, id desc", nativeQuery = true)
    List<Transactional> getAllByUserAndHouseIds(@Param("idUser") Long idUser, @Param("houseIds") List<Long> houseIds);

    // Các đơn còn giữ lịch của nhà (chờ xác nhận, đã xác nhận, đang ở) trùng với khoảng [from, to).
    // Ngày kết thúc là ngày trả nhà nên đơn [10, 15) và [15, 20) không trùng nhau.
    @Query("select t from Transactional t where t.idHouse = :houseId and t.status in ('PROCESSING', 'CONFIRM', 'RENTED') " +
            "and t.startTime < :to and t.endTime > :from order by t.startTime")
    List<Transactional> getOverlapping(@Param("houseId") Long houseId, @Param("from") Date from, @Param("to") Date to);

    // Khóa dòng đơn tới hết transaction: chủ nhà và khách thao tác cùng lúc phải xếp hàng
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Transactional t where t.id = :id")
    Optional<Transactional> findByIdForUpdate(@Param("id") Long id);

    // Nhà còn khách khác đang ở (chưa check out)
    boolean existsByIdHouseAndStatusAndIdNot(Long idHouse, String status, Long id);

    @Query(value = "select * from transactional where MONTH(updated_at) = :month and YEAR(updated_at) = :year and id_user_host = :userId and status = :status", nativeQuery = true)
    List<Transactional> getTotalMonthlyByUserId(@Param("month") String month,
                                                @Param("year") int year,
                                                @Param("userId") Long userId,
                                                @Param("status") String status);
}
