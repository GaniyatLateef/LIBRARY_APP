package com.library.libraryApp.dto;

import com.library.libraryApp.entity.PostalAddress;
import lombok.Data;

import java.time.LocalDate;

@Data
public class MemberDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String dateOfBirth;
    private AddressDto address;
    private String email;
    private String phone;
    private String membershipStarted;
    private String membershipEnded;
    private Boolean isActive;
    private String barcodeNumber;
}
