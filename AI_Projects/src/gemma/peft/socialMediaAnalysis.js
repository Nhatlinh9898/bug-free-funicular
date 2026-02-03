import { AIService } from '../gm/aiService';

class SocialMediaAnalysis {
  constructor() {
    this.aiService = AIService;
  }

  /**
   * Analyze social media post sentiment
   * @param {string} post - Social media post text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Sentiment analysis results
   */
  async analyzePostSentiment(post, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Analyze the sentiment of this social media post:\n${post}\n\nAnalysis:`,
        {
          temperature: 0.2,
          max_tokens: 100
        }
      );

      const scoreMatch = response.text.match(/score:\s*(-?\d+(?:\.\d+)?)/i);
      const score = scoreMatch ? parseFloat(scoreMatch[1]) : 0;

      return {
        sentiment: score >= 0.5 ? 'positive' : score <= -0.5 ? 'negative' : 'neutral',
        score,
        analysis: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to analyze post sentiment: ${error.message}`);
    }
  }

  /**
   * Generate social media post
   * @param {string} topic - Post topic
   * @param {string} targetAudience - Target audience description
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Generated post
   */
  async generatePost(topic, targetAudience, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a social media post about ${topic} for ${targetAudience}:`,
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
      throw new Error(`Failed to generate post: ${error.message}`);
    }
  }

  /**
   * Generate social media campaign
   * @param {string} campaignGoal - Campaign goal
   * @param {string} targetAudience - Target audience
   * @param {number} postsCount - Number of posts to generate
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of campaign posts
   */
  async generateCampaign(campaignGoal, targetAudience, postsCount = 5, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a social media campaign with ${postsCount} posts:\nGoal: ${campaignGoal}\nAudience: ${targetAudience}\n\nPosts:`,
        {
          temperature: 0.7,
          max_tokens: 1000
        }
      );

      const posts = response.text.split('\n\n').filter(post => post.trim());
      return {
        posts: posts.map(post => ({
          text: post,
          usage: response.usage
        })),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate campaign: ${error.message}`);
    }
  }

  /**
   * Generate social media engagement strategy
   * @param {string} brand - Brand name
   * @param {string} targetAudience - Target audience
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Engagement strategy
   */
  async generateEngagementStrategy(brand, targetAudience, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a social media engagement strategy for ${brand} targeting ${targetAudience}:`,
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
      throw new Error(`Failed to generate engagement strategy: ${error.message}`);
    }
  }

  /**
   * Generate social media content schedule
   * @param {string} brand - Brand name
   * @param {string} contentTypes - Types of content to schedule
   * @param {number} days - Number of days to schedule
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Content schedule
   */
  async generateContentSchedule(brand, contentTypes, days = 7, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a social media content schedule for ${days} days:\nBrand: ${brand}\nContent Types: ${contentTypes}\n\nSchedule:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      // Parse schedule in format: Day: Content
      const schedule = response.text.split('\n')
        .filter(line => line.trim())
        .map(line => {
          const [day, content] = line.split(':').map(part => part.trim());
          return { day, content };
        });

      return {
        schedule,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate content schedule: ${error.message}`);
    }
  }

  /**
   * Generate social media analytics report
   * @param {string} metrics - Metrics to analyze
   * @param {string} timePeriod - Time period
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Analytics report
   */
  async generateAnalyticsReport(metrics, timePeriod, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a social media analytics report:\nMetrics: ${metrics}\nTime Period: ${timePeriod}\n\nReport:`,
        {
          temperature: 0.5,
          max_tokens: 500
        }
      );

      return {
        report: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate analytics report: ${error.message}`);
    }
  }

  /**
   * Generate social media content ideas
   * @param {string} brand - Brand name
   * @param {string} targetAudience - Target audience
   * @param {number} count - Number of ideas to generate
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of content ideas
   */
  async generateContentIdeas(brand, targetAudience, count = 5, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate ${count} social media content ideas for ${brand} targeting ${targetAudience}:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      const ideas = response.text.split('\n\n').filter(idea => idea.trim());
      return {
        ideas: ideas.map(idea => ({
          text: idea,
          usage: response.usage
        })),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate content ideas: ${error.message}`);
    }
  }

  /**
   * Generate social media hashtag suggestions
   * @param {string} topic - Topic for hashtags
   * @param {number} count - Number of hashtags to generate
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of hashtags
   */
  async generateHashtags(topic, count = 5, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate ${count} relevant hashtags for ${topic}:`,
        {
          temperature: 0.7,
          max_tokens: 100
        }
      );

      const hashtags = response.text.split(',').map(tag => tag.trim());
      return {
        hashtags: hashtags.slice(0, count),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate hashtags: ${error.message}`);
    }
  }
}

export default new SocialMediaAnalysis();
