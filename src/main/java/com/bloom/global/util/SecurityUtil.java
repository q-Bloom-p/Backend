package com.bloom.global.util;

import com.bloom.global.apiPayLoad.code.CommonErrorCode;
import com.bloom.global.apiPayLoad.exception.GeneralException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SecurityUtil {

    public static Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Long userId)) {
            throw new GeneralException(CommonErrorCode.UNAUTHORIZED);
        }
        return userId;
    }
}
