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
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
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
        group.setGroupOwner(friendService.getCurrentUser());
        if(checkFriends(groupRequestDto.getUserIds()))
        {
            group.setUsers(Set.copyOf(userRepository.findAllById(groupRequestDto.getUserIds())));
            groupRepository.save(group);
        }
        else {
            throw new IllegalArgumentException("Please select user from your friend-list only !");
        }
    }

    public Group getGroup(Long groupId) {

        return groupRepository.findById(groupId).orElseThrow(() -> new EntityNotFoundException("Group not found ! at getGroup method"));
    }

    @Transactional
    public boolean isMember(Long groupId) {

        Group group = groupRepository.findById(groupId).orElseThrow(() -> new EntityNotFoundException("Group not found ! at isMember method"));

        User currentUser = Utils.unproxy(friendService.getCurrentUser());
        User groupOwner = Utils.unproxy(group.getGroupOwner());
        Set<User> getUsers = Utils.unproxies(group.getUsers());

        if (groupOwner.equals(currentUser) || getUsers.stream()
                .map(Utils::unproxy)
                .anyMatch(u -> u.equals(currentUser))) {
            return true;
        }
        return false;
    }

    @Transactional
    public Set<String> updateGroup(Long groupId, GroupRequestDto groupRequestDto) {

        Group group = groupRepository.findById(groupId).orElseThrow(() -> new EntityNotFoundException("Group not found ! at updateGroup method"));
        Set<Long> oldMemberIds = group.getUsers().stream().map(User::getId).collect(Collectors.toSet());

        Set<String> fields = new HashSet<>(Arrays.asList("title", "members"));
        if (groupRequestDto.getTitle() != null && !(groupRequestDto.getTitle().equals(group.getTitle()))) {
            group.setTitle(groupRequestDto.getTitle());
            fields.remove("title");
        }
        if (!(groupRequestDto.getUserIds().isEmpty())){

            if (!checkFriends(groupRequestDto.getUserIds()))
            {
                throw new IllegalArgumentException("Please select user from your friend-list only !");
            }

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
                if (!(settlementRepository.findByFromUserIdAndToUserId(user.getId(),groupId).isEmpty())) {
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

            group.getUsers().addAll(Set.copyOf(userRepository.findAllById(addElementId)));
            fields.remove("members");
        }

        groupRepository.save(group);
//        if (fields.size() < 3) {
//        }
        return fields;
    }

    @Transactional
    public boolean isGroupOwner(Long groupId) {
        Group group = groupRepository.findById(groupId).orElseThrow(() -> new EntityNotFoundException("Group not found ! at isGroupOwner"));
        return group.getGroupOwner().equals(friendService.getCurrentUser());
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
            groups = groupRepository.findAllByUserId(user.getId());
        }
        return Utils.toSlice(groups, pageable);
    }

    @Transactional
    public void deleteGroup(Long groupId) {
        groupRepository.deleteById(groupId);
    }

    public boolean checkFriends(Set<Long> userIds){

        return friendService.getCurrentUser().getFriends().stream().map(User::getId).collect(Collectors.toSet()).containsAll(userIds);
    }

}
