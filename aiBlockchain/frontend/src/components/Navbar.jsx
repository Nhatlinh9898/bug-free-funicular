import React from 'react';
import { useWeb3React } from '@web3-react/core';
import { ethers } from 'ethers';

const Navbar = ({ active, account, balance, onConnect, onDisconnect, activeTab, onTabChange }) => {
  const { chainId } = useWeb3React();
  
  const formatAddress = (address) => {
    if (!address) return '';
    return `${address.substring(0, 6)}...${address.substring(address.length - 4)}`;
  };

  return (
    <nav className="bg-indigo-600 shadow-lg">
      <div className="max-w-7xl mx-auto px-4">
        <div className="flex justify-between h-16">
          <div className="flex items-center">
            <div className="flex-shrink-0 flex items-center">
              <span className="text-white text-xl font-bold">AI Marketplace</span>
            </div>
            <div className="hidden md:ml-6 md:flex md:space-x-8">
              <button
                onClick={() => onTabChange('browse')}
                className={`${activeTab === 'browse' ? 'border-indigo-300 text-white' : 'border-transparent text-indigo-200 hover:border-indigo-300 hover:text-white'} inline-flex items-center px-1 pt-1 border-b-2 text-sm font-medium`}
              >
                Browse Models
              </button>
              {active && (
                <>
                  <button
                    onClick={() => onTabChange('create')}
                    className={`${activeTab === 'create' ? 'border-indigo-300 text-white' : 'border-transparent text-indigo-200 hover:border-indigo-300 hover:text-white'} inline-flex items-center px-1 pt-1 border-b-2 text-sm font-medium`}
                  >
                    Create Listing
                  </button>
                  <button
                    onClick={() => onTabChange('my-products')}
                    className={`${activeTab === 'my-products' ? 'border-indigo-300 text-white' : 'border-transparent text-indigo-200 hover:border-indigo-300 hover:text-white'} inline-flex items-center px-1 pt-1 border-b-2 text-sm font-medium`}
                  >
                    My Listings
                  </button>
                  <button
                    onClick={() => onTabChange('my-purchases')}
                    className={`${activeTab === 'my-purchases' ? 'border-indigo-300 text-white' : 'border-transparent text-indigo-200 hover:border-indigo-300 hover:text-white'} inline-flex items-center px-1 pt-1 border-b-2 text-sm font-medium`}
                  >
                    My Purchases
                  </button>
                </>
              )}
            </div>
          </div>
          <div className="flex items-center">
            {active ? (
              <div className="flex items-center space-x-4">
                <div className="hidden md:block">
                  <div className="bg-indigo-700 text-white px-3 py-1 rounded-full text-xs font-medium">
                    {balance ? `${parseFloat(balance).toFixed(4)} ETH` : '0 ETH'}
                  </div>
                </div>
                <div className="relative group">
                  <button className="bg-indigo-700 text-white px-4 py-2 rounded-md text-sm font-medium flex items-center">
                    <span className="mr-2">{formatAddress(account)}</span>
                    <svg className="h-4 w-4" fill="currentColor" viewBox="0 0 20 20">
                      <path fillRule="evenodd" d="M5.293 7.293a1 1 0 011.414 0L10 10.586l3.293-3.293a1 1 0 011.414 1.414l-4 4a1 1 0 01-1.414 0l-4-4a1 1 0 010-1.414z" clipRule="evenodd" />
                    </svg>
                  </button>
                  <div className="hidden group-hover:block absolute right-0 mt-2 w-48 rounded-md shadow-lg bg-white ring-1 ring-black ring-opacity-5">
                    <div className="py-1">
                      <button
                        onClick={onDisconnect}
                        className="block w-full text-left px-4 py-2 text-sm text-gray-700 hover:bg-gray-100"
                      >
                        Disconnect
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            ) : (
              <button
                onClick={onConnect}
                className="ml-8 whitespace-nowrap inline-flex items-center justify-center px-4 py-2 border border-transparent rounded-md shadow-sm text-base font-medium text-white bg-indigo-500 hover:bg-indigo-700"
              >
                Connect Wallet
              </button>
            )}
          </div>
        </div>
      </div>

      {/* Mobile menu */}
      <div className="md:hidden">
        <div className="pt-2 pb-3 space-y-1">
          <button
            onClick={() => onTabChange('browse')}
            className={`${activeTab === 'browse' ? 'bg-indigo-700 text-white' : 'text-indigo-200 hover:bg-indigo-700 hover:text-white'} block px-3 py-2 rounded-md text-base font-medium w-full text-left`}
          >
            Browse Models
          </button>
          {active && (
            <>
              <button
                onClick={() => onTabChange('create')}
                className={`${activeTab === 'create' ? 'bg-indigo-700 text-white' : 'text-indigo-200 hover:bg-indigo-700 hover:text-white'} block px-3 py-2 rounded-md text-base font-medium w-full text-left`}
              >
                Create Listing
              </button>
              <button
                onClick={() => onTabChange('my-products')}
                className={`${activeTab === 'my-products' ? 'bg-indigo-700 text-white' : 'text-indigo-200 hover:bg-indigo-700 hover:text-white'} block px-3 py-2 rounded-md text-base font-medium w-full text-left`}
              >
                My Listings
              </button>
              <button
                onClick={() => onTabChange('my-purchases')}
                className={`${activeTab === 'my-purchases' ? 'bg-indigo-700 text-white' : 'text-indigo-200 hover:bg-indigo-700 hover:text-white'} block px-3 py-2 rounded-md text-base font-medium w-full text-left`}
              >
                My Purchases
              </button>
              {active && (
                <div className="px-3 py-2 text-indigo-200">
                  <div className="text-sm">Balance: {balance ? `${parseFloat(balance).toFixed(4)} ETH` : '0 ETH'}</div>
                  <div className="text-xs truncate">{account}</div>
                </div>
              )}
            </>
          )}
        </div>
      </div>
    </nav>
  );
};

export default Navbar;
