import React, { useState, useEffect } from 'react';
import { ethers } from 'ethers';

const PurchaseModal = ({ 
  isOpen, 
  onClose, 
  product, 
  onPurchase, 
  account,
  balance
}) => {
  const [purchaseType, setPurchaseType] = useState('oneTime');
  const [subscriptionDuration, setSubscriptionDuration] = useState(30);
  const [isProcessing, setIsProcessing] = useState(false);
  const [error, setError] = useState('');
  const [isApproving, setIsApproving] = useState(false);
  const [isApproved, setIsApproved] = useState(false);
  const [allowance, setAllowance] = useState(ethers.constants.Zero);

  useEffect(() => {
    if (isOpen) {
      // Reset state when modal is opened
      setPurchaseType('oneTime');
      setSubscriptionDuration(30);
      setError('');
      setIsProcessing(false);
      setIsApproving(false);
      setIsApproved(false);
      setAllowance(ethers.constants.Zero);
    }
  }, [isOpen]);

  const handlePurchase = async (e) => {
    e.preventDefault();
    
    if (!account) {
      setError('Please connect your wallet to make a purchase');
      return;
    }
    
    if (ethers.utils.parseEther(balance).lt(ethers.utils.parseEther(product.price))) {
      setError('Insufficient balance');
      return;
    }
    
    try {
      setIsProcessing(true);
      setError('');
      
      // In a real implementation, you would check token allowance here if using ERC20
      // For ETH purchases, we can proceed directly
      
      // Call the purchase function
      const success = await onPurchase({
        ...product,
        purchaseType,
        subscriptionDuration: purchaseType === 'subscription' ? subscriptionDuration : undefined,
      });
      
      if (success) {
        onClose();
      }
    } catch (err) {
      console.error('Purchase error:', err);
      setError(err.message || 'Failed to complete purchase. Please try again.');
    } finally {
      setIsProcessing(false);
    }
  };

  const handleApprove = async () => {
    if (!account) {
      setError('Please connect your wallet');
      return;
    }
    
    try {
      setIsApproving(true);
      setError('');
      
      // In a real implementation, you would call the token contract's approve function here
      // For now, we'll simulate approval
      await new Promise(resolve => setTimeout(resolve, 2000));
      
      setIsApproved(true);
      setAllowance(ethers.constants.MaxUint256);
    } catch (err) {
      console.error('Approval error:', err);
      setError('Failed to approve token transfer. Please try again.');
    } finally {
      setIsApproving(false);
    }
  };

  const totalPrice = purchaseType === 'subscription' 
    ? (parseFloat(product.price) * (subscriptionDuration / 30)).toFixed(6)
    : product.price;

  if (!isOpen) return null;

  return (
    <div className="fixed z-10 inset-0 overflow-y-auto" aria-labelledby="modal-title" role="dialog" aria-modal="true">
      <div className="flex items-end justify-center min-h-screen pt-4 px-4 pb-20 text-center sm:block sm:p-0">
        <div className="fixed inset-0 bg-gray-500 bg-opacity-75 transition-opacity" aria-hidden="true" onClick={onClose}></div>

        <span className="hidden sm:inline-block sm:align-middle sm:h-screen" aria-hidden="true">&#8203;</span>

        <div className="inline-block align-bottom bg-white rounded-lg px-4 pt-5 pb-4 text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-lg sm:w-full sm:p-6">
          <div>
            <div className="mx-auto flex items-center justify-center h-12 w-12 rounded-full bg-green-100">
              <svg className="h-6 w-6 text-green-600" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
              </svg>
            </div>
            <div className="mt-3 text-center sm:mt-5">
              <h3 className="text-lg leading-6 font-medium text-gray-900" id="modal-title">
                Purchase {product.name}
              </h3>
              <div className="mt-2">
                <p className="text-sm text-gray-500">
                  Complete your purchase of this AI model.
                </p>
                
                <div className="mt-4 bg-gray-50 p-4 rounded-lg">
                  <div className="flex justify-between">
                    <p className="text-sm font-medium text-gray-900">Price</p>
                    <p className="text-sm font-medium text-gray-900">{product.price} ETH</p>
                  </div>
                  
                  <div className="mt-4 pt-4 border-t border-gray-200">
                    <div className="flex items-center justify-between">
                      <div>
                        <label className="block text-sm font-medium text-gray-700">Purchase Type</label>
                        <p className="text-xs text-gray-500">
                          {purchaseType === 'oneTime' 
                            ? 'One-time payment' 
                            : `Subscription for ${subscriptionDuration} days`}
                        </p>
                      </div>
                      <div className="mt-1">
                        <select
                          value={purchaseType}
                          onChange={(e) => setPurchaseType(e.target.value)}
                          className="block w-full pl-3 pr-10 py-2 text-base border-gray-300 focus:outline-none focus:ring-indigo-500 focus:border-indigo-500 sm:text-sm rounded-md"
                          disabled={isProcessing || isApproving}
                        >
                          <option value="oneTime">One-time</option>
                          <option value="subscription">Subscription</option>
                        </select>
                      </div>
                    </div>
                    
                    {purchaseType === 'subscription' && (
                      <div className="mt-4">
                        <label htmlFor="duration" className="block text-sm font-medium text-gray-700">
                          Subscription Duration
                        </label>
                        <select
                          id="duration"
                          value={subscriptionDuration}
                          onChange={(e) => setSubscriptionDuration(parseInt(e.target.value))}
                          className="mt-1 block w-full pl-3 pr-10 py-2 text-base border-gray-300 focus:outline-none focus:ring-indigo-500 focus:border-indigo-500 sm:text-sm rounded-md"
                          disabled={isProcessing || isApproving}
                        >
                          <option value={7}>7 days</option>
                          <option value={30}>30 days</option>
                          <option value={90}>90 days</option>
                          <option value={180}>180 days</option>
                          <option value={365}>365 days</option>
                        </select>
                      </div>
                    )}
                  </div>
                  
                  <div className="mt-4 pt-4 border-t border-gray-200">
                    <div className="flex items-center justify-between">
                      <p className="text-sm font-medium text-gray-900">Total</p>
                      <p className="text-lg font-bold text-gray-900">{totalPrice} ETH</p>
                    </div>
                    <p className="mt-1 text-xs text-gray-500">
                      Balance: {parseFloat(balance).toFixed(6)} ETH
                    </p>
                    {parseFloat(balance) < parseFloat(totalPrice) && (
                      <p className="mt-1 text-xs text-red-600">
                        Insufficient balance
                      </p>
                    )}
                  </div>
                </div>
                
                {error && (
                  <div className="mt-4 bg-red-50 border-l-4 border-red-400 p-4">
                    <div className="flex">
                      <div className="flex-shrink-0">
                        <svg className="h-5 w-5 text-red-400" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
                          <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clipRule="evenodd" />
                        </svg>
                      </div>
                      <div className="ml-3">
                        <p className="text-sm text-red-700">{error}</p>
                      </div>
                    </div>
                  </div>
                )}
              </div>
            </div>
          </div>
          
          <div className="mt-5 sm:mt-6 sm:grid sm:grid-cols-2 sm:gap-3 sm:grid-flow-row-dense">
            {!isApproved && purchaseType === 'subscription' ? (
              <button
                type="button"
                onClick={handleApprove}
                disabled={isApproving || isProcessing || parseFloat(balance) < parseFloat(totalPrice)}
                className={`w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-indigo-600 text-base font-medium text-white hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 sm:col-start-2 sm:text-sm ${(isApproving || isProcessing || parseFloat(balance) < parseFloat(totalPrice)) ? 'opacity-50 cursor-not-allowed' : ''}`}
              >
                {isApproving ? 'Approving...' : 'Approve Tokens'}
              </button>
            ) : (
              <button
                type="button"
                onClick={handlePurchase}
                disabled={isProcessing || parseFloat(balance) < parseFloat(totalPrice)}
                className={`w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-indigo-600 text-base font-medium text-white hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 sm:col-start-2 sm:text-sm ${(isProcessing || parseFloat(balance) < parseFloat(totalPrice)) ? 'opacity-50 cursor-not-allowed' : ''}`}
              >
                {isProcessing ? 'Processing...' : 'Confirm Purchase'}
              </button>
            )}
            <button
              type="button"
              onClick={onClose}
              disabled={isProcessing || isApproving}
              className="mt-3 w-full inline-flex justify-center rounded-md border border-gray-300 shadow-sm px-4 py-2 bg-white text-base font-medium text-gray-700 hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 sm:mt-0 sm:col-start-1 sm:text-sm disabled:opacity-50"
            >
              Cancel
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default PurchaseModal;
