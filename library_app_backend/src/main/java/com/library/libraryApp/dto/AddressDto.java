package com.library.libraryApp.dto;

import lombok.Data;

@Data
public class AddressDto {
    private Long id;
    private String streetNo;
    private String streetName;
    private String suburb;
    private String state;
    private String zipCode;
    private String country;
    private String additionalInfo;
}
