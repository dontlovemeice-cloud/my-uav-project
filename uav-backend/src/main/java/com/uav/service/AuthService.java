package com.uav.service;

import com.uav.dto.LoginRequest;
import com.uav.dto.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    void logout(String token);
}
