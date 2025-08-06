package com.library.libraryApp.service;

import com.library.libraryApp.dto.AddressDto;

import java.util.List;

public interface AddressService {

    AddressDto createAddress(AddressDto addressDto);

    List<AddressDto> getAllAddress();

    AddressDto getAddressById(Long id);

    AddressDto updateAddress(AddressDto addressDto);

    void deleteAddress(Long id);
}
