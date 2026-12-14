package org.example.userauthserviceoct2026evening.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.MacAlgorithm;
import org.antlr.v4.runtime.misc.Pair;
import org.example.userauthserviceoct2026evening.clients.KafkaProducerClient;
import org.example.userauthserviceoct2026evening.dtos.EmailDto;
import org.example.userauthserviceoct2026evening.exceptions.IncorrectPasswordException;
import org.example.userauthserviceoct2026evening.exceptions.UserAlreadyExistsException;
import org.example.userauthserviceoct2026evening.exceptions.UserNotRegisteredException;
import org.example.userauthserviceoct2026evening.models.Role;
import org.example.userauthserviceoct2026evening.models.User;
import org.example.userauthserviceoct2026evening.models.UserSession;
import org.example.userauthserviceoct2026evening.repos.RoleRepo;
import org.example.userauthserviceoct2026evening.repos.UserRepo;
import org.example.userauthserviceoct2026evening.repos.UserSessionRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.*;

@Service
public class AuthService implements IAuthService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private RoleRepo roleRepo;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private SecretKey secretKey;

    @Autowired
    private UserSessionRepo userSessionRepo;

    @Autowired
    private KafkaProducerClient kafkaProducerClient;

    @Autowired
    private ObjectMapper objectMapper;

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
        user.setPassword(bCryptPasswordEncoder.encode(password)); //BCryptPasswordEncoder will be used here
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

        //Add message into kafka
        EmailDto emailDto = new EmailDto();
        emailDto.setTo(email);
        emailDto.setFrom("anuragonhiring@gmail.com");
        emailDto.setSubject("Welcome to Scaler Academy");
        emailDto.setBody("Have a good learning experience");

        try {
            kafkaProducerClient.addMessageToKafka("signup",
                    objectMapper.writeValueAsString(emailDto));
        }catch (JsonProcessingException exception) {
            throw new RuntimeException(exception.getMessage());
        }

        return userRepo.save(user);
     }

    @Override
    public Pair<User,String> login(String email, String password) {
        Optional<User> userOptional = userRepo.findByEmail(email);
        if (userOptional.isEmpty()) {
           throw new UserNotRegisteredException("Please signup first");
        }

        User user = userOptional.get();
        //if(!password.equals(user.getPassword())) {
        if(!bCryptPasswordEncoder.matches(password,user.getPassword())) {
            throw new IncorrectPasswordException("Please type correct password");
        }

        //Generation of JWT
        Map<String,Object> claims = new HashMap<>();
        claims.put("user_id",user.getId());
        claims.put("generated_by","scaler");
        Long currentTime = System.currentTimeMillis();
        claims.put("iat",currentTime);
        claims.put("exp",currentTime+30000);
        List<String> roles = new ArrayList<>();
        for(Role role : user.getRoles()) {
            roles.add(role.getValue());
        }
        claims.put("access",roles);

//        MacAlgorithm algorithm = Jwts.SIG.HS256;
//        SecretKey secretKey = algorithm.key().build();
        String token = Jwts.builder().claims(claims).signWith(secretKey).compact();

        UserSession userSession = new UserSession();
        userSession.setToken(token);
        userSession.setUser(user);
        userSession.setExpiry(currentTime+30000);
        userSessionRepo.save(userSession);

        return new Pair<>(user,token);
    }


    //https://github.com/ak-s-0723/UserAuthService_Aug2026/commit/7ad4048ac9b1b9a5aec52dea511de28b436bf184
    public Boolean validateToken(String token) {
       Optional<UserSession> optionalUserSession = userSessionRepo.findByToken(token);

       if(optionalUserSession.isEmpty()) {
           return false;
       }

       UserSession userSession = optionalUserSession.get();

        System.out.println("expiry = "+ userSession.getExpiry());
        System.out.println("current Time = "+ System.currentTimeMillis());

       if (System.currentTimeMillis() > userSession.getExpiry()) {
           return false;
       }

       return true;
    }
}
