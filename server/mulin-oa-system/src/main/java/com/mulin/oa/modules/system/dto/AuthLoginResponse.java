package com.mulin.oa.modules.system.dto;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthLoginResponse {

    private String token;
    private UserProfileDto userInfo;
    private List<String> roleCodes;
}
