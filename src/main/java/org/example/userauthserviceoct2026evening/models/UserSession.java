package org.example.userauthserviceoct2026evening.models;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
public class UserSession extends BaseModel {
    private String token;

    private Long expiry;

    @ManyToOne
    private User user;
}

//1           1
//session    user
//M            1
//
//M  sessions  :  1 user
