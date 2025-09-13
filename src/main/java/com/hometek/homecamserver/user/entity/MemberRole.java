package com.hometek.homecamserver.user.entity;

import org.springframework.security.core.GrantedAuthority;

public enum MemberRole implements GrantedAuthority {
  ROLE_ADMIN, ROLE_USER;

  public String getAuthority() {
    return name();
  }

}
