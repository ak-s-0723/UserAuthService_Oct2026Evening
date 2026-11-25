package org.example.userauthserviceoct2026evening.services;

import org.example.userauthserviceoct2026evening.exceptions.IncorrectPasswordException;
import org.example.userauthserviceoct2026evening.exceptions.UserAlreadyExistsException;
import org.example.userauthserviceoct2026evening.exceptions.UserNotRegisteredException;
import org.example.userauthserviceoct2026evening.models.Role;
import org.example.userauthserviceoct2026evening.models.User;
import org.example.userauthserviceoct2026evening.repos.RoleRepo;
import org.example.userauthserviceoct2026evening.repos.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AuthService implements IAuthService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private RoleRepo roleRepo;

    @Override
    public User signup(String name, String email, String password, String phoneNumber) {
        Optional<User> userOptional = userRepo.findByEmail(email);
        if (userOptional.isPresent()) {
           throw new UserAlreadyExistsException("Please use different emailId");
        }

        userOptional = userRepo.findByPhoneNumber(phoneNumber);
        if (userOptional.isPresent()) {
            throw new UserAlreadyExistsException("Please use different phone number");
        }

        User user = new User();
        user.setPassword(password); //BCryptPasswordEncoder will be used here
        user.setPhoneNumber(phoneNumber);
        user.setName(name);
        user.setEmail(email);

        Role role = null;
        Optional<Role> optionalRole = roleRepo.findByValue("NON_ADMIN");
        if (optionalRole.isPresent()) {
            role = optionalRole.get();
        } else {
            role = new Role();
            role.setValue("NON_ADMIN");
            roleRepo.save(role);
        }

        List<Role> roles = new ArrayList<>();
        roles.add(role);
        user.setRoles(roles);


        return userRepo.save(user);
     }

    @Override
    public User login(String email, String password) {
        Optional<User> userOptional = userRepo.findByEmail(email);
        if (userOptional.isEmpty()) {
           throw new UserNotRegisteredException("Please signup first");
        }

        User user = userOptional.get();
        if(!password.equals(user.getPassword())) {
            throw new IncorrectPasswordException("Please type correct password");
        }

        //Generation of JWT

        return user;
    }
}
