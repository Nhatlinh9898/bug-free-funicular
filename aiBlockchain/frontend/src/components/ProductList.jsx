import React, { useState } from 'react';
import { IPFS_GATEWAY } from '../config';

const ProductList = ({ products, loading, onPurchase }) => {
  const [isPurchasing, setIsPurchasing] = useState({});
  const [subscriptionMonths, setSubscriptionMonths] = useState(1);
  const [selectedProduct, setSelectedProduct] = useState(null);
  const [showPurchaseModal, setShowPurchaseModal] = useState(false);
  const [purchaseType, setPurchaseType] = useState('one-time');

  const handlePurchaseClick = (product) => {
    setSelectedProduct(product);
    setShowPurchaseModal(true);
  };

  const handleConfirmPurchase = async () => {
    if (!selectedProduct) return;
    
    setIsPurchasing(prev => ({ ...prev, [selectedProduct.id]: true }));
    
    try {
      const isSubscription = purchaseType === 'subscription';
      const success = await onPurchase(
        selectedProduct.id,
        selectedProduct.price,
        isSubscription,
        isSubscription ? subscriptionMonths : 1
      );
      
      if (success) {
        setShowPurchaseModal(false);
      }
    } catch (error) {
      console.error('Purchase error:', error);
    } finally {
      setIsPurchasing(prev => ({ ...prev, [selectedProduct.id]: false }));
    }
  };

  if (loading) {
    return (
      <div className="flex justify-center items-center h-64">
        <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-indigo-500"></div>
      </div>
    );
  }

  if (products.length === 0) {
    return (
      <div className="text-center py-12">
        <svg
          className="mx-auto h-12 w-12 text-gray-400"
          fill="none"
          viewBox="0 0 24 24"
          stroke="currentColor"
        >
          <path
            strokeLinecap="round"
            strokeLinejoin="round"
            strokeWidth={1}
            d="M4 7v10c0 1.1.9 2 2 2h12a2 2 0 002-2V7a2 2 0 00-2-2H6a2 2 0 00-2 2z"
          />
        </svg>
        <h3 className="mt-2 text-sm font-medium text-gray-900">No models available</h3>
        <p className="mt-1 text-sm text-gray-500">Get started by creating a new AI model listing.</p>
      </div>
    );
  }

  return (
    <>
      <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-3">
        {products.map((product) => (
          <div key={product.id} className="bg-white rounded-lg shadow overflow-hidden hover:shadow-md transition-shadow duration-300">
            <div className="p-4">
              <div className="flex items-center justify-between">
                <h3 className="text-lg font-medium text-gray-900 truncate">{product.name}</h3>
                <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                  {product.accuracy}% Accuracy
                </span>
              </div>
              <p className="mt-2 text-sm text-gray-500 line-clamp-3">{product.description}</p>
              
              <div className="mt-4">
                <div className="flex items-center text-sm text-gray-500">
                  <svg className="flex-shrink-0 mr-1.5 h-5 w-5 text-gray-400" fill="currentColor" viewBox="0 0 20 20">
                    <path fillRule="evenodd" d="M10 9a3 3 0 100-6 3 3 0 000 6zm-7 9a7 7 0 1114 0H3z" clipRule="evenodd" />
                  </svg>
                  <span className="truncate">{product.seller.substring(0, 10)}...{product.seller.substring(38)}</span>
                </div>
                <div className="mt-1 flex items-center text-sm text-gray-500">
                  <svg className="flex-shrink-0 mr-1.5 h-5 w-5 text-gray-400" fill="currentColor" viewBox="0 0 20 20">
                    <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm1-12a1 1 0 10-2 0v4a1 1 0 00.293.707l2.828 2.829a1 1 0 101.415-1.415L11 9.586V6z" clipRule="evenodd" />
                  </svg>
                  <span>Trained in {Math.floor(product.trainingTime / 3600)}h {Math.floor((product.trainingTime % 3600) / 60)}m</span>
                </div>
              </div>
              
              <div className="mt-4 flex items-center justify-between">
                <div className="text-2xl font-bold text-gray-900">
                  {product.price} ETH
                </div>
                <button
                  onClick={() => handlePurchaseClick(product)}
                  disabled={isPurchasing[product.id]}
                  className="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md shadow-sm text-white bg-indigo-600 hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  {isPurchasing[product.id] ? 'Processing...' : 'Purchase'}
                </button>
              </div>
            </div>
            
            <div className="bg-gray-50 px-4 py-3 flex justify-between text-sm border-t border-gray-200">
              <a
                href={`${IPFS_GATEWAY}${product.aiModelHash}`}
                target="_blank"
                rel="noopener noreferrer"
                className="text-indigo-600 hover:text-indigo-900 font-medium"
              >
                View Model
              </a>
              {product.datasetHash && (
                <a
                  href={`${IPFS_GATEWAY}${product.datasetHash}`}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="text-indigo-600 hover:text-indigo-900 font-medium"
                >
                  View Dataset
                </a>
              )}
            </div>
          </div>
        ))}
      </div>

      {/* Purchase Modal */}
      {showPurchaseModal && selectedProduct && (
        <div className="fixed z-10 inset-0 overflow-y-auto">
          <div className="flex items-center justify-center min-h-screen pt-4 px-4 pb-20 text-center sm:block sm:p-0">
            <div className="fixed inset-0 transition-opacity" aria-hidden="true">
              <div className="absolute inset-0 bg-gray-500 opacity-75"></div>
            </div>

            <span className="hidden sm:inline-block sm:align-middle sm:h-screen" aria-hidden="true">&#8203;</span>
            
            <div className="inline-block align-bottom bg-white rounded-lg px-4 pt-5 pb-4 text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-lg sm:w-full sm:p-6">
              <div>
                <div className="mt-3 text-center sm:mt-5">
                  <h3 className="text-lg leading-6 font-medium text-gray-900">
                    Purchase {selectedProduct.name}
                  </h3>
                  <div className="mt-2">
                    <p className="text-sm text-gray-500">
                      {selectedProduct.description}
                    </p>
                    
                    <div className="mt-4">
                      <div className="flex items-center justify-center space-x-4">
                        <button
                          onClick={() => setPurchaseType('one-time')}
                          className={`px-4 py-2 rounded-md ${purchaseType === 'one-time' ? 'bg-indigo-100 text-indigo-700 border border-indigo-300' : 'bg-white text-gray-700 border border-gray-300'}`}
                        >
                          One-time
                        </button>
                        <button
                          onClick={() => setPurchaseType('subscription')}
                          className={`px-4 py-2 rounded-md ${purchaseType === 'subscription' ? 'bg-indigo-100 text-indigo-700 border border-indigo-300' : 'bg-white text-gray-700 border border-gray-300'}`}
                        >
                          Subscription
                        </button>
                      </div>
                      
                      {purchaseType === 'subscription' && (
                        <div className="mt-4">
                          <label htmlFor="months" className="block text-sm font-medium text-gray-700">
                            Number of months
                          </label>
                          <div className="mt-1">
                            <input
                              type="number"
                              min="1"
                              max="12"
                              value={subscriptionMonths}
                              onChange={(e) => setSubscriptionMonths(parseInt(e.target.value) || 1)}
                              className="shadow-sm focus:ring-indigo-500 focus:border-indigo-500 block w-full sm:text-sm border-gray-300 rounded-md"
                            />
                          </div>
                        </div>
                      )}
                      
                      <div className="mt-4 p-4 bg-gray-50 rounded-md">
                        <div className="flex justify-between">
                          <span className="text-sm font-medium text-gray-500">Price per {purchaseType === 'one-time' ? 'item' : 'month'}</span>
                          <span className="text-sm font-medium text-gray-900">{selectedProduct.price} ETH</span>
                        </div>
                        {purchaseType === 'subscription' && (
                          <div className="mt-1 flex justify-between">
                            <span className="text-sm font-medium text-gray-500">Duration</span>
                            <span className="text-sm font-medium text-gray-900">{subscriptionMonths} month{subscriptionMonths > 1 ? 's' : ''}</span>
                          </div>
                        )}
                        <div className="mt-2 pt-2 border-t border-gray-200 flex justify-between">
                          <span className="text-base font-medium text-gray-900">Total</span>
                          <span className="text-base font-bold text-indigo-600">
                            {(selectedProduct.price * (purchaseType === 'subscription' ? subscriptionMonths : 1)).toFixed(4)} ETH
                          </span>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div className="mt-5 sm:mt-6 sm:grid sm:grid-cols-2 sm:gap-3 sm:grid-flow-row-dense">
                <button
                  type="button"
                  onClick={handleConfirmPurchase}
                  disabled={isPurchasing[selectedProduct.id]}
                  className="w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-indigo-600 text-base font-medium text-white hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 sm:col-start-2 sm:text-sm disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  {isPurchasing[selectedProduct.id] ? 'Processing...' : 'Confirm Purchase'}
                </button>
                <button
                  type="button"
                  onClick={() => setShowPurchaseModal(false)}
                  className="mt-3 w-full inline-flex justify-center rounded-md border border-gray-300 shadow-sm px-4 py-2 bg-white text-base font-medium text-gray-700 hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 sm:mt-0 sm:col-start-1 sm:text-sm"
                >
                  Cancel
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </>
  );
};

export default ProductList;
