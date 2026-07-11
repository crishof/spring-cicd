package com.crishof.cicd.service;

import com.crishof.cicd.dto.UserRequest;
import com.crishof.cicd.dto.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse create(UserRequest request);

    UserResponse findById(Long id);

    List<UserResponse> findAll();
}
