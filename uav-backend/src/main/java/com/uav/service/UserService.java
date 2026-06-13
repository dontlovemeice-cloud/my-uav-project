package com.uav.service;

import com.uav.entity.User;

public interface UserService {

    User findByUsername(String username);
}
