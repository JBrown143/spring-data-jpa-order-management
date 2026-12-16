package com.example.ordermanagement.entity;

// Imports the JPA annotations needed to map
// this Java class to a relational database table.
import jakarta.persistence.*;

// Tells Hibernate that this class represents
// an entity that can be stored in a database.
@Entity

// Specifies the name of the database table
// that Hibernate will automatically create.
@Table(name = "addresses")
public class Address {

    // ==========================================
    // INSTANCE VARIABLES
    // ==========================================

    // Identifies this field as the primary key.
    @Id

    // Allows the database to automatically
    // generate a unique ID for each address.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // These fields become columns inside
    // the addresses database table.
    private String street;
    private String city;
    private String state;
    private String zipCode;

    // ==========================================
    // NO-ARGUMENT CONSTRUCTOR
    // ==========================================

    // JPA requires a no-argument constructor
    // so Hibernate can create Address objects
    // when retrieving records from the database.
    public Address() {
    }

    // ==========================================
    // PARAMETERIZED CONSTRUCTOR
    // ==========================================

    // Allows us to create a new Address object
    // and initialize its fields immediately.
    //
    // We do not include id because the database
    // generates that value automatically.
    public Address(String street,
                   String city,
                   String state,
                   String zipCode) {

        this.street = street;
        this.city = city;
        this.state = state;
        this.zipCode = zipCode;
    }

    // ==========================================
    // GETTERS
    // ==========================================

    // Getters allow other classes to retrieve
    // the values of our private variables.

    public Long getId() {
        return id;
    }

    public String getStreet() {
        return street;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getZipCode() {
        return zipCode;
    }

    // ==========================================
    // TOSTRING METHOD
    // ==========================================

    // Converts an Address object into a readable
    // string when printed to the console.
    //
    // We only include basic fields to avoid
    // recursive references between entities.
    @Override
    public String toString() {

        return street + ", "
                + city + ", "
                + state + " "
                + zipCode;
    }
}