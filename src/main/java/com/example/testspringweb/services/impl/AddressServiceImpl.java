package com.example.testspringweb.services.impl;

import com.example.testspringweb.dto.DataLocation;
import com.example.testspringweb.dto.LocationDTO;
import com.example.testspringweb.services.AddressService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.stream.Stream;

/**
 * Tỉnh/huyện/xã đọc từ file data/locations.json (63 tỉnh, nguồn provinces.open-api.vn),
 * không phụ thuộc API bên ngoài. File giống src/assets/locations.json của frontend.
 */
@Service
public class AddressServiceImpl implements AddressService {

    private record District(String id, String name, List<String> wards) {
    }

    private record Province(String id, String name, List<District> districts) {
    }

    private final List<Province> provinces;

    public AddressServiceImpl(ObjectMapper objectMapper) throws IOException {
        try (InputStream inputStream = new ClassPathResource("data/locations.json").getInputStream()) {
            this.provinces = objectMapper.readValue(inputStream, new TypeReference<>() {
            });
        }
    }

    @Override
    public LocationDTO getAllProvince() {
        return toResponse(provinces.stream()
                .map(province -> new DataLocation(province.id(), province.name(), province.id(), null)), null);
    }

    @Override
    public LocationDTO getAllDistrict(String idProvince, String query) {
        return toResponse(provinces.stream()
                .filter(province -> province.id().equals(idProvince))
                .flatMap(province -> province.districts().stream())
                .map(district -> new DataLocation(district.id(), district.name(), idProvince, district.id())), query);
    }

    // Xã/phường chỉ có tên nên dùng luôn tên làm id
    @Override
    public LocationDTO getAllWard(String districtId, String query) {
        return toResponse(provinces.stream()
                .flatMap(province -> province.districts().stream()
                        .filter(district -> district.id().equals(districtId))
                        .flatMap(district -> district.wards().stream())
                        .map(ward -> new DataLocation(ward, ward, province.id(), districtId))), query);
    }

    private LocationDTO toResponse(Stream<DataLocation> locations, String query) {
        List<DataLocation> data = locations
                .filter(location -> StringUtils.isBlank(query)
                        || StringUtils.containsIgnoreCase(location.getName(), query.trim()))
                .toList();
        return new LocationDTO(data.size(), data, "success", null);
    }
}
