import axios from 'axios';
import config from '../utils/config';
import logger from '../utils/logger';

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
}

export default new AIService();
