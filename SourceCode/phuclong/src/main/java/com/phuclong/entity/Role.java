
package com.phuclong.entity;

import jakarta.persistence.*;

@Embeddable
public class Role {

    @Transient
    private Integer roleId;

    @Column(name = "Role", nullable = false, length = 20)
    private String roleName;

    @Transient
    private String description;

    // Constructor mặc định
    public Role() {
    }

    // Getters và Setters
    public Integer getRoleId() {
        return roleId;
    }

    public void setRoleId(Integer roleId) {
        this.roleId = roleId;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
