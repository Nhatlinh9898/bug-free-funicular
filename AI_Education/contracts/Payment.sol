// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "./interfaces/IPayment.sol";
import "./lib/SafeMath.sol";
import "./lib/Ownable.sol";

contract Payment is IPayment, Ownable {
    using SafeMath for uint256;

    // Structs
    struct PaymentPlan {
        uint256 courseId;
        uint256 amount;
        uint256 duration;
        uint256 installmentCount;
        uint256 installmentAmount;
        bool isActive;
    }

    struct PaymentHistory {
        uint256 amount;
        uint256 timestamp;
        uint256 courseId;
        bool isRefund;
    }

    // State variables
    mapping(uint256 => PaymentPlan) public paymentPlans;
    mapping(address => mapping(uint256 => PaymentHistory[])) public paymentHistory;
    mapping(address => uint256) public balances;
    uint256 public planCount;
    uint256 public minPaymentAmount;
    uint256 public maxInstallments;

    // Events
    event PaymentPlanCreated(uint256 indexed planId, uint256 courseId, uint256 amount);
    event PaymentReceived(address indexed student, uint256 amount, uint256 courseId);
    event RefundIssued(address indexed student, uint256 amount, uint256 courseId);

    // Constructor
    constructor(uint256 _minPaymentAmount, uint256 _maxInstallments) {
        minPaymentAmount = _minPaymentAmount;
        maxInstallments = _maxInstallments;
    }

    // Payment plan management
    function createPaymentPlan(
        uint256 _courseId,
        uint256 _amount,
        uint256 _duration,
        uint256 _installmentCount
    ) external override onlyOwner {
        require(_amount >= minPaymentAmount, "Amount too low");
        require(_installmentCount <= maxInstallments, "Too many installments");

        planCount++;
        paymentPlans[planCount] = PaymentPlan(
            _courseId,
            _amount,
            _duration,
            _installmentCount,
            _amount.div(_installmentCount),
            true
        );

        emit PaymentPlanCreated(planCount, _courseId, _amount);
    }

    // Payment processing
    function makePayment(uint256 _planId) external payable override {
        PaymentPlan storage plan = paymentPlans[_planId];
        require(plan.isActive, "Payment plan is not active");
        require(msg.value >= plan.installmentAmount, "Insufficient payment");

        balances[msg.sender] = balances[msg.sender].add(msg.value);
        paymentHistory[msg.sender][plan.courseId].push(PaymentHistory(
            msg.value,
            block.timestamp,
            plan.courseId,
            false
        ));

        emit PaymentReceived(msg.sender, msg.value, plan.courseId);
    }

    function requestRefund(uint256 _courseId) external override {
        require(balances[msg.sender] > 0, "No balance to refund");
        
        uint256 refundAmount = balances[msg.sender];
        balances[msg.sender] = 0;
        
        paymentHistory[msg.sender][_courseId].push(PaymentHistory(
            refundAmount,
            block.timestamp,
            _courseId,
            true
        ));

        payable(msg.sender).transfer(refundAmount);
        emit RefundIssued(msg.sender, refundAmount, _courseId);
    }

    // View functions
    function getPaymentPlan(uint256 _planId) external view override returns (PaymentPlan memory) {
        return paymentPlans[_planId];
    }

    function getPaymentHistory(address _student, uint256 _courseId) external view override returns (PaymentHistory[] memory) {
        return paymentHistory[_student][_courseId];
    }

    // Owner functions
    function setMinPaymentAmount(uint256 _amount) external onlyOwner {
        minPaymentAmount = _amount;
    }

    function setMaxInstallments(uint256 _count) external onlyOwner {
        maxInstallments = _count;
    }

    function withdrawFunds(uint256 _amount) external onlyOwner {
        require(address(this).balance >= _amount, "Insufficient balance");
        payable(owner()).transfer(_amount);
    }
}
