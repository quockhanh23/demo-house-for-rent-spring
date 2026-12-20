package com.example.testspringweb.controller;

import com.example.testspringweb.dto.CountAddress;
import com.example.testspringweb.models.House;
import com.example.testspringweb.services.CommonService;
import com.example.testspringweb.services.HouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/houses")
@RequiredArgsConstructor
public class HouseController {

    private final HouseService houseService;

    private final CommonService commonService = new CommonService();

    @GetMapping("/getAllPage")
    public ResponseEntity<Object> getAllHousePage(@RequestParam(defaultValue = "0", required = false) int page,
                                                  @RequestParam(defaultValue = "10", required = false) int size,
                                                  @RequestParam(defaultValue = "id", required = false) String sortBy,
                                                  @RequestParam(defaultValue = "desc", required = false) String direction,
                                                  @RequestParam(required = false) String searchText) {
        if (sortBy.equals("")) sortBy = "id";
        if (direction.equals("")) direction = "desc";
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        if (!sortBy.equals("id")) sort = sort.and(Sort.by("id").descending());
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<House> housePage = houseService.getAllHousePage(pageable, searchText);
        return new ResponseEntity<>(housePage, HttpStatus.OK);
    }

    @GetMapping("/getAllHousePageByDistrict")
    public ResponseEntity<Object> getAllHousePageByDistrict(@RequestParam(defaultValue = "0", required = false) int page,
                                                            @RequestParam(defaultValue = "10", required = false) int size,
                                                            @RequestParam(required = false) String searchText,
                                                            @RequestParam(required = false) String province) {
        Pageable pageable = PageRequest.of(page, size);
        Page<House> housePage = houseService.getAllHousePageByDistrict(pageable, searchText, province);
        return new ResponseEntity<>(housePage, HttpStatus.OK);
    }

    @GetMapping("/getAllHouseOfUser")
    public ResponseEntity<Object> getAllHouseOfUser(@RequestParam(defaultValue = "0", required = false) int page,
                                                    @RequestParam(defaultValue = "10", required = false) int size,
                                                    @RequestParam Long idUser) {
        Pageable pageable = PageRequest.of(page, size);
        Page<House> housePage = houseService.getAllHouseOfUser(pageable, idUser);
        return new ResponseEntity<>(housePage, HttpStatus.OK);
    }

    @GetMapping("/getAllHouseByDistrict")
    public ResponseEntity<Object> getAllHouseByDistrict(@RequestParam String district,
                                                        @RequestParam(required = false) String province) {
        List<House> house = houseService.getAllHouseByDistrict(district, province);
        return new ResponseEntity<>(house, HttpStatus.OK);
    }

    @GetMapping("/getDetailHouse")
    public ResponseEntity<Object> getDetailHouse(@RequestParam Long idHouse) {
        House house = houseService.getDetailHouse(idHouse);
        return new ResponseEntity<>(house, HttpStatus.OK);
    }

    @GetMapping("/getAllWardByDistrictAndCount")
    public ResponseEntity<Object> getAllWardByDistrictAndCount(@RequestParam String address,
                                                               @RequestParam(required = false) String province) {
        List<CountAddress> house = houseService.getAllWardByDistrictAndCount(address, province);
        return new ResponseEntity<>(house, HttpStatus.OK);
    }

    @GetMapping("/getAllDistrictAndCount")
    public ResponseEntity<Object> getAllDistrictAndCount() {
        List<CountAddress> house = houseService.getAllDistrictAndCount();
        return new ResponseEntity<>(house, HttpStatus.OK);
    }

    @GetMapping("/topMostExpensive")
    public ResponseEntity<Object> topMostExpensive() {
        List<House> house = houseService.getFiveMostExpensive();
        return new ResponseEntity<>(house, HttpStatus.OK);
    }

    @PostMapping("/createHouse")
    public ResponseEntity<Object> createHouse(@RequestBody @Valid House house, BindingResult errors) {
        commonService.validateInput(errors);
        return new ResponseEntity<>(houseService.createHouse(house), HttpStatus.CREATED);
    }

    @PutMapping("/updateHouse")
    public ResponseEntity<Object> updateHouse(@RequestBody @Valid House houseRequest, BindingResult errors,
                                              @RequestParam Long idHouse) {
        commonService.validateInput(errors);
        House house = houseService.updateHouse(houseRequest, idHouse);
        return new ResponseEntity<>(house, HttpStatus.OK);
    }

    @PutMapping("/updateStatusHouse")
    public ResponseEntity<Object> updateStatusHouse(@RequestParam Long idHouse, @RequestParam String status) {
        House house = houseService.updateHouseStatus(idHouse, status);
        return new ResponseEntity<>(house, HttpStatus.OK);
    }
}
