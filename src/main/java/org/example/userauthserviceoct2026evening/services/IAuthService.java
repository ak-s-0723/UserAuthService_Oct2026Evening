package org.example.userauthserviceoct2026evening.services;

import org.example.userauthserviceoct2026evening.models.User;

public interface IAuthService {
    User signup(String name,String email,String password,String phoneNumber);

    User login(String email,String password);
}
