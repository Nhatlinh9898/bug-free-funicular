import { AIService } from '../gm/aiService';

class ProductRecommendations {
  constructor() {
    this.aiService = AIService;
  }

  /**
   * Generate product recommendations
   * @param {string} customerProfile - Customer profile
   * @param {string} category - Product category
   * @param {number} count - Number of recommendations
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of recommendations
   */
  async generateRecommendations(customerProfile, category, count = 5, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate ${count} product recommendations for this customer:\nProfile: ${customerProfile}\nCategory: ${category}\n\nRecommendations:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      const recommendations = response.text.split('\n\n').filter(item => item.trim());
      return {
        recommendations: recommendations.map(item => ({
          text: item,
          usage: response.usage
        })),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate recommendations: ${error.message}`);
    }
  }

  /**
   * Generate product description
   * @param {string} product - Product details
   * @param {string} targetAudience - Target audience
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Product description
   */
  async generateDescription(product, targetAudience, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a compelling product description for this audience:\nProduct: ${product}\nAudience: ${targetAudience}\n\nDescription:`,
        {
          temperature: 0.7,
          max_tokens: 300
        }
      );

      return {
        description: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate description: ${error.message}`);
    }
  }

  /**
   * Generate product comparison
   * @param {Array} products - List of products to compare
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Product comparison
   */
  async generateComparison(products, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Compare these products:\n${products.join('\n')}\n\nComparison:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      return {
        comparison: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate comparison: ${error.message}`);
    }
  }

  /**
   * Generate product pricing strategy
   * @param {string} product - Product details
   * @param {string} market - Market conditions
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Pricing strategy
   */
  async generatePricing(product, market, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a pricing strategy for this product:\nProduct: ${product}\nMarket: ${market}\n\nPricing Strategy:`,
        {
          temperature: 0.7,
          max_tokens: 300
        }
      );

      return {
        strategy: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate pricing strategy: ${error.message}`);
    }
  }

  /**
   * Generate product launch strategy
   * @param {string} product - Product details
   * @param {string} market - Market conditions
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Launch strategy
   */
  async generateLaunch(product, market, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a product launch strategy:\nProduct: ${product}\nMarket: ${market}\n\nLaunch Strategy:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      return {
        strategy: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate launch strategy: ${error.message}`);
    }
  }

  /**
   * Generate product marketing content
   * @param {string} product - Product details
   * @param {string} format - Content format (email, social, etc.)
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Marketing content
   */
  async generateContent(product, format, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate ${format} marketing content for this product:\n${product}\n\nContent:`,
        {
          temperature: 0.7,
          max_tokens: 300
        }
      );

      return {
        content: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate marketing content: ${error.message}`);
    }
  }

  /**
   * Generate product sales pitch
   * @param {string} product - Product details
   * @param {string} audience - Target audience
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Sales pitch
   */
  async generatePitch(product, audience, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a sales pitch for this audience:\nProduct: ${product}\nAudience: ${audience}\n\nPitch:`,
        {
          temperature: 0.7,
          max_tokens: 300
        }
      );

      return {
        pitch: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate sales pitch: ${error.message}`);
    }
  }

  /**
   * Generate product FAQ
   * @param {string} product - Product details
   * @param {number} questions - Number of questions
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of FAQ entries
   */
  async generateFAQ(product, questions = 5, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate ${questions} FAQ entries for this product:\n${product}\n\nFAQ:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      const faq = response.text.split('\n\n').filter(entry => entry.trim());
      return {
        faq: faq.map(entry => ({
          text: entry,
          usage: response.usage
        })),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate FAQ: ${error.message}`);
    }
  }

  /**
   * Generate product improvement suggestions
   * @param {string} product - Product details
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Improvement suggestions
   */
  async generateImprovements(product, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate improvement suggestions for this product:\n${product}\n\nSuggestions:`,
        {
          temperature: 0.7,
          max_tokens: 300
        }
      );

      const suggestions = response.text.split('\n').filter(suggestion => suggestion.trim());
      return {
        suggestions,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate improvement suggestions: ${error.message}`);
    }
  }

  /**
   * Generate product metrics
   * @param {string} product - Product details
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Product metrics
   */
  async generateMetrics(product, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate key metrics for this product:\n${product}\n\nMetrics:`,
        {
          temperature: 0.5,
          max_tokens: 200
        }
      );

      return {
        metrics: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate metrics: ${error.message}`);
    }
  }
}

export default new ProductRecommendations();
