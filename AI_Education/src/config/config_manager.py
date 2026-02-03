import yaml
from pathlib import Path

class ConfigManager:
    def __init__(self, config_path: str = "../config.yaml"):
        self.config_path = Path(config_path)
        self.config = self._load_config()

    def _load_config(self):
        """Load configuration from YAML file"""
        with open(self.config_path, 'r') as file:
            return yaml.safe_load(file)

    def get_learning_mode(self):
        """Get learning mode configuration"""
        return self.config['learning']['mode']

    def get_difficulty_level(self):
        """Get difficulty level configuration"""
        return self.config['learning']['difficulty_level']

    def is_ai_tutor_enabled(self):
        """Check if AI tutor is enabled"""
        return self.config['learning']['ai_tutor'] == "enabled"

    def get_model_path(self):
        """Get AI model path"""
        return self.config['ai']['model']['path']

    def get_web_port(self):
        """Get web application port"""
        return self.config['web']['port']

    def get_contract_address(self):
        """Get blockchain contract address"""
        return self.config['blockchain']['contract_address']

    def update_contract_address(self, address: str):
        """Update blockchain contract address"""
        self.config['blockchain']['contract_address'] = address
        self._save_config()

    def _save_config(self):
        """Save configuration to YAML file"""
        with open(self.config_path, 'w') as file:
            yaml.dump(self.config, file, default_flow_style=False)

# Example usage
if __name__ == "__main__":
    config = ConfigManager()
    print(f"Learning Mode: {config.get_learning_mode()}")
    print(f"Difficulty Level: {config.get_difficulty_level()}")
    print(f"AI Tutor Enabled: {config.is_ai_tutor_enabled()}")
