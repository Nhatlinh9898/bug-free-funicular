// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

interface IPayment {
    // Payment plan management
    function createPaymentPlan(
        uint256 _courseId,
        uint256 _amount,
        uint256 _duration,
        uint256 _installmentCount
    ) external;

    // Payment processing
    function makePayment(uint256 _planId) external payable;
    function requestRefund(uint256 _courseId) external;

    // View functions
    function getPaymentPlan(uint256 _planId) external view returns (uint256, uint256, uint256, uint256, uint256, bool);
    function getPaymentHistory(address _student, uint256 _courseId) external view returns (uint256[] memory, uint256[] memory, uint256[] memory, bool[] memory);
}
