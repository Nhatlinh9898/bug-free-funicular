// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/IGroupManagement.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract GroupManagement is IGroupManagement, Ownable {
    using SafeMath for uint256;

    // Structs
    struct StudyGroup {
        uint256 courseId;
        string groupName;
        uint256 maxMembers;
        uint256 currentMembers;
        uint256 creationTime;
        bool isActive;
    }

    struct GroupMember {
        address member;
        uint256 joinTime;
        bool isLeader;
        bool isActive;
    }

    // State variables
    mapping(uint256 => StudyGroup) public groups;
    mapping(uint256 => mapping(address => GroupMember)) public groupMembers;
    mapping(address => uint256[]) public userGroups;
    uint256 public groupCount;
    uint256 public maxGroupsPerUser;
    uint256 public minGroupSize;

    // Events
    event GroupCreated(uint256 indexed groupId, string groupName);
    event MemberJoined(uint256 indexed groupId, address indexed member);
    event MemberLeft(uint256 indexed groupId, address indexed member);
    event LeaderChanged(uint256 indexed groupId, address indexed oldLeader, address indexed newLeader);

    // Constructor
    constructor(uint256 _maxGroupsPerUser, uint256 _minGroupSize) {
        maxGroupsPerUser = _maxGroupsPerUser;
        minGroupSize = _minGroupSize;
    }

    // Group management
    function createGroup(
        uint256 _courseId,
        string memory _groupName,
        uint256 _maxMembers
    ) external override {
        require(userGroups[msg.sender].length < maxGroupsPerUser, "Max groups reached");
        require(_maxMembers >= minGroupSize, "Group too small");

        groupCount++;
        uint256 groupId = groupCount;

        groups[groupId] = StudyGroup(
            _courseId,
            _groupName,
            _maxMembers,
            1,
            block.timestamp,
            true
        );

        groupMembers[groupId][msg.sender] = GroupMember(
            msg.sender,
            block.timestamp,
            true,
            true
        );

        userGroups[msg.sender].push(groupId);
        emit GroupCreated(groupId, _groupName);
    }

    function joinGroup(uint256 _groupId) external override {
        require(groups[_groupId].isActive, "Group is not active");
        require(groups[_groupId].currentMembers < groups[_groupId].maxMembers, "Group is full");
        require(userGroups[msg.sender].length < maxGroupsPerUser, "Max groups reached");

        groupMembers[_groupId][msg.sender] = GroupMember(
            msg.sender,
            block.timestamp,
            false,
            true
        );

        groups[_groupId].currentMembers = groups[_groupId].currentMembers.add(1);
        userGroups[msg.sender].push(_groupId);
        emit MemberJoined(_groupId, msg.sender);
    }

    function leaveGroup(uint256 _groupId) external override {
        require(groups[_groupId].isActive, "Group is not active");
        require(groupMembers[_groupId][msg.sender].isActive, "Not a member");

        groupMembers[_groupId][msg.sender].isActive = false;
        groups[_groupId].currentMembers = groups[_groupId].currentMembers.sub(1);
        
        // Remove group from user's list
        for (uint256 i = 0; i < userGroups[msg.sender].length; i++) {
            if (userGroups[msg.sender][i] == _groupId) {
                userGroups[msg.sender][i] = userGroups[msg.sender][userGroups[msg.sender].length - 1];
                userGroups[msg.sender].pop();
                break;
            }
        }

        emit MemberLeft(_groupId, msg.sender);
    }

    function changeLeader(
        uint256 _groupId,
        address _newLeader
    ) external override {
        require(groups[_groupId].isActive, "Group is not active");
        require(groupMembers[_groupId][msg.sender].isLeader, "Not the leader");

        groupMembers[_groupId][msg.sender].isLeader = false;
        groupMembers[_groupId][_newLeader].isLeader = true;

        emit LeaderChanged(_groupId, msg.sender, _newLeader);
    }

    // View functions
    function getGroup(uint256 _groupId) external view override returns (StudyGroup memory) {
        return groups[_groupId];
    }

    function getGroupMembers(uint256 _groupId) external view override returns (address[] memory, uint256[] memory, bool[] memory, bool[] memory) {
        address[] memory members = new address[](groups[_groupId].currentMembers);
        uint256[] memory joinTimes = new uint256[](groups[_groupId].currentMembers);
        bool[] memory isLeaders = new bool[](groups[_groupId].currentMembers);
        bool[] memory isActive = new bool[](groups[_groupId].currentMembers);
        uint256 counter = 0;

        for (uint256 i = 0; i < userGroups.length; i++) {
            if (groupMembers[_groupId][userGroups[i]].isActive) {
                members[counter] = userGroups[i];
                joinTimes[counter] = groupMembers[_groupId][userGroups[i]].joinTime;
                isLeaders[counter] = groupMembers[_groupId][userGroups[i]].isLeader;
                isActive[counter] = groupMembers[_groupId][userGroups[i]].isActive;
                counter++;
            }
        }

        return (members, joinTimes, isLeaders, isActive);
    }

    // Owner functions
    function setMaxGroupsPerUser(uint256 _count) external onlyOwner {
        maxGroupsPerUser = _count;
    }

    function setMinGroupSize(uint256 _size) external onlyOwner {
        minGroupSize = _size;
    }
}
