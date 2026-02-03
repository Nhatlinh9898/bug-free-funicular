import { AIService } from '../gm/aiService';

class ContentGeneration {
  constructor() {
    this.aiService = AIService;
  }

  /**
   * Generate blog post
   * @param {string} topic - Blog topic
   * @param {string} tone - Writing tone
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Blog post
   */
  async generateBlog(topic, tone, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a blog post about ${topic} with ${tone} tone:`,
        {
          temperature: 0.7,
          max_tokens: 1000
        }
      );

      return {
        post: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate blog post: ${error.message}`);
    }
  }

  /**
   * Generate article outline
   * @param {string} topic - Article topic
   * @param {number} sections - Number of sections
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Article outline
   */
  async generateOutline(topic, sections = 5, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate an outline for an article about ${topic} with ${sections} sections:`,
        {
          temperature: 0.7,
          max_tokens: 300
        }
      );

      const outline = response.text.split('\n').filter(section => section.trim());
      return {
        outline: outline.map(section => ({
          text: section,
          usage: response.usage
        })),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate outline: ${error.message}`);
    }
  }

  /**
   * Generate social media post
   * @param {string} platform - Social media platform
   * @param {string} content - Post content
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Social media post
   */
  async generateSocialPost(platform, content, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a ${platform} post:\n${content}\n\nPost:`,
        {
          temperature: 0.7,
          max_tokens: 280 // Twitter-like character limit
        }
      );

      return {
        post: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate social post: ${error.message}`);
    }
  }

  /**
   * Generate email newsletter
   * @param {string} topic - Newsletter topic
   * @param {string} audience - Target audience
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Newsletter
   */
  async generateNewsletter(topic, audience, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate an email newsletter about ${topic} for ${audience}:`,
        {
          temperature: 0.7,
          max_tokens: 1000
        }
      );

      return {
        newsletter: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate newsletter: ${error.message}`);
    }
  }

  /**
   * Generate content strategy
   * @param {string} goal - Content goal
   * @param {string} audience - Target audience
   * @param {number} weeks - Number of weeks
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Content strategy
   */
  async generateStrategy(goal, audience, weeks, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a ${weeks}-week content strategy:\nGoal: ${goal}\nAudience: ${audience}\n\nStrategy:`,
        {
          temperature: 0.7,
          max_tokens: 1000
        }
      );

      return {
        strategy: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate content strategy: ${error.message}`);
    }
  }

  /**
   * Generate content calendar
   * @param {string} topics - List of topics
   * @param {number} weeks - Number of weeks
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Content calendar
   */
  async generateCalendar(topics, weeks, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a ${weeks}-week content calendar for these topics:\n${topics}\n\nCalendar:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      const calendar = response.text.split('\n\n').filter(entry => entry.trim());
      return {
        calendar: calendar.map(entry => ({
          text: entry,
          usage: response.usage
        })),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate content calendar: ${error.message}`);
    }
  }

  /**
   * Generate content optimization
   * @param {string} content - Content to optimize
   * @param {string} platform - Target platform
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Optimized content
   */
  async optimizeContent(content, platform, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Optimize this content for ${platform}:\n${content}\n\nOptimized Content:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      return {
        optimized: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to optimize content: ${error.message}`);
    }
  }

  /**
   * Generate content analysis
   * @param {string} content - Content to analyze
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Content analysis
   */
  async analyzeContent(content, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Analyze this content:\n${content}\n\nAnalysis:`,
        {
          temperature: 0.5,
          max_tokens: 500
        }
      );

      return {
        analysis: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to analyze content: ${error.message}`);
    }
  }

  /**
   * Generate content improvement suggestions
   * @param {string} content - Content to improve
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Improvement suggestions
   */
  async generateImprovements(content, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Provide improvement suggestions for this content:\n${content}\n\nSuggestions:`,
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
   * Generate content metrics
   * @param {string} content - Content to analyze
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Content metrics
   */
  async generateMetrics(content, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate metrics for this content:\n${content}\n\nMetrics:`,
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
      throw new Error(`Failed to generate content metrics: ${error.message}`);
    }
  }

  /**
   * Generate content tags
   * @param {string} content - Content to tag
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of tags
   */
  async generateTags(content, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate relevant tags for this content:\n${content}\n\nTags:`,
        {
          temperature: 0.5,
          max_tokens: 100
        }
      );

      const tags = response.text.split(',').map(tag => tag.trim());
      return {
        tags,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate content tags: ${error.message}`);
    }
  }
}

export default new ContentGeneration();
