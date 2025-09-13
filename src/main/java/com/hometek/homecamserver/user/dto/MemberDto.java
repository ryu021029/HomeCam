package com.hometek.homecamserver.user.dto;

public class MemberDto {
    private String userId;
    private String userName;
    private String password;
    private String role;  // Enum이나 String 사용 가능, 폼에서 제출된 정확한 필드 이름과 일치해야 함

    // 기본 생성자
    public MemberDto() {
    }

    // Getter와 Setter
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
