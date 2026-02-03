import pandas as pd
import numpy as np
from typing import Dict, Any, List, Optional, Tuple
import gym
from gym import spaces
import torch
import torch.nn as nn
import torch.optim as optim
from torch.distributions import Categorical
from base_model import BaseModel
from config import PROCESSING_CONFIG
from datasets_config import DATASET_CONFIGS

class ReinforcementLearningModel(BaseModel):
    """Base class for reinforcement learning models"""
    def __init__(self, 
                model_type: str, 
                dataset_type: str, 
                version: str,
                model: str = 'ppo'):
        super().__init__(model_type, dataset_type, version)
        self.model = None
        self.model_type = model
        self.env = None
        self.policy = None
        self.optimizer = None
        self.memory = []
        
    def create_environment(self) -> gym.Env:
        """Create reinforcement learning environment"""
        # Create custom environment
        env = gym.make(self.config['environment'])
        env.reset()
        return env
        
    def create_policy_network(self, 
                            input_dim: int,
                            output_dim: int) -> nn.Module:
        """Create policy network"""
        return nn.Sequential(
            nn.Linear(input_dim, self.config['hidden_size']),
            nn.ReLU(),
            nn.Linear(self.config['hidden_size'], self.config['hidden_size']),
            nn.ReLU(),
            nn.Linear(self.config['hidden_size'], output_dim)
        )
        
    def create_value_network(self, 
                           input_dim: int) -> nn.Module:
        """Create value network"""
        return nn.Sequential(
            nn.Linear(input_dim, self.config['hidden_size']),
            nn.ReLU(),
            nn.Linear(self.config['hidden_size'], self.config['hidden_size']),
            nn.ReLU(),
            nn.Linear(self.config['hidden_size'], 1)
        )
        
    def train(self, 
             episodes: int = 1000,
             batch_size: int = 64) -> Dict[str, Any]:
        """Train reinforcement learning model"""
        # Create environment
        self.env = self.create_environment()
        
        # Create networks
        self.policy = self.create_policy_network(
            self.env.observation_space.shape[0],
            self.env.action_space.n
        )
        self.value = self.create_value_network(
            self.env.observation_space.shape[0]
        )
        
        # Create optimizer
        self.optimizer = optim.Adam(
            list(self.policy.parameters()) + list(self.value.parameters()),
            lr=self.config['learning_rate']
        )
        
        # Training loop
        training_history = []
        for episode in range(episodes):
            state = self.env.reset()
            episode_reward = 0
            done = False
            
            while not done:
                # Get action
                action = self.select_action(state)
                
                # Take step
                next_state, reward, done, _ = self.env.step(action)
                
                # Store experience
                self.memory.append((
                    state, action, reward, next_state, done
                ))
                
                # Update state
                state = next_state
                episode_reward += reward
                
                # Update policy
                if len(self.memory) >= batch_size:
                    self.update_policy()
                    self.memory = []
            
            # Store episode results
            training_history.append({
                'episode': episode,
                'reward': episode_reward,
                'steps': len(self.memory)
            })
            
            # Print progress
            if episode % 100 == 0:
                print(f"Episode {episode}: Reward = {episode_reward:.2f}")
        
        # Store training history
        self.training_history = training_history
        
        return {
            'training_history': training_history,
            'timestamp': datetime.now().isoformat()
        }
        
    def select_action(self, state: np.ndarray) -> int:
        """Select action using policy network"""
        state = torch.FloatTensor(state)
        action_probs = self.policy(state)
        dist = Categorical(logits=action_probs)
        action = dist.sample()
        return action.item()
        
    def update_policy(self) -> None:
        """Update policy using PPO"""
        # Get batch of experiences
        states, actions, rewards, next_states, dones = zip(*self.memory)
        
        # Convert to tensors
        states = torch.FloatTensor(states)
        actions = torch.LongTensor(actions)
        rewards = torch.FloatTensor(rewards)
        next_states = torch.FloatTensor(next_states)
        dones = torch.FloatTensor(dones)
        
        # Calculate returns
        returns = self.calculate_returns(rewards, dones)
        
        # Calculate advantages
        advantages = self.calculate_advantages(states, returns)
        
        # Update policy
        self.optimizer.zero_grad()
        
        # Calculate policy loss
        action_probs = self.policy(states)
        dist = Categorical(logits=action_probs)
        log_probs = dist.log_prob(actions)
        policy_loss = -(log_probs * advantages).mean()
        
        # Calculate value loss
        value_loss = (returns - self.value(states)).pow(2).mean()
        
        # Total loss
        loss = policy_loss + self.config['value_weight'] * value_loss
        
        # Backward pass
        loss.backward()
        self.optimizer.step()
        
    def calculate_returns(self, 
                        rewards: torch.Tensor, 
                        dones: torch.Tensor) -> torch.Tensor:
        """Calculate returns using discounted rewards"""
        returns = []
        R = 0
        for reward, done in zip(reversed(rewards), reversed(dones)):
            if done:
                R = 0
            R = reward + self.config['gamma'] * R
            returns.insert(0, R)
        
        return torch.FloatTensor(returns)
        
    def calculate_advantages(self, 
                           states: torch.Tensor, 
                           returns: torch.Tensor) -> torch.Tensor:
        """Calculate advantages"""
        values = self.value(states)
        advantages = returns - values
        return (advantages - advantages.mean()) / (advantages.std() + 1e-8)
        
    def evaluate(self, 
                episodes: int = 100) -> Dict[str, Any]:
        """Evaluate reinforcement learning model"""
        rewards = []
        steps = []
        
        for _ in range(episodes):
            state = self.env.reset()
            episode_reward = 0
            done = False
            episode_steps = 0
            
            while not done:
                action = self.select_action(state)
                state, reward, done, _ = self.env.step(action)
                episode_reward += reward
                episode_steps += 1
            
            rewards.append(episode_reward)
            steps.append(episode_steps)
        
        return {
            'mean_reward': np.mean(rewards),
            'std_reward': np.std(rewards),
            'mean_steps': np.mean(steps),
            'std_steps': np.std(steps)
        }
        
    def visualize_policy(self, 
                       state: np.ndarray,
                       output_path: str = None) -> None:
        """Visualize policy"""
        # Get action probabilities
        state = torch.FloatTensor(state)
        action_probs = self.policy(state)
        
        # Create plot
        plt.figure(figsize=(10, 6))
        plt.bar(range(len(action_probs)), action_probs.detach().numpy())
        plt.xlabel('Actions')
        plt.ylabel('Probability')
        plt.title('Action Probabilities')
        
        if output_path:
            plt.savefig(output_path)
        else:
            plt.show()
        
    def save_policy(self, path: str) -> None:
        """Save policy network"""
        torch.save(self.policy.state_dict(), path)
        
    def load_policy(self, path: str) -> None:
        """Load policy network"""
        self.policy.load_state_dict(torch.load(path))
