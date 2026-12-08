package com.microfinance.lending.dto;

import com.microfinance.lending.enums.Role;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class UserUpdateRequest {
    private String name;
    private String mobile;
    private String email;

    @NotNull(message = "Role is required")
    private Role role;

    private boolean active;
    private UUID branchId;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public UUID getBranchId() { return branchId; }
    public void setBranchId(UUID branchId) { this.branchId = branchId; }
}
