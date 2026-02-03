import { AIService } from '../gm/aiService';

class BusinessIntelligence {
  constructor() {
    this.aiService = AIService;
  }

  /**
   * Generate business report
   * @param {string} data - Business data
   * @param {string} period - Time period
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Business report
   */
  async generateReport(data, period, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a business report for ${period}:\n${data}\n\nReport:`,
        {
          temperature: 0.7,
          max_tokens: 1000
        }
      );

      return {
        report: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate report: ${error.message}`);
    }
  }

  /**
   * Generate financial analysis
   * @param {string} data - Financial data
   * @param {string} metrics - Key metrics
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Financial analysis
   */
  async generateFinancialAnalysis(data, metrics, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate financial analysis:\nData: ${data}\nMetrics: ${metrics}\n\nAnalysis:`,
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
      throw new Error(`Failed to generate financial analysis: ${error.message}`);
    }
  }

  /**
   * Generate market analysis
   * @param {string} data - Market data
   * @param {string} metrics - Key metrics
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Market analysis
   */
  async generateMarketAnalysis(data, metrics, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate market analysis:\nData: ${data}\nMetrics: ${metrics}\n\nAnalysis:`,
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
      throw new Error(`Failed to generate market analysis: ${error.message}`);
    }
  }

  /**
   * Generate customer analysis
   * @param {string} data - Customer data
   * @param {string} metrics - Key metrics
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Customer analysis
   */
  async generateCustomerAnalysis(data, metrics, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate customer analysis:\nData: ${data}\nMetrics: ${metrics}\n\nAnalysis:`,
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
      throw new Error(`Failed to generate customer analysis: ${error.message}`);
    }
  }

  /**
   * Generate sales analysis
   * @param {string} data - Sales data
   * @param {string} metrics - Key metrics
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Sales analysis
   */
  async generateSalesAnalysis(data, metrics, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate sales analysis:\nData: ${data}\nMetrics: ${metrics}\n\nAnalysis:`,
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
      throw new Error(`Failed to generate sales analysis: ${error.message}`);
    }
  }

  /**
   * Generate KPI analysis
   * @param {string} data - KPI data
   * @param {string} metrics - Key metrics
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of KPIs
   */
  async generateKPIAnalysis(data, metrics, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate KPI analysis:\nData: ${data}\nMetrics: ${metrics}\n\nKPIs:`,
        {
          temperature: 0.7,
          max_tokens: 300
        }
      );

      const kpis = response.text.split('\n').filter(kpi => kpi.trim());
      return {
        kpis,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate KPI analysis: ${error.message}`);
    }
  }

  /**
   * Generate dashboard recommendations
   * @param {string} data - Dashboard data
   * @param {string} metrics - Key metrics
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Dashboard recommendations
   */
  async generateDashboardRecommendations(data, metrics, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate dashboard recommendations:\nData: ${data}\nMetrics: ${metrics}\n\nRecommendations:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      const recommendations = response.text.split('\n').filter(rec => rec.trim());
      return {
        recommendations,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate dashboard recommendations: ${error.message}`);
    }
  }

  /**
   * Generate business insights
   * @param {string} data - Business data
   * @param {number} insights - Number of insights
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of insights
   */
  async generateInsights(data, insights = 5, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate ${insights} business insights:\n${data}\n\nInsights:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      const insightsList = response.text.split('\n').filter(insight => insight.trim());
      return {
        insights: insightsList.map(insight => ({
          text: insight,
          usage: response.usage
        })),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate insights: ${error.message}`);
    }
  }

  /**
   * Generate business metrics
   * @param {string} data - Business data
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of metrics
   */
  async generateMetrics(data, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate business metrics:\n${data}\n\nMetrics:`,
        {
          temperature: 0.5,
          max_tokens: 200
        }
      );

      const metrics = response.text.split('\n').filter(metric => metric.trim());
      return {
        metrics,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate metrics: ${error.message}`);
    }
  }

  /**
   * Generate business patterns
   * @param {string} data - Business data
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of patterns
   */
  async generatePatterns(data, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Identify business patterns:\n${data}\n\nPatterns:`,
        {
          temperature: 0.7,
          max_tokens: 300
        }
      );

      const patterns = response.text.split('\n').filter(pattern => pattern.trim());
      return {
        patterns,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate patterns: ${error.message}`);
    }
  }

  /**
   * Generate business trends
   * @param {string} data - Business data
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of trends
   */
  async generateTrends(data, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Identify business trends:\n${data}\n\nTrends:`,
        {
          temperature: 0.7,
          max_tokens: 300
        }
      );

      const trends = response.text.split('\n').filter(trend => trend.trim());
      return {
        trends,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate trends: ${error.message}`);
    }
  }

  /**
   * Generate business correlation
   * @param {string} data - Business data
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of correlations
   */
  async generateCorrelations(data, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Analyze business correlations:\n${data}\n\nCorrelations:`,
        {
          temperature: 0.7,
          max_tokens: 300
        }
      );

      const correlations = response.text.split('\n').filter(correlation => correlation.trim());
      return {
        correlations,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate correlations: ${error.message}`);
    }
  }

  /**
   * Generate business segmentation
   * @param {string} data - Business data
   * @param {number} segments - Number of segments
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of segments
   */
  async generateSegmentation(data, segments = 5, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Segment business data into ${segments} segments:\n${data}\n\nSegments:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      const segments = response.text.split('\n\n').filter(segment => segment.trim());
      return {
        segments: segments.map(segment => ({
          text: segment,
          usage: response.usage
        })),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate segmentation: ${error.message}`);
    }
  }
}

export default new BusinessIntelligence();
