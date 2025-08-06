package com.library.libraryApp.dto_entity_mapper;

import com.library.libraryApp.dto.AddressDto;
import com.library.libraryApp.entity.PostalAddress;

public class AddressMapper {
    //method to map entity to dto;
    public static AddressDto mapToAddressDto(PostalAddress postalAddress) {
        AddressDto addressDto = new AddressDto();
        addressDto.setId(postalAddress.getId());
        addressDto.setStreetNo(postalAddress.getStreetNo());
        addressDto.setStreetName(postalAddress.getStreetName());
        addressDto.setSuburb(postalAddress.getSuburb());
        addressDto.setState(postalAddress.getState());
        addressDto.setZipCode(postalAddress.getZipCode());
        addressDto.setCountry(postalAddress.getCountry());
        addressDto.setAdditionalInfo(postalAddress.getAdditionalInfo());
        return addressDto;
    }

    //method to map dto to entity
    public static PostalAddress mapToPostalAddressEntity(AddressDto addressDto) {
        PostalAddress postalAddress = new PostalAddress();
        //postalAddress.setId(addressDto.getId());
        postalAddress.setStreetNo(addressDto.getStreetNo());
        postalAddress.setStreetName(addressDto.getStreetName());
        postalAddress.setSuburb(addressDto.getSuburb());
        postalAddress.setState(addressDto.getState());
        postalAddress.setZipCode(addressDto.getZipCode());
        postalAddress.setCountry(addressDto.getCountry());
        postalAddress.setAdditionalInfo(addressDto.getAdditionalInfo());
        return postalAddress;
    }
}
