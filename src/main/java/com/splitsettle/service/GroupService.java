package com.splitsettle.service;

import com.splitsettle.dto.CreateGroupRequest;
import com.splitsettle.exception.ResourceNotFoundException;
import com.splitsettle.model.Group;
import com.splitsettle.model.User;
import com.splitsettle.repository.GroupRepository;
import com.splitsettle.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GroupService {

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;

    @Transactional
    public Group createGroup(CreateGroupRequest request) {
        Group group = new Group(request.getName(), request.getDescription());

        // Fetch and attach all members
        List<User> members = request.getMemberIds().stream()
                .map(id -> userRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id)))
                .toList();

        group.setMembers(members);
        return groupRepository.save(group);
    }

    public Group getGroupById(Long id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found: " + id));
    }

    public List<Group> getGroupsForUser(Long userId) {
        return groupRepository.findGroupsByUserId(userId);
    }

    @Transactional
    public Group addMember(Long groupId, Long userId) {
        Group group = getGroupById(groupId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        if (!group.getMembers().contains(user)) {
            group.getMembers().add(user);
        }
        return groupRepository.save(group);
    }
}
