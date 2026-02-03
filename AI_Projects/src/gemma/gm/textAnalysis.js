import { AIService } from './aiService';

class TextAnalysis {
  constructor() {
    this.aiService = AIService;
  }

  /**
   * Extract key phrases from text
   * @param {string} text - Input text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of key phrases
   */
  async extractKeyPhrases(text, options = {}) {
    try {
      const systemPrompt = 'Extract key phrases and concepts from this text.';
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nText: ${text}\n\nKey phrases:`,
        {
          temperature: options.temperature || 0.3,
          max_tokens: options.max_tokens || 200
        }
      );

      // Parse the response to extract phrases
      const phrases = response.text.split(',').map(phrase => phrase.trim());
      return {
        phrases,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to extract key phrases: ${error.message}`);
    }
  }

  /**
   * Analyze text sentiment
   * @param {string} text - Input text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Sentiment analysis results
   */
  async analyzeSentiment(text, options = {}) {
    try {
      const systemPrompt = 'Analyze the sentiment of this text and provide a score from -1 to 1.';
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nText: ${text}\n\nAnalysis:`,
        {
          temperature: options.temperature || 0.2,
          max_tokens: options.max_tokens || 100
        }
      );

      // Parse the sentiment score
      const scoreMatch = response.text.match(/score:\s*(-?\d+(?:\.\d+)?)/i);
      const score = scoreMatch ? parseFloat(scoreMatch[1]) : 0;

      return {
        sentiment: score >= 0.5 ? 'positive' : score <= -0.5 ? 'negative' : 'neutral',
        score,
        analysis: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to analyze sentiment: ${error.message}`);
    }
  }

  /**
   * Generate text tags
   * @param {string} text - Input text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of generated tags
   */
  async generateTags(text, options = {}) {
    try {
      const systemPrompt = 'Generate relevant tags for this content.';
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nContent: ${text}\n\nTags:`,
        {
          temperature: options.temperature || 0.5,
          max_tokens: options.max_tokens || 100
        }
      );

      // Parse the tags
      const tags = response.text.split(',').map(tag => tag.trim());
      return {
        tags,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate tags: ${error.message}`);
    }
  }

  /**
   * Generate questions from text
   * @param {string} text - Input text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of generated questions
   */
  async generateQuestions(text, options = {}) {
    try {
      const systemPrompt = 'Generate relevant questions based on this content.';
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nContent: ${text}\n\nQuestions:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: options.max_tokens || 300
        }
      );

      // Parse the questions
      const questions = response.text.split('\n').filter(q => q.trim());
      return {
        questions,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate questions: ${error.message}`);
    }
  }

  /**
   * Generate writing suggestions
   * @param {string} text - Input text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of writing suggestions
   */
  async generateSuggestions(text, options = {}) {
    try {
      const systemPrompt = 'Provide suggestions to improve this writing.';
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nText: ${text}\n\nSuggestions:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: options.max_tokens || 300
        }
      );

      // Parse the suggestions
      const suggestions = response.text.split('\n').filter(s => s.trim());
      return {
        suggestions,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate suggestions: ${error.message}`);
    }
  }

  /**
   * Generate content outline
   * @param {string} text - Input text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Content outline
   */
  async generateOutline(text, options = {}) {
    try {
      const systemPrompt = 'Generate an outline for this content.';
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nContent: ${text}\n\nOutline:`,
        {
          temperature: options.temperature || 0.5,
          max_tokens: options.max_tokens || 300
        }
      );

      // Parse the outline
      const outline = response.text.split('\n').filter(s => s.trim());
      return {
        outline,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate outline: ${error.message}`);
    }
  }

  /**
   * Generate content structure
   * @param {string} text - Input text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Content structure
   */
  async generateStructure(text, options = {}) {
    try {
      const systemPrompt = 'Analyze the structure of this content and provide a breakdown.';
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nContent: ${text}\n\nStructure:`,
        {
          temperature: options.temperature || 0.5,
          max_tokens: options.max_tokens || 500
        }
      );

      return {
        structure: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate structure: ${error.message}`);
    }
  }

  /**
   * Generate content summary with bullet points
   * @param {string} text - Input text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Bullet point summary
   */
  async generateBulletPoints(text, options = {}) {
    try {
      const systemPrompt = 'Generate a bullet point summary of this content.';
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nContent: ${text}\n\nSummary:`,
        {
          temperature: options.temperature || 0.5,
          max_tokens: options.max_tokens || 300
        }
      );

      // Parse the bullet points
      const bulletPoints = response.text.split('\n').filter(s => s.trim());
      return {
        bulletPoints,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate bullet points: ${error.message}`);
    }
  }

  /**
   * Generate content comparison
   * @param {string} text1 - First text
   * @param {string} text2 - Second text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Comparison analysis
   */
  async generateComparison(text1, text2, options = {}) {
    try {
      const systemPrompt = 'Compare these two pieces of content and provide insights.';
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nFirst content:\n${text1}\n\nSecond content:\n${text2}\n\nComparison:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: options.max_tokens || 500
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
   * Generate content expansion
   * @param {string} text - Input text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Expanded content
   */
  async generateExpansion(text, options = {}) {
    try {
      const systemPrompt = 'Expand and elaborate on this content.';
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nContent: ${text}\n\nExpanded version:`,
        {
          temperature: options.temperature || 0.7,
          max_tokens: options.max_tokens || 1000
        }
      );

      return {
        expanded: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate expansion: ${error.message}`);
    }
  }

  /**
   * Generate content simplification
   * @param {string} text - Input text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Simplified content
   */
  async generateSimplification(text, options = {}) {
    try {
      const systemPrompt = 'Simplify this content while maintaining key information.';
      const response = await this.aiService.generateText(
        `${systemPrompt}\n\nContent: ${text}\n\nSimplified version:`,
        {
          temperature: options.temperature || 0.5,
          max_tokens: options.max_tokens || 500
        }
      );

      return {
        simplified: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate simplification: ${error.message}`);
    }
  }
}

export default new TextAnalysis();
