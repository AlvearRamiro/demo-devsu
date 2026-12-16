package com.devsu.demo.customer.infrastructure.persistence.jpa.entity;

import com.devsu.demo.customer.domain.enums.Gender;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "person")
public class PersonEntity {

    @Id
    private UUID id;

    @Column(name = "id_number")
    private String idNumber;

    private String name;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private int age;

    private String address;

    private String phone;

    protected PersonEntity() {
        // Required by JPA
    }

    public PersonEntity(
            UUID id, String idNumber, String name, Gender gender, int age, String address, String phone) {
        this.id = id;
        this.idNumber = idNumber;
        this.name = name;
        this.gender = gender;
        this.age = age;
        this.address = address;
        this.phone = phone;
    }

    public UUID getId() {
        return id;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public String getName() {
        return name;
    }

    public Gender getGender() {
        return gender;
    }

    public int getAge() {
        return age;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }
}
