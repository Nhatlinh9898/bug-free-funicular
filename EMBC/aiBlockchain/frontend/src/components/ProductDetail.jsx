import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { ethers } from 'ethers';
import { IPFS_GATEWAY } from '../config';

const ProductDetail = ({ contract, account, onPurchase }) => {
  const { id } = useParams();
  const navigate = useNavigate();
  
  const [product, setProduct] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [isPurchasing, setIsPurchasing] = useState(false);
  const [purchaseType, setPurchaseType] = useState('oneTime'); // 'oneTime' or 'subscription'
  const [subscriptionDuration, setSubscriptionDuration] = useState(30); // days
  const [showPurchaseModal, setShowPurchaseModal] = useState(false);
  const [ratings, setRatings] = useState([]);
  const [averageRating, setAverageRating] = useState(0);
  const [activeTab, setActiveTab] = useState('overview');

  useEffect(() => {
    if (contract && id) {
      fetchProduct();
      fetchRatings();
    }
  }, [contract, id]);

  const fetchProduct = async () => {
    try {
      setLoading(true);
      setError('');
      
      const productData = await contract.products(id);
      
      // Check if product exists (id is not 0 and seller is not zero address)
      if (productData.id.toString() === '0' || productData.seller === '0x0000000000000000000000000000000000000000') {
        throw new Error('Product not found');
      }
      
      setProduct({
        id: productData.id.toString(),
        name: productData.name,
        description: productData.description,
        price: ethers.utils.formatEther(productData.price),
        seller: productData.seller,
        sold: productData.sold,
        aiModelHash: productData.aiModelHash,
        datasetHash: productData.datasetHash,
        accuracy: productData.accuracy.toString(),
        trainingTime: productData.trainingTime.toString(),
        timestamp: productData.timestamp.toString(),
        isSeller: productData.seller.toLowerCase() === account?.toLowerCase(),
        hasPurchased: false // Will be updated if we implement purchase checking
      });
      
      // Check if current user has purchased this product
      if (account) {
        try {
          const purchaseCount = await contract.purchaseCount();
          for (let i = 1; i <= purchaseCount; i++) {
            const purchase = await contract.purchases(i);
            if (
              purchase.buyer.toLowerCase() === account.toLowerCase() && 
              purchase.productId.toString() === id
            ) {
              setProduct(prev => ({
                ...prev,
                hasPurchased: true,
                purchaseType: purchase.isSubscribed ? 'subscription' : 'oneTime',
                purchaseDate: purchase.timestamp.toString(),
                subscriptionEnd: purchase.subscriptionEnd?.toString()
              }));
              break;
            }
          }
        } catch (err) {
          console.error('Error checking purchase status:', err);
        }
      }
    } catch (err) {
      console.error('Error fetching product:', err);
      setError('Failed to load product details. The product may not exist or there was an error connecting to the blockchain.');
    } finally {
      setLoading(false);
    }
  };

  const fetchRatings = async () => {
    if (!contract) return;
    
    try {
      const ratingCount = await contract.getProductRatings(id);
      
      if (ratingCount.length > 0) {
        const total = ratingCount.reduce((sum, r) => sum + parseInt(r.rating), 0);
        setAverageRating((total / ratingCount.length).toFixed(1));
        
        // Transform ratings data for display
        const formattedRatings = ratingCount.map(rating => ({
          id: rating.id,
          rater: rating.rater,
          rating: parseInt(rating.rating),
          review: rating.review,
          timestamp: rating.timestamp.toString()
        }));
        
        setRatings(formattedRatings);
      }
    } catch (err) {
      console.error('Error fetching ratings:', err);
    }
  };

  const handlePurchase = async (e) => {
    e.preventDefault();
    
    if (!contract || !account) {
      alert('Please connect your wallet to make a purchase');
      return;
    }
    
    if (product.isSeller) {
      alert('You cannot purchase your own product');
      return;
    }
    
    try {
      setIsPurchasing(true);
      
      // In a real implementation, you would call the purchase function on your contract
      // For now, we'll just simulate a transaction
      // Example:
      // const price = await contract.products(id).price;
      // const tx = purchaseType === 'oneTime'
      //   ? await contract.purchaseProduct(id, { value: price })
      //   : await contract.purchaseSubscription(id, subscriptionDuration, { value: price });
      // await tx.wait();
      
      // Simulate transaction
      await new Promise(resolve => setTimeout(resolve, 2000));
      
      // Call the onPurchase callback if provided
      if (onPurchase) {
        onPurchase({
          ...product,
          purchaseType,
          subscriptionDuration: purchaseType === 'subscription' ? subscriptionDuration : undefined
        });
      }
      
      // Close the modal and refresh product data
      setShowPurchaseModal(false);
      await fetchProduct();
      
      // Show success message
      alert(`Successfully ${purchaseType === 'oneTime' ? 'purchased' : 'subscribed to'} ${product.name}!`);
    } catch (err) {
      console.error('Error making purchase:', err);
      alert(`Failed to complete purchase: ${err.message}`);
    } finally {
      setIsPurchasing(false);
    }
  };

  const formatDate = (timestamp) => {
    if (!timestamp) return 'N/A';
    const date = new Date(parseInt(timestamp) * 1000);
    return date.toLocaleDateString() + ' ' + date.toLocaleTimeString();
  };

  const renderStars = (rating) => {
    return (
      <div className="flex items-center">
        {[1, 2, 3, 4, 5].map((star) => (
          <svg
            key={star}
            className={`h-5 w-5 ${star <= rating ? 'text-yellow-400' : 'text-gray-300'}`}
            fill="currentColor"
            viewBox="0 0 20 20"
          >
            <path d="M9.049 2.927c.3-.921 1.603-.921 1.902 0l1.07 3.292a1 1 0 00.95.69h3.462c.969 0 1.371 1.24.588 1.81l-2.8 2.034a1 1 0 00-.364 1.118l1.07 3.292c.3.921-.755 1.688-1.54 1.118l-2.8-2.034a1 1 0 00-1.175 0l-2.8 2.034c-.784.57-1.838-.197-1.539-1.118l1.07-3.292a1 1 0 00-.364-1.118L2.98 8.72c-.783-.57-.38-1.81.588-1.81h3.461a1 1 0 00.951-.69l1.07-3.292z" />
          </svg>
        ))}
        <span className="ml-2 text-sm text-gray-500">{rating.toFixed(1)}</span>
      </div>
    );
  };

  const renderPurchaseButton = () => {
    if (product.isSeller) {
      return (
        <button
          onClick={() => navigate(`/my-products`)}
          className="w-full flex justify-center py-3 px-4 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-indigo-600 hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500"
        >
          View in My Products
        </button>
      );
    }

    if (product.hasPurchased) {
      return (
        <div className="space-y-2">
          <button
            onClick={() => navigate('/my-purchases')}
            className="w-full flex justify-center py-3 px-4 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-green-600 hover:bg-green-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-green-500"
          >
            View in My Purchases
          </button>
          {product.purchaseType === 'subscription' && product.subscriptionEnd && (
            <p className="text-sm text-center text-gray-500">
              Subscription ends: {formatDate(product.subscriptionEnd)}
            </p>
          )}
        </div>
      );
    }

    return (
      <button
        onClick={() => setShowPurchaseModal(true)}
        className="w-full flex justify-center py-3 px-4 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-indigo-600 hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500"
      >
        Purchase for {product.price} ETH
      </button>
    );
  };

  if (loading) {
    return (
      <div className="flex justify-center items-center h-64">
        <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-indigo-500"></div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="bg-red-50 border-l-4 border-red-400 p-4">
        <div className="flex">
          <div className="flex-shrink-0">
            <svg className="h-5 w-5 text-red-400" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
              <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clipRule="evenodd" />
            </svg>
          </div>
          <div className="ml-3">
            <p className="text-sm text-red-700">{error}</p>
            <div className="mt-4">
              <button
                onClick={() => navigate('/')}
                className="text-sm font-medium text-indigo-600 hover:text-indigo-500"
              >
                &larr; Back to Marketplace
              </button>
            </div>
          </div>
        </div>
      </div>
    );
  }

  if (!product) {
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
            d="M9.172 16.172a4 4 0 015.656 0M9 10h.01M15 10h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"
          />
        </svg>
        <h3 className="mt-2 text-sm font-medium text-gray-900">Product not found</h3>
        <p className="mt-1 text-sm text-gray-500">The requested AI model could not be found.</p>
        <div className="mt-6">
          <button
            onClick={() => navigate('/')}
            className="inline-flex items-center px-4 py-2 border border-transparent shadow-sm text-sm font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500"
          >
            Browse AI Models
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="bg-white">
      <div className="max-w-7xl mx-auto px-4 py-8 sm:px-6 lg:px-8">
        <div className="lg:grid lg:grid-cols-2 lg:gap-x-8">
          {/* Product details */}
          <div>
            <div className="mb-4">
              <button
                onClick={() => navigate(-1)}
                className="text-sm font-medium text-indigo-600 hover:text-indigo-500"
              >
                &larr; Back to results
              </button>
            </div>
            
            <div className="mt-4">
              <h1 className="text-3xl font-extrabold tracking-tight text-gray-900 sm:text-4xl">
                {product.name}
              </h1>
              
              <div className="mt-4 flex items-center">
                {renderStars(averageRating || 0)}
                {ratings.length > 0 && (
                  <span className="ml-2 text-sm text-gray-500">
                    ({ratings.length} review{ratings.length !== 1 ? 's' : ''})
                  </span>
                )}
              </div>
              
              <p className="mt-6 text-gray-500">
                {product.description}
              </p>
              
              <div className="mt-6">
                <h2 className="text-sm font-medium text-gray-900">Model Details</h2>
                <div className="mt-4 grid grid-cols-2 gap-4">
                  <div>
                    <p className="text-sm text-gray-500">Accuracy</p>
                    <p className="text-sm font-medium text-gray-900">{product.accuracy}%</p>
                  </div>
                  <div>
                    <p className="text-sm text-gray-500">Training Time</p>
                    <p className="text-sm font-medium text-gray-900">{product.trainingTime} hours</p>
                  </div>
                  <div>
                    <p className="text-sm text-gray-500">Model Type</p>
                    <p className="text-sm font-medium text-gray-900">
                      {product.aiModelHash.endsWith('.h5') ? 'Keras' : 
                       product.aiModelHash.endsWith('.pth') ? 'PyTorch' : 
                       product.aiModelHash.endsWith('.pt') ? 'PyTorch' : 'AI Model'}
                    </p>
                  </div>
                  <div>
                    <p className="text-sm text-gray-500">Listed On</p>
                    <p className="text-sm font-medium text-gray-900">
                      {formatDate(product.timestamp)}
                    </p>
                  </div>
                </div>
              </div>
              
              <div className="mt-6">
                <h2 className="text-sm font-medium text-gray-900">Seller</h2>
                <div className="mt-2 flex items-center">
                  <div className="flex-shrink-0 h-10 w-10 rounded-full bg-indigo-100 flex items-center justify-center">
                    <span className="text-indigo-600 font-medium">
                      {product.seller.substring(0, 2).toUpperCase()}
                    </span>
                  </div>
                  <div className="ml-3">
                    <p className="text-sm font-medium text-gray-900">
                      {`${product.seller.substring(0, 6)}...${product.seller.substring(38)}`}
                    </p>
                    <p className="text-sm text-gray-500">
                      {product.isSeller ? 'You are the seller' : 'Verified Seller'}
                    </p>
                  </div>
                </div>
              </div>
              
              <div className="mt-8">
                <div className="flex items-center justify-between">
                  <p className="text-3xl font-extrabold text-gray-900">
                    {product.price} ETH
                  </p>
                  {product.sold && !product.isSeller && !product.hasPurchased && (
                    <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800">
                      Sold Out
                    </span>
                  )}
                </div>
                
                <div className="mt-6">
                  {renderPurchaseButton()}
                </div>
                
                <div className="mt-6 flex justify-center text-sm text-center text-gray-500">
                  <p>
                    Secure payment with Ethereum blockchain
                  </p>
                </div>
              </div>
            </div>
          </div>
          
          {/* Tabs */}
          <div className="mt-10 lg:mt-0">
            <div className="border-b border-gray-200">
              <nav className="-mb-px flex space-x-8">
                <button
                  onClick={() => setActiveTab('overview')}
                  className={`${activeTab === 'overview' ? 'border-indigo-500 text-indigo-600' : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'} whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm`}
                >
                  Overview
                </button>
                {ratings.length > 0 && (
                  <button
                    onClick={() => setActiveTab('reviews')}
                    className={`${activeTab === 'reviews' ? 'border-indigo-500 text-indigo-600' : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'} whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm`}
                  >
                    Reviews ({ratings.length})
                  </button>
                )}
              </nav>
            </div>
            
            <div className="mt-6">
              {activeTab === 'overview' ? (
                <div className="bg-gray-50 rounded-lg p-6">
                  <h3 className="text-lg font-medium text-gray-900 mb-4">Model Details</h3>
                  
                  <div className="prose prose-sm max-w-none">
                    <h4>Model Architecture</h4>
                    <p>
                      This AI model has been trained to achieve {product.accuracy}% accuracy on the validation dataset. 
                      The training process took approximately {product.trainingTime} hours on a high-performance GPU cluster.
                    </p>
                    
                    <h4 className="mt-4">Model Files</h4>
                    <ul>
                      <li>
                        <a 
                          href={`${IPFS_GATEWAY}${product.aiModelHash}`} 
                          target="_blank" 
                          rel="noopener noreferrer"
                          className="text-indigo-600 hover:text-indigo-800"
                        >
                          Download Model Weights
                        </a>
                      </li>
                      {product.datasetHash && (
                        <li>
                          <a 
                            href={`${IPFS_GATEWAY}${product.datasetHash}`} 
                            target="_blank" 
                            rel="noopener noreferrer"
                            className="text-indigo-600 hover:text-indigo-800"
                          >
                            Download Training Dataset
                          </a>
                        </li>
                      )}
                    </ul>
                    
                    <h4 className="mt-4">Usage Instructions</h4>
                    <p>
                      After purchase, you'll be able to download the model weights and integrate them into your application. 
                      The model is provided in a standard format compatible with most deep learning frameworks.
                    </p>
                    
                    <h4 className="mt-4">License</h4>
                    <p>
                      This model is licensed for commercial use. By purchasing, you agree to the terms of service.
                      Redistribution of this model is not permitted without explicit permission from the seller.
                    </p>
                  </div>
                </div>
              ) : (
                <div className="space-y-6">
                  {ratings.map((rating) => (
                    <div key={rating.id} className="border-b border-gray-200 pb-6">
                      <div className="flex items-center">
                        <div className="flex-shrink-0">
                          <div className="h-10 w-10 rounded-full bg-gray-200 flex items-center justify-center">
                            <span className="text-gray-600 font-medium">
                              {rating.rater.substring(0, 2).toUpperCase()}
                            </span>
                          </div>
                        </div>
                        <div className="ml-4">
                          <div className="text-sm font-medium text-gray-900">
                            {`${rating.rater.substring(0, 6)}...${rating.rater.substring(38)}`}
                          </div>
                          <div className="flex items-center mt-1">
                            {[1, 2, 3, 4, 5].map((star) => (
                              <svg
                                key={star}
                                className={`h-4 w-4 ${star <= rating.rating ? 'text-yellow-400' : 'text-gray-300'}`}
                                fill="currentColor"
                                viewBox="0 0 20 20"
                              >
                                <path d="M9.049 2.927c.3-.921 1.603-.921 1.902 0l1.07 3.292a1 1 0 00.95.69h3.462c.969 0 1.371 1.24.588 1.81l-2.8 2.034a1 1 0 00-.364 1.118l1.07 3.292c.3.921-.755 1.688-1.54 1.118l-2.8-2.034a1 1 0 00-1.175 0l-2.8 2.034c-.784.57-1.838-.197-1.539-1.118l1.07-3.292a1 1 0 00-.364-1.118L2.98 8.72c-.783-.57-.38-1.81.588-1.81h3.461a1 1 0 00.951-.69l1.07-3.292z" />
                              </svg>
                            ))}
                          </div>
                          <p className="mt-2 text-sm text-gray-600">
                            {rating.review || 'No review provided.'}
                          </p>
                          <p className="mt-1 text-xs text-gray-500">
                            {formatDate(rating.timestamp)}
                          </p>
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>
      </div>

      {/* Purchase Modal */}
      {showPurchaseModal && (
        <div className="fixed z-10 inset-0 overflow-y-auto">
          <div className="flex items-center justify-center min-h-screen pt-4 px-4 pb-20 text-center sm:block sm:p-0">
            <div className="fixed inset-0 transition-opacity" aria-hidden="true">
              <div className="absolute inset-0 bg-gray-500 opacity-75"></div>
            </div>

            <span className="hidden sm:inline-block sm:align-middle sm:h-screen" aria-hidden="true">
              &#8203;
            </span>

            <div className="inline-block align-bottom bg-white rounded-lg px-4 pt-5 pb-4 text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-lg sm:w-full sm:p-6">
              <div>
                <div className="mx-auto flex items-center justify-center h-12 w-12 rounded-full bg-green-100">
                  <svg className="h-6 w-6 text-green-600" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
                  </svg>
                </div>
                <div className="mt-3 text-center sm:mt-5">
                  <h3 className="text-lg leading-6 font-medium text-gray-900">
                    Purchase {product.name}
                  </h3>
                  <div className="mt-2">
                    <p className="text-sm text-gray-500">
                      Complete your purchase of this AI model.
                    </p>
                    
                    <div className="mt-6">
                      <div className="bg-gray-50 p-4 rounded-lg">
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
                            <p className="text-lg font-bold text-gray-900">{product.price} ETH</p>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div className="mt-5 sm:mt-6 sm:grid sm:grid-cols-2 sm:gap-3 sm:grid-flow-row-dense">
                <button
                  type="button"
                  onClick={handlePurchase}
                  disabled={isPurchasing}
                  className="w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-indigo-600 text-base font-medium text-white hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 sm:col-start-2 sm:text-sm disabled:opacity-50"
                >
                  {isPurchasing ? 'Processing...' : 'Confirm Purchase'}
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
    </div>
  );
};

export default ProductDetail;
