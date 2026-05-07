package com.splitsettle.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * Used when creating a new group via POST /api/groups
 * memberIds: list of user IDs to add to the group immediately
 */
@Data
public class CreateGroupRequest {
    @NotBlank(message = "Group name is required")
    public String name;

    public String description;

    @NotEmpty(message = "A group needs at least one member")
    public List<Long> memberIds;
}
