// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface IGroupManagement {
    // Group management
    function createGroup(
        uint256 _courseId,
        string memory _groupName,
        uint256 _maxMembers
    ) external;

    function joinGroup(uint256 _groupId) external;
    function leaveGroup(uint256 _groupId) external;
    function changeLeader(uint256 _groupId, address _newLeader) external;

    // View functions
    function getGroup(uint256 _groupId) external view returns (uint256, string memory, uint256, uint256, uint256, bool);
    function getGroupMembers(uint256 _groupId) external view returns (address[] memory, uint256[] memory, bool[] memory, bool[] memory);
}
