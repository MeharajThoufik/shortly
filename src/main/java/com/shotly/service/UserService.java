package com.shotly.service;

import com.shotly.dto.UrlResponseDTO;
import com.shotly.dto.UserRequestDTO;
import com.shotly.dto.UserResponseDTO;
import com.shotly.entity.Url;
import com.shotly.entity.User;
import com.shotly.exception.UserNotFoundException;
import com.shotly.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    //Get all user
    public List<UserResponseDTO> getAllUsers(){
        return userRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    //Get user by ID
    public UserResponseDTO getUserById(Long id){
        return toDTO(userRepository.findById(id).orElseThrow(()->new UserNotFoundException(id)));
    }

    //Create User
    public UserResponseDTO createUser(UserRequestDTO request){
        User user=toEntity(request);
        User saved=userRepository.save(user);
        return toDTO(saved);
    }

    public UserResponseDTO toDTO(User user){
        UserResponseDTO response=new UserResponseDTO();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        return response;
    }

    public UrlResponseDTO toUrlDto(Url url){
        UrlResponseDTO response=new UrlResponseDTO();
        response.setLongUrl(url.getLongUrl());
        response.setShortCode(url.getShortCode());
        return response;
    }

    public User toEntity(UserRequestDTO request){
        User user=new User();
        user.setEmail(request.getEmail());
        user.setName(request.getName());
        return user;
    }
}
