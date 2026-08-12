package com.company.accountmanagement.util;

import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PasswordEncoder {

    public String encode(CharSequence rawPassword) {
        return BcryptUtil.bcryptHash(rawPassword.toString());
    }

    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        return BcryptUtil.matches(rawPassword.toString(), encodedPassword);
    }
}
