package com.example.split.expense.services;

import com.example.split.expense.dtos.GroupRequestDto;
import com.example.split.expense.entities.Group;
import com.example.split.expense.entities.User;
import com.example.split.expense.enums.Role;
import com.example.split.expense.exceptions.BadRequestException;
import com.example.split.expense.helper.Utils;
import com.example.split.expense.repositories.GroupRepository;
import com.example.split.expense.repositories.SettlementRepository;
import com.example.split.expense.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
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
    private final SettlementRepository settlementRepository;

    @Transactional
    public void createGroup(GroupRequestDto groupRequestDto) {

        Group group = new Group();
        group.setTitle(groupRequestDto.getTitle());
        group.setSetteled(groupRequestDto.isSetteled());
        group.setUsers(Set.copyOf(userRepository.findAllById(groupRequestDto.getUserIds())));

        groupRepository.save(group);
    }

    public Group getGroup(Long groupId) {

        return groupRepository.findById(groupId).orElseThrow(() -> new EntityNotFoundException("Group not found ! at getGroup method"));
    }

    public boolean isMember(Long groupId) {

        Group group = groupRepository.findById(groupId).orElseThrow(() -> new EntityNotFoundException("Group not found ! at isMember method"));
        if (group.getGroupOwner() == friendService.getCurrentUser() || group.getUsers().contains(friendService.getCurrentUser())) {
            return true;
        }
        return false;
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
                Optional<User> users = group.getUsers().stream().filter(oldMember -> oldMember.getId().equals(oldMemberId)).findFirst();
                removeUser.add(users.orElseThrow(() -> new EntityNotFoundException("User not found ! in remove old user operation at updateGroup")));
            }
        });

        Set<User> userSet = group.getUsers();
        Set<User> CantRemoveUser = new HashSet<>();
        removeUser.stream().forEach(user -> {
            if (!(settlementRepository.findByFromUserIdAndToUserId(user.getId()).isEmpty())) {
                CantRemoveUser.add(user);
            }
            userSet.remove(user);

        });

        if (!CantRemoveUser.isEmpty()) {
            throw new BadRequestException("User : {" + CantRemoveUser.stream().map(user -> user.getFirstName() + "_" + user.getLastName() + "  ").toString() + "} can not be deleted due to remaining settlement");
        }

        userSet.removeAll(removeUser);

        newMemberIds.forEach(newMemberId -> {
            if (!group.getUsers().stream().map(User::getId).collect(Collectors.toSet()).contains(newMemberId)) {
                addElementId.add(newMemberId);
            }
        });

        group.getUsers().addAll(userRepository.findAllById(addElementId));
        groupRepository.save(group);
    }

    public boolean isGroupOwner(Long groupId) {
        Group group = groupRepository.findById(groupId).orElseThrow(() -> new EntityNotFoundException("Group not found ! at isGroupOwner"));
        return group.getGroupOwner() == friendService.getCurrentUser();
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

        if (user.getRole().equals(Role.ROLE_ADMIN)) {
            groups = groupRepository.findAll();
        } else {
            groups = groupRepository.findAllByUserEmail(user.getEmail());
        }
        return Utils.toSlice(groups, pageable);
    }

    @Transactional
    public void deleteGroup(Long groupId) {
        groupRepository.deleteById(groupId);
    }
}
