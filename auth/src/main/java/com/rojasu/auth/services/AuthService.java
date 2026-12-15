package com.rojasu.auth.services;

import com.rojasu.auth.dto.LoginRequest;
import com.rojasu.auth.dto.TokenResponse;

public interface AuthService {

    TokenResponse autenticar(LoginRequest request) throws Exception;
}
