import { AIService } from '../gm/aiService';

class CustomerSupport {
  constructor() {
    this.aiService = AIService;
  }

  /**
   * Generate support response
   * @param {string} customerMessage - Customer's message
   * @param {string} context - Conversation context
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Support response
   */
  async generateResponse(customerMessage, context, options = {}) {
    try {
      const messages = [
        { role: 'system', content: 'You are a helpful customer support agent.' },
        ...context.split('\n').map(line => {
          const [role, content] = line.split(':').map(part => part.trim());
          return { role, content };
        }),
        { role: 'user', content: customerMessage }
      ];

      const response = await this.aiService.generateText(
        messages,
        {
          temperature: options.temperature || 0.5,
          max_tokens: options.max_tokens || 300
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
   * Generate support ticket
   * @param {string} customerMessage - Customer's message
   * @param {string} category - Ticket category
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Support ticket
   */
  async generateTicket(customerMessage, category, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a support ticket for this message:\nCategory: ${category}\nMessage: ${customerMessage}\n\nTicket:`,
        {
          temperature: 0.5,
          max_tokens: 200
        }
      );

      return {
        ticket: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate ticket: ${error.message}`);
    }
  }

  /**
   * Generate support escalation
   * @param {string} ticket - Support ticket text
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Escalation details
   */
  async generateEscalation(ticket, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate escalation details for this ticket:\n${ticket}\n\nEscalation:`,
        {
          temperature: 0.5,
          max_tokens: 200
        }
      );

      return {
        escalation: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate escalation: ${error.message}`);
    }
  }

  /**
   * Generate support FAQ
   * @param {string} topic - FAQ topic
   * @param {number} questions - Number of questions
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of FAQ entries
   */
  async generateFAQ(topic, questions = 5, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate ${questions} FAQ entries for ${topic}:`,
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
   * Generate support script
   * @param {string} scenario - Support scenario
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Support script
   */
  async generateScript(scenario, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a support script for this scenario:\n${scenario}\n\nScript:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      return {
        script: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate script: ${error.message}`);
    }
  }

  /**
   * Generate support training
   * @param {string} topic - Training topic
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Training content
   */
  async generateTraining(topic, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate training content for ${topic}:`,
        {
          temperature: 0.7,
          max_tokens: 1000
        }
      );

      return {
        training: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate training: ${error.message}`);
    }
  }

  /**
   * Generate support case analysis
   * @param {string} caseText - Case description
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Case analysis
   */
  async generateCaseAnalysis(caseText, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Analyze this support case:\n${caseText}\n\nAnalysis:`,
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
      throw new Error(`Failed to generate case analysis: ${error.message}`);
    }
  }

  /**
   * Generate support metrics
   * @param {string} caseText - Case description
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Support metrics
   */
  async generateMetrics(caseText, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate key metrics for this support case:\n${caseText}\n\nMetrics:`,
        {
          temperature: 0.5,
          max_tokens: 300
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

  /**
   * Generate support improvement suggestions
   * @param {string} caseText - Case description
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Improvement suggestions
   */
  async generateImprovements(caseText, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Provide improvement suggestions for this support case:\n${caseText}\n\nSuggestions:`,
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
      throw new Error(`Failed to generate improvements: ${error.message}`);
    }
  }

  /**
   * Generate support knowledge base entry
   * @param {string} topic - Knowledge base topic
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Knowledge base entry
   */
  async generateKnowledgeEntry(topic, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a knowledge base entry for ${topic}:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      return {
        entry: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate knowledge entry: ${error.message}`);
    }
  }

  /**
   * Generate support team guidelines
   * @param {string} topic - Guidelines topic
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Team guidelines
   */
  async generateGuidelines(topic, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate support team guidelines for ${topic}:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      return {
        guidelines: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate guidelines: ${error.message}`);
    }
  }
}

export default new CustomerSupport();
