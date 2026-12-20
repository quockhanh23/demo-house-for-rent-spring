package com.example.testspringweb.repository;

import com.example.testspringweb.dto.CountAddress;
import com.example.testspringweb.models.House;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HouseRepository extends JpaRepository<House, Long> {

    // Các danh sách công khai chỉ hiện nhà đang cho thuê (status = 'ACTIVE');
    // danh sách nhà của chính chủ nhà (getAllHouseOfUser) vẫn hiện tất cả
    @Query(value = "select * from house where status = 'ACTIVE'",
            countQuery = "select count(*) from house where status = 'ACTIVE'",
            nativeQuery = true)
    Page<House> getAllHousePage(Pageable pageable);

    @Query(value = "select * from house WHERE status = 'ACTIVE' and (province like CONCAT('%', :searchText, '%') or district like CONCAT('%', :searchText, '%') or address like CONCAT('%', :searchText, '%') or price like CONCAT('%', :searchText, '%'))",
            countQuery = "select count(*) from house WHERE status = 'ACTIVE' and (province like CONCAT('%', :searchText, '%') or district like CONCAT('%', :searchText, '%') or address like CONCAT('%', :searchText, '%') or price like CONCAT('%', :searchText, '%'))",
            nativeQuery = true)
    Page<House> getAllHousePage(Pageable pageable, String searchText);

    // So khớp đúng tên quận ("Quận 1" không ra "Quận 10"); province để phân biệt huyện trùng tên, null = mọi tỉnh
    @Query(value = "select * from house WHERE status = 'ACTIVE' and district = :district and (:province is null or province = :province) order by created_at desc, id desc",
            countQuery = "select count(*) from house WHERE status = 'ACTIVE' and district = :district and (:province is null or province = :province)",
            nativeQuery = true)
    Page<House> getAllHousePageByDistrict(Pageable pageable, String district, String province);

    @Query(value = "select * from house WHERE id_user = :idUser order by created_at desc, id desc", nativeQuery = true)
    Page<House> getAllHouseOfUser(Pageable pageable, Long idUser);

    @Query(value = "select * from house WHERE status = 'ACTIVE' and district = :district and (:province is null or province = :province) order by created_at desc, id desc limit 10", nativeQuery = true)
    List<House> getTenNewestByDistrict(String district, String province);

    @Query("SELECT new com.example.testspringweb.dto.CountAddress(h.ward, '', '', COUNT(h)) FROM House h WHERE h.district = :district AND (:province IS NULL OR h.province = :province) AND h.status = 'ACTIVE' GROUP BY h.ward")
    List<CountAddress> getAllWardByDistrictAndCount(String district, String province);

    @Query("SELECT new com.example.testspringweb.dto.CountAddress('', h.district, h.province, COUNT(h)) FROM House h WHERE h.status = 'ACTIVE' GROUP BY h.province, h.district")
    List<CountAddress> getAllDistrictAndCount();

    // Khóa dòng nhà cho tới hết transaction (dùng khi đặt thuê)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select h from House h where h.id = :id")
    Optional<House> findByIdForUpdate(Long id);

    @Query(value = "select * from house where status = 'ACTIVE' order by price desc, id desc limit 5", nativeQuery = true)
    List<House> getFiveMostExpensive();

    List<House> getAllByIdIn(List<Long> idList);
}


