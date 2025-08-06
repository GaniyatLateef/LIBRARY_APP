package com.library.libraryApp.controller;

import com.library.libraryApp.dto.AddressDto;
import com.library.libraryApp.service.AddressService;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("api/addresses")
public class AddressController {

    private static final Logger logger = LoggerFactory.getLogger(AddressController.class);

    private final AddressService addressService;

    @PostMapping("createAddress")
    //URL: http://localhost:8080/api/addresses/createAddress
    public ResponseEntity<AddressDto> addAddress(@RequestBody AddressDto addressDto) {
        logger.info("creating an address");
        AddressDto savedAddressDto = addressService.createAddress(addressDto);
        return new ResponseEntity<>(savedAddressDto, HttpStatus.CREATED);
    }

    @GetMapping("listAll")
    //URL: http://localhost:8080/api/addresses/listAll
    public ResponseEntity<List<AddressDto>> getAllAddresses() {
        logger.info("getting all addresses");
      List<AddressDto> allAddresses = addressService.getAllAddress();
      return new ResponseEntity<>(allAddresses, HttpStatus.OK);
    }

    @GetMapping("{id}")
    // URL: http://localhost:8080/api/addresses/1
    public ResponseEntity<AddressDto> getAddressById(@PathVariable Long id) {
        logger.info("getting an address by id");
        AddressDto addressDto = addressService.getAddressById(id);
        return new ResponseEntity<>(addressDto, HttpStatus.OK);
    }

    @PutMapping("updateAddress/{id}")
   //URL:  http://localhost:8080/api/addresses/updateAddress/1
    public ResponseEntity<AddressDto> updateAddress(@PathVariable Long id, @RequestBody AddressDto addressDto) {
        logger.info("updating an address");
        addressDto.setId(id);
        AddressDto updatedAddress = addressService.updateAddress(addressDto);
        return new ResponseEntity<>(updatedAddress, HttpStatus.OK);
    }

    @DeleteMapping("deleteAddress/{id}")
    //URL:  http://localhost:8080/api/addresses/deleteAddress/2
    public ResponseEntity<String> deleteAddress(@PathVariable Long id) {
        logger.info("deleting an address");
        addressService.deleteAddress(id);
        return new ResponseEntity<>("Address successfully deleted", HttpStatus.OK);
    }


}
