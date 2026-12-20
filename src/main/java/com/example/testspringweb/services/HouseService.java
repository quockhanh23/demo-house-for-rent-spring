package com.example.testspringweb.services;

import com.example.testspringweb.dto.CountAddress;
import com.example.testspringweb.models.House;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface HouseService {

    Page<House> getAllHousePage(Pageable pageable, String searchText);

    Page<House> getAllHousePageByDistrict(Pageable pageable, String district, String province);

    Page<House> getAllHouseOfUser(Pageable pageable, Long idUser);

    House getDetailHouse(Long idHouse);

    List<House> getAllHouseByDistrict(String district, String province);

    House createHouse(House house);

    House updateHouse(House house, Long idHouse);

    House updateHouseStatus(Long houseId, String status);

    List<CountAddress> getAllWardByDistrictAndCount(String district, String province);

    List<CountAddress> getAllDistrictAndCount();

    List<House> getFiveMostExpensive();

}
