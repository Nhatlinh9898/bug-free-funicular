import { AIService } from '../gm/aiService';

class ChatbotProcessing {
  constructor() {
    this.aiService = AIService;
  }

  /**
   * Generate chatbot response
   * @param {string} userMessage - User's message
   * @param {string} context - Conversation context
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Chatbot response
   */
  async generateResponse(userMessage, context, options = {}) {
    try {
      const messages = [
        { role: 'system', content: 'You are a helpful chatbot.' },
        ...context.split('\n').map(line => {
          const [role, content] = line.split(':').map(part => part.trim());
          return { role, content };
        }),
        { role: 'user', content: userMessage }
      ];

      const response = await this.aiService.generateText(
        messages,
        {
          temperature: options.temperature || 0.7,
          max_tokens: options.max_tokens || 200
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
   * Generate chatbot conversation flow
   * @param {string} topic - Conversation topic
   * @param {number} steps - Number of conversation steps
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Conversation flow
   */
  async generateFlow(topic, steps = 5, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a ${steps}-step conversation flow about ${topic}:`,
        {
          temperature: 0.7,
          max_tokens: 500
        }
      );

      const flow = response.text.split('\n\n').filter(step => step.trim());
      return {
        flow: flow.map(step => ({
          text: step,
          usage: response.usage
        })),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate conversation flow: ${error.message}`);
    }
  }

  /**
   * Generate chatbot persona
   * @param {string} role - Chatbot's role
   * @param {string} personality - Chatbot's personality traits
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Chatbot persona
   */
  async generatePersona(role, personality, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a chatbot persona for ${role} with ${personality} personality:`,
        {
          temperature: 0.7,
          max_tokens: 300
        }
      );

      return {
        persona: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate persona: ${error.message}`);
    }
  }

  /**
   * Generate chatbot training data
   * @param {string} topic - Training topic
   * @param {number} examples - Number of examples to generate
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Training examples
   */
  async generateTrainingData(topic, examples = 10, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate ${examples} training examples for ${topic}:`,
        {
          temperature: 0.7,
          max_tokens: 1000
        }
      );

      const examples = response.text.split('\n\n').filter(example => example.trim());
      return {
        examples: examples.map(example => ({
          text: example,
          usage: response.usage
        })),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate training data: ${error.message}`);
    }
  }

  /**
   * Generate chatbot evaluation metrics
   * @param {string} conversation - Conversation transcript
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Evaluation metrics
   */
  async generateMetrics(conversation, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Evaluate this chatbot conversation:\n${conversation}\n\nMetrics:`,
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
      throw new Error(`Failed to generate evaluation metrics: ${error.message}`);
    }
  }

  /**
   * Generate chatbot improvement suggestions
   * @param {string} conversation - Conversation transcript
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Improvement suggestions
   */
  async generateImprovements(conversation, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Provide improvement suggestions for this chatbot conversation:\n${conversation}\n\nSuggestions:`,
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
   * Generate chatbot FAQ
   * @param {string} topic - FAQ topic
   * @param {number} questions - Number of questions to generate
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} FAQ entries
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
   * Generate chatbot script
   * @param {string} role - Chatbot's role
   * @param {string} scenarios - Scenarios to cover
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Chatbot script
   */
  async generateScript(role, scenarios, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a chatbot script for ${role} covering these scenarios:\n${scenarios}\n\nScript:`,
        {
          temperature: 0.7,
          max_tokens: 1000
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
}

export default new ChatbotProcessing();
