package com.example.testspringweb.controller;

import com.example.testspringweb.services.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/address")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @GetMapping("/getAllProvince")
    public ResponseEntity<Object> getAllProvince() {
        return new ResponseEntity<>(addressService.getAllProvince(), HttpStatus.OK);
    }

    @GetMapping("/getAllDistrict")
    public ResponseEntity<Object> getAllDistrict(@RequestParam String idProvince,
                                                 @RequestParam(required = false) String query) {
        return new ResponseEntity<>(addressService.getAllDistrict(idProvince, query), HttpStatus.OK);
    }

    @GetMapping("/getAllWard")
    public ResponseEntity<Object> getAllWard(@RequestParam String districtId,
                                             @RequestParam(required = false) String query) {
        return new ResponseEntity<>(addressService.getAllWard(districtId, query), HttpStatus.OK);
    }
}
