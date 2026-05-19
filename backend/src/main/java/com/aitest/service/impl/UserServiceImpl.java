package com.aitest.service.impl;

import com.aitest.dto.LoginRequest;
import com.aitest.dto.LoginResponse;
import com.aitest.entity.User;
import com.aitest.mapper.UserMapper;
import com.aitest.service.UserService;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userMapper.findByUsername(request.getUsername());
        if (user == null) {
            return LoginResponse.fail("用户名或密码错误");
        }
        if (!BCrypt.checkpw(request.getPassword(), user.getPassword())) {
            return LoginResponse.fail("用户名或密码错误");
        }
        return LoginResponse.ok(user.getUsername());
    }
}
