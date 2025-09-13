package com.hometek.homecamserver.user.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class MemberResDto {
    private String userId;
    private String userName;
    private String password;
    private String role;  // Enum이나 String 사용 가능, 폼에서 제출된 정확한 필드 이름과 일치해야 함
}
