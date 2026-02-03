import { AIService } from '../gm/aiService';

class MeetingNotes {
  constructor() {
    this.aiService = AIService;
  }

  /**
   * Generate meeting summary
   * @param {string} transcript - Meeting transcript
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Meeting summary
   */
  async generateSummary(transcript, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a concise summary of this meeting:\n${transcript}\n\nSummary:`,
        {
          temperature: 0.5,
          max_tokens: 500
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
   * Generate meeting action items
   * @param {string} transcript - Meeting transcript
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of action items
   */
  async generateActionItems(transcript, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Extract action items from this meeting:\n${transcript}\n\nAction Items:`,
        {
          temperature: 0.5,
          max_tokens: 300
        }
      );

      const items = response.text.split('\n').filter(item => item.trim());
      return {
        items: items.map(item => ({
          text: item,
          usage: response.usage
        })),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate action items: ${error.message}`);
    }
  }

  /**
   * Generate meeting minutes
   * @param {string} transcript - Meeting transcript
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Meeting minutes
   */
  async generateMinutes(transcript, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate meeting minutes including key points and decisions:\n${transcript}\n\nMinutes:`,
        {
          temperature: 0.5,
          max_tokens: 500
        }
      );

      return {
        minutes: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate minutes: ${error.message}`);
    }
  }

  /**
   * Generate meeting follow-up tasks
   * @param {string} transcript - Meeting transcript
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} List of follow-up tasks
   */
  async generateFollowUpTasks(transcript, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate follow-up tasks from this meeting:\n${transcript}\n\nTasks:`,
        {
          temperature: 0.5,
          max_tokens: 300
        }
      );

      const tasks = response.text.split('\n').filter(task => task.trim());
      return {
        tasks: tasks.map(task => ({
          text: task,
          usage: response.usage
        })),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate follow-up tasks: ${error.message}`);
    }
  }

  /**
   * Generate meeting agenda
   * @param {string} topic - Meeting topic
   * @param {number} duration - Meeting duration in minutes
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Meeting agenda
   */
  async generateAgenda(topic, duration, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a ${duration}-minute meeting agenda for ${topic}:`,
        {
          temperature: 0.7,
          max_tokens: 300
        }
      );

      const agenda = response.text.split('\n').filter(item => item.trim());
      return {
        agenda: agenda.map(item => ({
          text: item,
          usage: response.usage
        })),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate agenda: ${error.message}`);
    }
  }

  /**
   * Generate meeting participant roles
   * @param {string} topic - Meeting topic
   * @param {number} participants - Number of participants
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Participant roles
   */
  async generateRoles(topic, participants, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate roles for ${participants} participants in a meeting about ${topic}:`,
        {
          temperature: 0.7,
          max_tokens: 200
        }
      );

      const roles = response.text.split('\n').filter(role => role.trim());
      return {
        roles: roles.map(role => ({
          text: role,
          usage: response.usage
        })),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate roles: ${error.message}`);
    }
  }

  /**
   * Generate meeting preparation checklist
   * @param {string} topic - Meeting topic
   * @param {Object} options - Optional configuration
   * @returns {Promise<Array>} Preparation checklist
   */
  async generateChecklist(topic, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a preparation checklist for a meeting about ${topic}:`,
        {
          temperature: 0.7,
          max_tokens: 200
        }
      );

      const checklist = response.text.split('\n').filter(item => item.trim());
      return {
        checklist: checklist.map(item => ({
          text: item,
          usage: response.usage
        })),
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate checklist: ${error.message}`);
    }
  }

  /**
   * Generate meeting follow-up email
   * @param {string} transcript - Meeting transcript
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Follow-up email
   */
  async generateFollowUpEmail(transcript, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a follow-up email summarizing this meeting:\n${transcript}\n\nEmail:`,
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
      throw new Error(`Failed to generate follow-up email: ${error.message}`);
    }
  }

  /**
   * Generate meeting recap
   * @param {string} transcript - Meeting transcript
   * @param {Object} options - Optional configuration
   * @returns {Promise<Object>} Meeting recap
   */
  async generateRecap(transcript, options = {}) {
    try {
      const response = await this.aiService.generateText(
        `Generate a comprehensive recap of this meeting:\n${transcript}\n\nRecap:`,
        {
          temperature: 0.5,
          max_tokens: 500
        }
      );

      return {
        recap: response.text,
        usage: response.usage
      };
    } catch (error) {
      throw new Error(`Failed to generate recap: ${error.message}`);
    }
  }
}

export default new MeetingNotes();
