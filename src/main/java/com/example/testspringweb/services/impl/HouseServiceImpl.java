package com.example.testspringweb.services.impl;

import com.example.testspringweb.common.CommonConstant;
import com.example.testspringweb.common.HouseConstant;
import com.example.testspringweb.dto.CountAddress;
import com.example.testspringweb.exption.InvalidException;
import com.example.testspringweb.models.Category;
import com.example.testspringweb.models.House;
import com.example.testspringweb.models.User;
import com.example.testspringweb.repository.CategoryRepository;
import com.example.testspringweb.repository.HouseRepository;
import com.example.testspringweb.repository.UserRepository;
import com.example.testspringweb.services.HouseService;
import org.apache.commons.lang3.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Service
@RequiredArgsConstructor
public class HouseServiceImpl implements HouseService {

    private final HouseRepository houseRepository;

    private final CategoryRepository categoryRepository;

    private final UserRepository userRepository;

    @Override
    public Page<House> getAllHousePage(Pageable pageable, String searchText) {
        if (StringUtils.isEmpty(searchText)) {
            return houseRepository.getAllHousePage(pageable);
        } else {
            searchText = searchText.trim();
            return houseRepository.getAllHousePage(pageable, searchText);
        }
    }

    @Override
    public Page<House> getAllHousePageByDistrict(Pageable pageable, String district, String province) {
        district = district == null ? "" : district.trim();
        return houseRepository.getAllHousePageByDistrict(pageable, district, StringUtils.trimToNull(province));
    }

    @Override
    public Page<House> getAllHouseOfUser(Pageable pageable, Long idUser) {
        return houseRepository.getAllHouseOfUser(pageable, idUser);
    }

    @Override
    public House getDetailHouse(Long idHouse) {
        Optional<House> houseOptional = houseRepository.findById(idHouse);
        if (houseOptional.isEmpty()) {
            throw new InvalidException("Invalid house");
        }
        return houseOptional.get();
    }

    @Override
    public List<House> getAllHouseByDistrict(String district, String province) {
        return houseRepository.getTenNewestByDistrict(district, StringUtils.trimToNull(province));
    }

    @Override
    public House createHouse(House houseRequest) {
        Long idCategory = houseRequest.getCategoryId();
        Long idUser = houseRequest.getIdUser();
        if (idCategory == null) {
            throw new InvalidException("Vui lòng chọn thể loại nhà");
        }
        Optional<Category> categoryOptional = categoryRepository.findById(idCategory);
        if (categoryOptional.isEmpty()) {
            throw new InvalidException("Thể loại nhà không tồn tại");
        }
        Optional<User> userOptional = userRepository.findById(idUser);
        if (userOptional.isEmpty()) {
            throw new InvalidException("Invalid user");
        }
        normalizeTitleAndAddress(houseRequest);
        houseRequest.setUsername(userOptional.get().getUsername());
        houseRequest.setCreatedAt(new Date());
        houseRequest.setStatus(CommonConstant.ACTIVE);
        return houseRepository.save(houseRequest);
    }

    /** Bỏ khoảng trắng thừa rồi mới kiểm tra: tiêu đề toàn dấu cách không lọt qua @Size, địa chỉ không được để trống */
    private void normalizeTitleAndAddress(House house) {
        String title = StringUtils.trimToEmpty(house.getTitle());
        if (title.length() < 5 || title.length() > 100) {
            throw new InvalidException("Tiêu đề phải từ 5 đến 100 kí tự");
        }
        String address = StringUtils.trimToEmpty(house.getAddress());
        if (address.isEmpty()) {
            throw new InvalidException("Địa chỉ không được để trống");
        }
        house.setTitle(title);
        house.setAddress(address);
    }

    @Override
    public House updateHouse(House house, Long idHouse) {
        House existing = getDetailHouse(idHouse);
        if (house.getCategoryId() != null && categoryRepository.findById(house.getCategoryId()).isEmpty()) {
            throw new InvalidException("Invalid category");
        }
        normalizeTitleAndAddress(house);
        existing.setTitle(house.getTitle());
        existing.setAddress(house.getAddress());
        existing.setPrice(house.getPrice());
        existing.setNumberOfBedrooms(house.getNumberOfBedrooms());
        existing.setNumberOfBathrooms(house.getNumberOfBathrooms());
        existing.setAcreage(house.getAcreage());
        existing.setDescription(house.getDescription());
        if (house.getCategoryId() != null) existing.setCategoryId(house.getCategoryId());
        if (house.getWithGarden() != null) existing.setWithGarden(house.getWithGarden());
        existing.setUpdatedAt(new Date());
        return houseRepository.save(existing);
    }

    @Override
    public House updateHouseStatus(Long houseId, String status) {
        House house = getDetailHouse(houseId);
        List<String> listStatus = Arrays.asList(HouseConstant.ACTIVE, HouseConstant.INACTIVE, HouseConstant.PENDING);
        if (!listStatus.contains(status)) {
            throw new InvalidException("Invalid status");
        }
        house.setStatus(status);
        house.setUpdatedAt(new Date());
        return houseRepository.save(house);
    }

    @Override
    public List<CountAddress> getAllWardByDistrictAndCount(String district, String province) {
        List<CountAddress> countAddresses = houseRepository.getAllWardByDistrictAndCount(district, StringUtils.trimToNull(province));
        if (CollectionUtils.isEmpty(countAddresses)) countAddresses = new ArrayList<>();
        return countAddresses;
    }

    @Override
    public List<CountAddress> getAllDistrictAndCount() {
        List<CountAddress> countAddresses = houseRepository.getAllDistrictAndCount();
        if (CollectionUtils.isEmpty(countAddresses)) countAddresses = new ArrayList<>();
        return countAddresses;
    }

    @Override
    public List<House> getFiveMostExpensive() {
        List<House> houseList = houseRepository.getFiveMostExpensive();
        if (CollectionUtils.isEmpty(houseList)) houseList = new ArrayList<>();
        return houseList;
    }
}
