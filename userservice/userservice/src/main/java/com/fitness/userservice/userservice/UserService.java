package com.fitness.userservice.userservice;


import com.fitness.userservice.UserRepository;
import com.fitness.userservice.dto.RegisterRequest;
import com.fitness.userservice.dto.UserResponse;
import com.fitness.userservice.models.User;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class UserService {

    private UserRepository userRepository;
    public UserResponse register(RegisterRequest request){

        if(userRepository.existsByEmail(request.getEmail())){
                throw new RuntimeException("Email already exists");
        }
        User user=new User();
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPassword(request.getPassword());

        User savedUser=userRepository.save(user);
        UserResponse userResponse=new UserResponse();
        userResponse.setId(savedUser.getId());
        userResponse.setCreatedAt(savedUser.getCreatedAt());
        userResponse.setUpdatedAt(savedUser.getUpdatedAt());
        userResponse.setEmail(savedUser.getEmail());
        userResponse.setFirstName(savedUser.getFirstName());
        userResponse.setLastName(savedUser.getLastName());
        userResponse.setPassword(savedUser.getPassword());

        return userResponse;
    }

    public UserResponse getUserProfile(String userId) {
        User user=userRepository.findById(String.valueOf(userId)).orElseThrow(()->new RuntimeException("User not found"));
        UserResponse userResponse=new UserResponse();
        userResponse.setId(user.getId());
        userResponse.setCreatedAt(user.getCreatedAt());
        userResponse.setUpdatedAt(user.getUpdatedAt());
        userResponse.setEmail(user.getEmail());
        userResponse.setFirstName(user.getFirstName());
        userResponse.setLastName(user.getLastName());
        userResponse.setPassword(user.getPassword());
        return userResponse;
    }

    public List<UserResponse> getAllUser() {
        List<User> user= userRepository.findAll();
        List<UserResponse> userResponse=new ArrayList<>();
        for (User u : user) {
            userResponse.add(new UserResponse(
                    u.getId(),
                    u.getEmail(),
                    u.getPassword(),
                    u.getFirstName(),
                    u.getLastName(),
                    u.getCreatedAt(),
                    u.getUpdatedAt()
            ));
        }
        return userResponse;
    }


    public Boolean existByUserId(String userId) {
        log.info("UserValidationService.validateuser",userId);
        return userRepository.existsById(userId);
    }
}
