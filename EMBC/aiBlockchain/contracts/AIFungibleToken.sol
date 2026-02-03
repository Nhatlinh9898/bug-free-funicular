// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

import "@openzeppelin/contracts/token/ERC20/ERC20.sol";
import "@openzeppelin/contracts/access/Ownable.sol";

contract AIFungibleToken is ERC20, Ownable {
    mapping(address => bool) public authorizedMinters;
    
    event MinterAdded(address indexed account);
    event MinterRemoved(address indexed account);

    constructor(string memory name, string memory symbol) ERC20(name, symbol) {
        _mint(msg.sender, 1000000 * 10 ** decimals()); // Mint initial supply to deployer
    }

    modifier onlyMinter() {
        require(authorizedMinters[msg.sender] || msg.sender == owner(), "Caller is not a minter");
        _;
    }

    function addMinter(address account) public onlyOwner {
        authorizedMinters[account] = true;
        emit MinterAdded(account);
    }

    function removeMinter(address account) public onlyOwner {
        authorizedMinters[account] = false;
        emit MinterRemoved(account);
    }

    function mint(address to, uint256 amount) public onlyMinter {
        _mint(to, amount);
    }

    function burn(address from, uint256 amount) public onlyMinter {
        _burn(from, amount);
    }
}
