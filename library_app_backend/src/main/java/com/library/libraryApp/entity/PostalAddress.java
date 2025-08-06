package com.library.libraryApp.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "postal_addresses")
@Data
public class PostalAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String streetNo;

    @Column(nullable = false)
    private String streetName;

    @Column(nullable = false)
    private String suburb;

    @Column(nullable = false)
    private String state;

    private String zipCode;

    @Column(nullable = false)
    private String country;

    private String additionalInfo;

}
