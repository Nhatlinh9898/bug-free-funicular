import { AIService } from '../gm/aiService';

class SEOAnalysis {
  constructor() {
    this.aiService = AIService;
  }

  /**
   * Generate SEO keywords
   * @param {string} content - Content to analyze
   * @param {number} count - Number of keywords
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of SEO keywords
   */
  async generateKeywords(content, count = 10, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate ${count} SEO keywords for this content:\n${content}\n\nKeywords:`,
        {
          temperature: 0.5,
          max_tokens: 200
        }
      );

      const keywords = response.text.split(',').map(keyword => keyword.trim());
      return {
        keywords,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate SEO keywords: ${error.message}`);
    }
  }

  /**
   * Generate SEO title
   * @param {string} content - Content to analyze
   * @param {string} keywords - Target keywords
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} SEO title
   */
  async generateTitle(content, keywords, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate an SEO-optimized title for this content:\nContent: ${content}\nKeywords: ${keywords}\n\nTitle:`,
        {
          temperature: 0.7,
          max_tokens: 100
        }
      );

      return {
        title: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate SEO title: ${error.message}`);
    }
  }

  /**
   * Generate meta description
   * @param {string} content - Content to analyze
   * @param {string} keywords - Target keywords
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Meta description
   */
  async generateMetaDescription(content, keywords, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate an SEO-optimized meta description:\nContent: ${content}\nKeywords: ${keywords}\n\nMeta Description:`,
        {
          temperature: 0.7,
          max_tokens: 160 // Standard meta description length
        }
      );

      return {
        description: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate meta description: ${error.message}`);
    }
  }

  /**
   * Generate SEO content optimization
   * @param {string} content - Content to optimize
   * @param {string} keywords - Target keywords
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Optimized content
   */
  async optimizeContent(content, keywords, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Optimize this content for SEO:\nContent: ${content}\nKeywords: ${keywords}\n\nOptimized Content:`,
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
   * Generate SEO analysis
   * @param {string} content - Content to analyze
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} SEO analysis
   */
  async analyzeContent(content, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Analyze this content for SEO:\n${content}\n\nSEO Analysis:`,
        {
          temperature: 0.7,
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
   * Generate SEO improvement suggestions
   * @param {string} content - Content to analyze
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Improvement suggestions
   */
  async generateImprovements(content, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Provide SEO improvement suggestions for this content:\n${content}\n\nSuggestions:`,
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
   * Generate SEO metrics
   * @param {string} content - Content to analyze
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} SEO metrics
   */
  async generateMetrics(content, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate SEO metrics for this content:\n${content}\n\nMetrics:`,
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
      throw new Error(`Failed to generate SEO metrics: ${error.message}`);
    }
  }

  /**
   * Generate SEO content outline
   * @param {string} topic - Topic to write about
   * @param {string} keywords - Target keywords
   * @param {number} sections - Number of sections
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} SEO content outline
   */
  async generateOutline(topic, keywords, sections = 5, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate an SEO-optimized outline for ${topic} with ${sections} sections:\nKeywords: ${keywords}\n\nOutline:`,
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
      throw new Error(`Failed to generate SEO outline: ${error.message}`);
    }
  }

  /**
   * Generate SEO strategy
   * @param {string} business - Business description
   * @param {string} industry - Industry sector
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} SEO strategy
   */
  async generateStrategy(business, industry, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate an SEO strategy for:\nBusiness: ${business}\nIndustry: ${industry}\n\nStrategy:`,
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
      throw new Error(`Failed to generate SEO strategy: ${error.message}`);
    }
  }

  /**
   * Generate SEO competitor analysis
   * @param {string} competitors - List of competitors
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Competitor analysis
   */
  async generateCompetitorAnalysis(competitors, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Analyze SEO strategy of these competitors:\n${competitors}\n\nAnalysis:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      return {
        analysis: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate competitor analysis: ${error.message}`);
    }
  }

  /**
   * Generate SEO content calendar
   * @param {string} topics - List of topics
   * @param {number} weeks - Number of weeks
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} SEO content calendar
   */
  async generateCalendar(topics, weeks, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a ${weeks}-week SEO content calendar for these topics:\n${topics}\n\nCalendar:`,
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
      throw new Error(`Failed to generate SEO calendar: ${error.message}`);
    }
  }

  /**
   * Generate SEO content pillars
   * @param {string} topic - Topic to analyze
   * @param {number} pillars - Number of pillars
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} SEO content pillars
   */
  async generatePillars(topic, pillars = 5, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate ${pillars} SEO content pillars for ${topic}:`,
        {
          temperature: 0.7,
          max_tokens: 300
        }
      );

      const pillars = response.text.split('\n').filter(pillar => pillar.trim());
      return {
        pillars,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate SEO pillars: ${error.message}`);
    }
  }
}

export default new SEOAnalysis();
