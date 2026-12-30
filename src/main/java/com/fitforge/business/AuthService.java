package com.fitforge.business;

import com.fitforge.business.dto.create.LoginRequest;
import com.fitforge.business.dto.retrieve.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
