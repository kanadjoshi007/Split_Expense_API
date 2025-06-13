package com.example.split.expense.services;

import com.example.split.expense.dtos.GroupRequestDto;
import com.example.split.expense.entities.Group;
import com.example.split.expense.entities.User;
import com.example.split.expense.enums.Role;
import com.example.split.expense.helper.Utils;
import com.example.split.expense.repositories.GroupRepository;
import com.example.split.expense.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GroupService {

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final FriendService friendService;

    @Transactional
    public void createGroup(GroupRequestDto groupRequestDto) {

        Group group = new Group();
        group.setTitle(groupRequestDto.getTitle());
        group.setSetteled(groupRequestDto.isSetteled());
        group.setUsers(Set.copyOf(userRepository.findAllById(groupRequestDto.getUserIds())));

        groupRepository.save(group);
    }

    @Transactional
    public Group getGroup(Long groupId) {

        return groupRepository.findById(groupId).orElseThrow(() -> new EntityNotFoundException("Group not found ! at getGroup method"));
    }

    @Transactional
    public void updateGroup(Long groupId, GroupRequestDto groupRequestDto) {

        Group group = groupRepository.findById(groupId).orElseThrow(() -> new EntityNotFoundException("Group not found ! at updateGroup method"));
        Set<Long> oldMemberIds = group.getUsers().stream().map(User::getId).collect(Collectors.toSet());
        group.setTitle(groupRequestDto.getTitle());
        group.setSetteled(groupRequestDto.isSetteled());

        Set<Long> newMemberIds = groupRequestDto.getUserIds();
        Set<User> removeUser = new HashSet<>();
        Set<Long> addElementId = new HashSet<>();

        oldMemberIds.forEach(oldMemberId -> {
            if (!newMemberIds.contains(oldMemberId)) {
                newMemberIds.remove(oldMemberId);
                Optional<User> users = group.getUsers().stream().filter(oldMember-> oldMember.getId().equals(oldMemberId)).findFirst();
                removeUser.add(users.orElseThrow(()->new EntityNotFoundException("User not found ! in remove old user operation at updateGroup")));
            }
        });

        group.getUsers().removeAll(removeUser);

        newMemberIds.forEach(newMemberId -> {
            if (!group.getUsers().stream().map(User::getId).collect(Collectors.toSet()).contains(newMemberId)) {
                addElementId.add(newMemberId);
            }
        });

        group.getUsers().addAll(userRepository.findAllById(addElementId));
        groupRepository.save(group);
    }

    @Transactional
    public void changeSettledStatus(Long groupId, boolean isSettled) {
        Group group = groupRepository.findById(groupId).orElseThrow(() -> new EntityNotFoundException("Group not found ! at changeSettledStatus method"));
        group.setSetteled(isSettled);
        groupRepository.save(group);
    }

    public Slice<Group> getAllGroups(Pageable pageable) {
        User user = friendService.getCurrentUser();

        Collection<Group> groups;

        if(user.getAuthorities().contains(Role.ROLE_ADMIN)){
            groups = groupRepository.findAll();
        }
        else {
            groups = groupRepository.findAllByUserEmail(user.getEmail());
        }
        return Utils.toSlice(groups,pageable);
    }

    @Transactional
    public void deleteGroup(Long groupId) {
        Group group = groupRepository.findById(groupId).orElseThrow(() -> new EntityNotFoundException("Group not found ! at deleteGroup method"));
        if (!group.getGroupOwner().getEmail().equals(SecurityContextHolder.getContext().getAuthentication().getPrincipal()) || SecurityContextHolder.getContext().getAuthentication().getAuthorities().contains("group:delete")) {
            throw new AccessDeniedException("Only group owners can delete groups");
        }
        groupRepository.deleteById(groupId);
    }
}
