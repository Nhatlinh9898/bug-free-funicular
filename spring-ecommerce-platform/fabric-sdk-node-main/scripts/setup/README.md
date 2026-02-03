# EMBC Blockchain SDK Setup

This directory contains the setup scripts for the EMBC Blockchain SDK. These scripts help automate the installation and configuration of all necessary dependencies and development tools.

## 📋 Prerequisites

- Node.js (v14 or later)
- npm (v6 or later) or yarn

## 🚀 Quick Start

1. **Run the setup script**:
   ```bash
   node scripts/setup/DependencyInstaller.js
   ```

2. **Follow the on-screen instructions** to complete the setup.

## 🛠️ Manual Setup (Alternative)

If you prefer to set up the project manually, follow these steps:

### 1. Install Dependencies

```bash
# Install production dependencies
npm install --save fabric-ca-client@^1.4.0 fabric-client@^1.4.0 fabric-network@^2.2.0

# Install development dependencies
npm install --save-dev typescript@^4.0.0 @types/node@^14.0.0 @types/long@^4.0.0 ts-node@^10.0.0
```

### 2. Update package.json

Make sure your `package.json` includes these scripts:

```json
{
  "scripts": {
    "start": "node dist/index.js",
    "build": "tsc",
    "test": "mocha",
    "coverage": "nyc mocha",
    "lint": "eslint . --ext .ts,.js",
    "prepare": "npm run build"
  }
}
```

### 3. Configure TypeScript

Create or update `tsconfig.json` in your project root:

```json
{
  "compilerOptions": {
    "target": "es2018",
    "module": "commonjs",
    "moduleResolution": "node",
    "esModuleInterop": true,
    "declaration": true,
    "declarationMap": true,
    "sourceMap": true,
    "noUnusedLocals": true,
    "noImplicitReturns": true,
    "outDir": "dist",
    "rootDir": "src",
    "lib": ["es2018", "esnext.asynciterable"],
    "types": ["node"],
    "resolveJsonModule": true,
    "skipLibCheck": true,
    "forceConsistentCasingInFileNames": true
  },
  "include": ["src/**/*.ts"],
  "exclude": ["node_modules", "**/*.spec.ts"]
}
```

## 📂 Project Structure

```
project-root/
├── src/                    # Source files
├── dist/                   # Compiled files
├── scripts/
│   └── setup/             # Setup scripts
│       ├── DependencyInstaller.js  # Main setup script
│       └── README.md       # This file
├── test/                   # Test files
├── package.json
└── tsconfig.json
```

## 🔧 Troubleshooting

### Node.js Not Found
If you see an error about Node.js not being found:
1. Download and install Node.js from [nodejs.org](https://nodejs.org/)
2. Restart your terminal/command prompt
3. Verify installation:
   ```bash
   node --version
   npm --version
   ```

### Permission Errors
If you encounter permission errors:
- On Linux/macOS: Try running with `sudo`
- On Windows: Run Command Prompt as Administrator

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the Apache-2.0 License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- EMBC Development Team
- Hyperledger Fabric Community
