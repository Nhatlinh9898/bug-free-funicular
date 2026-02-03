import axios from 'axios';
import config from '../../utils/config';
import logger from '../../utils/logger';

class AIService {
  constructor() {
    this.client = axios.create({
      baseURL: 'https://api.openai.com/v1',
      headers: {
        'Authorization': `Bearer ${config.ai.openai.apiKey}`,
        'Content-Type': 'application/json'
      }
    });
  }

  /**
   * Generate text using OpenAI's API
   * @param {string} prompt - The text prompt to generate from
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Generated text and usage statistics
   */
  async generateText(prompt, options = {}) {
    try {
      const response = await this.client.post('/chat/completions', {
        model: options.model || config.ai.openai.model,
        messages: [{ role: 'user', content: prompt }],
        temperature: options.temperature || 0.7,
        max_tokens: options.max_tokens || 1000,
        top_p: options.top_p || 1,
        frequency_penalty: options.frequency_penalty || 0,
        presence_penalty: options.presence_penalty || 0
      });

      return {
        text: response.data.choices[0].message.content,
        usage: response.data.usage,
        model: response.data.model
      };
    } catch (error) {
      logger.error('Error generating text:', error);
      throw new Error(`Failed to generate text: ${error.message}`);
    }
  }

  /**
   * Generate images using OpenAI's API
   * @param {string} prompt - Description of the image to generate
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Generated image URL and metadata
   */
  async generateImage(prompt, options = {}) {
    try {
      const response = await this.client.post('/images/generations', {
        prompt,
        n: options.count || 1,
        size: options.size || '1024x1024',
        response_format: options.response_format || 'url'
      });

      return {
        url: response.data.data[0].url,
        created: response.data.created,
        model: response.data.model
      };
    } catch (error) {
      logger.error('Error generating image:', error);
      throw new Error(`Failed to generate image: ${error.message}`);
    }
  }

  /**
   * Analyze text content
   * @param {string} text - Text to analyze
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Analysis results and usage statistics
   */
  async analyzeText(text, options = {}) {
    try {
      const systemPrompt = 'Analyze this text and provide insights about its content, sentiment, and key points.';
      const response = await this.client.post('/chat/completions', {
        model: options.model || config.ai.openai.model,
        messages: [
          { role: 'system', content: systemPrompt },
          { role: 'user', content: text }
        ],
        temperature: options.temperature || 0.5
      });

      return {
        analysis: response.data.choices[0].message.content,
        usage: response.data.usage
      };
    } catch (error) {
      logger.error('Error analyzing text:', error);
      throw new Error(`Failed to analyze text: ${error.message}`);
    }
  }

  /**
   * Summarize text
   * @param {string} text - Text to summarize
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Summary and usage statistics
   */
  async summarizeText(text, options = {}) {
    try {
      const systemPrompt = 'Summarize this text in a concise and clear manner.';
      const response = await this.client.post('/chat/completions', {
        model: options.model || config.ai.openai.model,
        messages: [
          { role: 'system', content: systemPrompt },
          { role: 'user', content: text }
        ],
        temperature: options.temperature || 0.5,
        max_tokens: options.max_tokens || 200
      });

      return {
        summary: response.data.choices[0].message.content,
        usage: response.data.usage
      };
    } catch (error) {
      logger.error('Error summarizing text:', error);
      throw new Error(`Failed to summarize text: ${error.message}`);
    }
  }

  /**
   * Translate text to a target language
   * @param {string} text - Text to translate
   * @param {string} targetLanguage - Target language code
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Translation and usage statistics
   */
  async translateText(text, targetLanguage, options = {}) {
    try {
      const systemPrompt = `Translate this text to ${targetLanguage}`;
      const response = await this.client.post('/chat/completions', {
        model: options.model || config.ai.openai.model,
        messages: [
          { role: 'system', content: systemPrompt },
          { role: 'user', content: text }
        ],
        temperature: options.temperature || 0.3
      });

      return {
        translation: response.data.choices[0].message.content,
        usage: response.data.usage
      };
    } catch (error) {
      logger.error('Error translating text:', error);
      throw new Error(`Failed to translate text: ${error.message}`);
    }
  }

