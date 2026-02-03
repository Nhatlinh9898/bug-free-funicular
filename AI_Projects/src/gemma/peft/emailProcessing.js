import { AIService } from '../gm/aiService';

class EmailProcessing {
  constructor() {
    this.aiService = AIService;
  }

  /**
   * Generate email
   * @param {string} recipient - Recipient name
   * @param {string} subject - Email subject
   * @param {string} content - Email content
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Generated email
   */
  async generateEmail(recipient, subject, content, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a professional email to ${recipient}:
Subject: ${subject}

${content}

Best regards,
`,
        {
          temperature: 0.5,
          max_tokens: 500
        }
      );

      return {
        email: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate email: ${error.message}`);
    }
  }

  /**
   * Generate email response
   * @param {string} incomingEmail - Incoming email text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Generated response
   */
  async generateResponse(incomingEmail, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a professional response to this email:\n${incomingEmail}\n\nResponse:`,
        {
          temperature: 0.5,
          max_tokens: 500
        }
      );

      return {
        response: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate response: ${error.message}`);
    }
  }

  /**
   * Analyze email sentiment
   * @param {string} email - Email text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Sentiment analysis results
   */
  async analyzeSentiment(email, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Analyze the sentiment of this email:\n${email}\n\nAnalysis:`,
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
      throw new Error(`Failed to analyze email sentiment: ${error.message}`);
    }
  }

  /**
   * Generate email summary
   * @param {string} email - Email text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Email summary
   */
  async generateSummary(email, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a summary of this email:\n${email}\n\nSummary:`,
        {
          temperature: 0.5,
          max_tokens: 200
        }
      );

      return {
        summary: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate summary: ${error.message}`);
    }
  }

  /**
   * Generate email classification
   * @param {string} email - Email text
   * @param {Array} categories - List of categories
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Classification results
   */
  async classifyEmail(email, categories, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Classify this email into one of these categories: ${categories.join(', ')}:\n${email}\n\nClassification:`,
        {
          temperature: 0.2,
          max_tokens: 100
        }
      );

      const classification = response.text.split('\n')[0].trim();
      return {
        category: classification,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to classify email: ${error.message}`);
    }
  }

  /**
   * Generate email template
   * @param {string} purpose - Purpose of the email
   * @param {string} tone - Desired tone
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Email template
   */
  async generateTemplate(purpose, tone, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate an email template for ${purpose} with ${tone} tone:
Subject: [Subject]

[Body]

Best regards,
[Your Name]`,
        {
          temperature: 0.5,
          max_tokens: 300
        }
      );

      return {
        template: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate template: ${error.message}`);
    }
  }

  /**
   * Generate email follow-up
   * @param {string} previousEmail - Previous email text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Follow-up email
   */
  async generateFollowUp(previousEmail, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a follow-up email to this previous communication:\n${previousEmail}\n\nFollow-up:`,
        {
          temperature: 0.5,
          max_tokens: 500
        }
      );

      return {
        followUp: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate follow-up: ${error.message}`);
    }
  }

  /**
   * Generate email signature
   * @param {string} name - Your name
   * @param {string} role - Your role
   * @param {string} company - Company name
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Email signature
   */
  async generateSignature(name, role, company, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a professional email signature for ${name}, ${role} at ${company}:`,
        {
          temperature: 0.5,
          max_tokens: 100
        }
      );

      return {
        signature: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate signature: ${error.message}`);
    }
  }

  /**
   * Generate email subject line
   * @param {string} content - Email content
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Subject line
   */
  async generateSubject(content, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a compelling subject line for this email:\n${content}\n\nSubject:`,
        {
          temperature: 0.7,
          max_tokens: 50
        }
      );

      return {
        subject: response.text.trim(),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate subject: ${error.message}`);
    }
  }
}

export default new EmailProcessing();
