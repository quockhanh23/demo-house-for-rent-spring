package com.example.testspringweb.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DataLocation {
    private String id;
    private String name;
    private String provinceId;
    private String districtId;
}
