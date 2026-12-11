package org.example.userauthserviceoct2026evening.controllers;

import org.example.userauthserviceoct2026evening.dtos.UserDto;
import org.example.userauthserviceoct2026evening.models.Role;
import org.example.userauthserviceoct2026evening.models.User;
import org.example.userauthserviceoct2026evening.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;


    @GetMapping("/{userId}")
    public UserDto geUserBasedOnId(@PathVariable Long userId) {
      User user = userService.getUserById(userId);
      return from(user);
    }


    private UserDto from(User user) {
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setName(user.getName());
        userDto.setEmail(user.getEmail());
        List<String> roles=  new ArrayList<>();
        for(Role role :user.getRoles()) {
            roles.add(role.getValue());
        }

        userDto.setRoles(roles);
        return userDto;
    }
}
