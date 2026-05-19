package com.aitest.service;

import com.aitest.dto.LoginRequest;
import com.aitest.dto.LoginResponse;

public interface UserService {
    LoginResponse login(LoginRequest request);
}