  /**
   * Generate text embeddings
   * @param {string} text - Text to generate embeddings for
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Embedding vector and usage statistics
   */
  async generateEmbedding(text, options = {}) {
    try {
      const response = await this.client.post('/embeddings', {
        model: options.model || 'text-embedding-ada-002',
        input: text
      });

      return {
        embedding: response.data.data[0].embedding,
        usage: response.data.usage
      };
    } catch (error) {
      logger.error('Error generating embedding:', error);
      throw new Error(`Failed to generate embedding: ${error.message}`);
    }
  }

  /**
   * Generate code completion
   * @param {string} code - Partial code to complete
   * @param {string} language - Programming language
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Code completion
   */
  async generateCodeCompletion(code, language, options = {}) {
    try {
      const response = await this.client.post('/completions', {
        model: options.model || 'code-davinci-002',
        prompt: code,
        temperature: options.temperature || 0.5,
        max_tokens: options.max_tokens || 200
      });

      return {
        completion: response.data.choices[0].text,
        usage: response.data.usage
      };
    } catch (error) {
      logger.error('Error generating code completion:', error);
      throw new Error(`Failed to generate code completion: ${error.message}`);
    }
  }

  /**
   * Generate code explanation
   * @param {string} code - Code to explain
   * @param {string} language - Programming language
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Code explanation
   */
  async generateCodeExplanation(code, language, options = {}) {
    try {
      const response = await this.client.post('/chat/completions', {
        model: options.model || 'code-davinci-002',
        messages: [
          { role: 'system', content: `Explain this ${language} code in detail.` },
          { role: 'user', content: code }
        ],
        temperature: options.temperature || 0.5
      });

      return {
        explanation: response.data.choices[0].message.content,
        usage: response.data.usage
      };
    } catch (error) {
      logger.error('Error generating code explanation:', error);
      throw new Error(`Failed to generate code explanation: ${error.message}`);
    }
  }

  /**
   * Generate data analysis
   * @param {string} data - Data to analyze
   * @param {string} format - Data format
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Data analysis
   */
  async generateDataAnalysis(data, format, options = {}) {
    try {
      const response = await this.client.post('/chat/completions', {
        model: options.model || config.ai.openai.model,
        messages: [
          { role: 'system', content: `Analyze this ${format} data and provide insights.` },
          { role: 'user', content: data }
        ],
        temperature: options.temperature || 0.7
      });

      return {
        analysis: response.data.choices[0].message.content,
        usage: response.data.usage
      };
    } catch (error) {
      logger.error('Error generating data analysis:', error);
      throw new Error(`Failed to generate data analysis: ${error.message}`);
    }
  }

  /**
   * Generate data visualization
   * @param {string} data - Data to visualize
   * @param {string} format - Data format
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Visualization code
   */
  async generateVisualization(data, format, options = {}) {
    try {
      const response = await this.client.post('/chat/completions', {
        model: options.model || config.ai.openai.model,
        messages: [
          { role: 'system', content: `Generate visualization code for this ${format} data.` },
          { role: 'user', content: data }
        ],
        temperature: options.temperature || 0.7
      });

      return {
        visualization: response.data.choices[0].message.content,
        usage: response.data.usage
      };
    } catch (error) {
      logger.error('Error generating visualization:', error);
      throw new Error(`Failed to generate visualization: ${error.message}`);
    }
  }

  /**
   * Generate predictive analytics
   * @param {string} data - Historical data
   * @param {string} target - Prediction target
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Predictive analysis
   */
  async generatePredictiveAnalytics(data, target, options = {}) {
    try {
      const response = await this.client.post('/chat/completions', {
        model: options.model || config.ai.openai.model,
        messages: [
          { role: 'system', content: `Generate predictive analysis for ${target} based on this historical data.` },
          { role: 'user', content: data }
        ],
        temperature: options.temperature || 0.7
      });

      return {
        analysis: response.data.choices[0].message.content,
        usage: response.data.usage
      };
    } catch (error) {
      logger.error('Error generating predictive analytics:', error);
      throw new Error(`Failed to generate predictive analytics: ${error.message}`);
    }
  }
}

export default new AIService();
