package com.library.libraryApp.service.implementation;

import com.library.libraryApp.dto.AddressDto;
import com.library.libraryApp.dto_entity_mapper.AddressMapper;
import com.library.libraryApp.entity.PostalAddress;
import com.library.libraryApp.exception.ResourceNotFoundException;
import com.library.libraryApp.repository.AddressRepository;
import com.library.libraryApp.service.AddressService;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class AddressServiceImpl implements AddressService {

    private static final Logger logger = LoggerFactory.getLogger(AddressServiceImpl.class);

    private final AddressRepository addressRepository;

    /*
     * CRUD = Create, Read, Update, Delete
     * C = POST request
     * R = GET request
     * U = PUT or PATCH request //PUT for multiple field update, PATCH for single field update
     * D = DELETE request
     **/

    @Override
    public AddressDto createAddress(AddressDto addressDto) {
        logger.info("Create Address: {}", addressDto);
        PostalAddress postalAddress = AddressMapper.mapToPostalAddressEntity(addressDto);
        postalAddress = addressRepository.save(postalAddress); //save entity to DB
        logger.info("Address saved to DB: {}", postalAddress);
        return AddressMapper.mapToAddressDto(postalAddress);
    }

    @Override
    public List<AddressDto> getAllAddress() {
        logger.info("Get All Addresses");
        List<PostalAddress> postalAddresses = addressRepository.findAll();
        return postalAddresses.stream()
            .map(AddressMapper::mapToAddressDto)
            .collect(Collectors.toList());
    }

    @Override
    public AddressDto getAddressById(Long id) {
        logger.info("Get Address by ID: {}", id);
        //Optional<PostalAddress> optionalPostalAddress = addressRepository.findById(id);
        //PostalAddress postalAddress = optionalPostalAddress.get();
        PostalAddress postalAddress = addressRepository.findById(id).orElseThrow(
            () -> new ResourceNotFoundException("PostalAddress", "ID", id));
        return AddressMapper.mapToAddressDto(postalAddress);
    }

    @Override
    public AddressDto updateAddress(AddressDto addressDto) {
        logger.info("Update Address: {}", addressDto);

        //1. find existing address by id
        Optional<PostalAddress> optionalPostalAddress = addressRepository.findById(addressDto.getId());
        PostalAddress addressToUpdate = optionalPostalAddress.orElseThrow(
            () -> new ResourceNotFoundException("PostalAddress", "ID", addressDto.getId()));
        logger.info("find an address by ID: {}", addressDto.getId());


        //2. do partial update of the address (only non-null fields)
        updateAddressEntityFromDto(addressToUpdate, addressDto);
        logger.info("Update Address partially: {}{}", addressToUpdate, addressDto);


        //3. save updated address in the DB
        PostalAddress updatedAddress = addressRepository.save(addressToUpdate);
        logger.info("Updated Address successfully saved to DB: {}", addressToUpdate);

        //4.return address DTO using mapper
        return AddressMapper.mapToAddressDto(updatedAddress);
    }

    @Override
    public void deleteAddress(Long id) {
        logger.info("Delete Address by ID: {}", id);
        if (!addressRepository.existsById(id)) {
            throw new ResourceNotFoundException("Address", "ID", id);
        }
        addressRepository.deleteById(id);

    }

    public void updateAddressEntityFromDto(PostalAddress addressToUpdate, AddressDto addressDto) {
        if (addressDto.getStreetNo() != null) addressToUpdate.setStreetNo(addressDto.getStreetNo());
        if (addressDto.getStreetName() != null) addressToUpdate.setStreetName(addressDto.getStreetName());
        if (addressDto.getSuburb() != null) addressToUpdate.setSuburb(addressDto.getSuburb());
        if (addressDto.getState() != null) addressToUpdate.setState(addressDto.getState());
        if (addressDto.getZipCode() != null) addressToUpdate.setZipCode(addressDto.getZipCode());
        if (addressDto.getCountry() != null) addressToUpdate.setCountry(addressDto.getCountry());
        if (addressDto.getAdditionalInfo() != null) addressToUpdate.setAdditionalInfo(addressDto.getAdditionalInfo());
    }
}
