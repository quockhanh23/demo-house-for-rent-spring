package com.example.testspringweb.services;

import com.example.testspringweb.dto.LocationDTO;

public interface AddressService {

    LocationDTO getAllProvince();

    LocationDTO getAllDistrict(String idProvince, String query);

    LocationDTO getAllWard(String districtId, String query);
}
