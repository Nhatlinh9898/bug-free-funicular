const { execSync, spawn } = require('child_process');
const readline = require('readline');
const fs = require('fs');
const path = require('path');
const os = require('os');

class ProjectSetup {
  constructor() {
    this.platform = os.platform();
    this.isWindows = this.platform === 'win32';
    this.isMac = this.platform === 'darwin';
    this.isLinux = this.platform === 'linux';
    this.nodeVersion = '';
    this.npmVersion = '';
    this.firebaseVersion = '';
    this.projectRoot = path.resolve(__dirname);
    this.cloudFunctionDir = path.join(this.projectRoot, 'idkit_cloud_function');
  }

  // Helper method to run commands
  async runCommand(command, cwd = this.projectRoot) {
    return new Promise((resolve, reject) => {
      console.log(`Running: ${command}`);
      const child = spawn(command, { 
        shell: true, 
        stdio: 'inherit',
        cwd: cwd,
        env: { ...process.env, FORCE_COLOR: '1' }
      });

      child.on('close', (code) => {
        if (code === 0) {
          resolve();
        } else {
          reject(new Error(`Command failed with code ${code}`));
        }
      });
    });
  }

  // Check if a command exists
  commandExists(command) {
    try {
      if (this.isWindows) {
        execSync(`where ${command}`, { stdio: 'ignore' });
      } else {
        execSync(`command -v ${command}`, { stdio: 'ignore' });
      }
      return true;
    } catch (e) {
      return false;
    }
  }

  // Get Node.js and npm versions
  async checkNodeAndNpm() {
    try {
      this.nodeVersion = execSync('node --version').toString().trim();
      this.npmVersion = execSync('npm --version').toString().trim();
      console.log(`✅ Node.js ${this.nodeVersion} is installed`);
      console.log(`✅ npm ${this.npmVersion} is installed`);
      return true;
    } catch (e) {
      return false;
    }
  }

  // Check Firebase CLI
  async checkFirebase() {
    try {
      this.firebaseVersion = execSync('firebase --version').toString().trim();
      console.log(`✅ Firebase CLI ${this.firebaseVersion} is installed`);
      return true;
    } catch (e) {
      return false;
    }
  }

  // Install Node.js (Windows)
  async installNodeWindows() {
    console.log('🚀 Installing Node.js...');
    try {
      await this.runCommand('powershell -Command "Invoke-WebRequest -Uri https://nodejs.org/dist/v18.16.0/node-v18.16.0-x64.msi -OutFile nodejs.msi"');
      await this.runCommand('msiexec /i nodejs.msi /qn /norestart');
      console.log('✅ Node.js installed successfully');
      // Update PATH to include Node.js
      process.env.Path = `${process.env.ProgramFiles}\\nodejs\;${process.env.Path}`;
      return true;
    } catch (error) {
      console.error('❌ Failed to install Node.js:', error.message);
      return false;
    }
  }

  // Install Node.js (macOS)
  async installNodeMac() {
    console.log('🚀 Installing Node.js using Homebrew...');
    try {
      if (!this.commandExists('brew')) {
        await this.runCommand('/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"');
      }
      await this.runCommand('brew install node');
      console.log('✅ Node.js installed successfully');
      return true;
    } catch (error) {
      console.error('❌ Failed to install Node.js:', error.message);
      return false;
    }
  }

  // Install Node.js (Linux)
  async installNodeLinux() {
    console.log('🚀 Installing Node.js...');
    try {
      await this.runCommand('curl -fsSL https://deb.nodesource.com/setup_18.x | sudo -E bash -');
      await this.runCommand('sudo apt-get install -y nodejs');
      console.log('✅ Node.js installed successfully');
      return true;
    } catch (error) {
      console.error('❌ Failed to install Node.js:', error.message);
      return false;
    }
  }

  // Install Firebase CLI
  async installFirebase() {
    console.log('🚀 Installing Firebase CLI...');
    try {
      await this.runCommand('npm install -g firebase-tools');
      console.log('✅ Firebase CLI installed successfully');
      return true;
    } catch (error) {
      console.error('❌ Failed to install Firebase CLI:', error.message);
      return false;
    }
  }

  // Install project dependencies
  async installDependencies() {
    console.log('🚀 Installing project dependencies...');
    try {
      // Install root dependencies
      if (fs.existsSync(path.join(this.projectRoot, 'package.json'))) {
        await this.runCommand('npm install', this.projectRoot);
      }
      
      // Install cloud function dependencies
      if (fs.existsSync(path.join(this.cloudFunctionDir, 'package.json'))) {
        await this.runCommand('npm install', this.cloudFunctionDir);
      }
      
      console.log('✅ Dependencies installed successfully');
      return true;
    } catch (error) {
      console.error('❌ Failed to install dependencies:', error.message);
      return false;
    }
  }

  // Login to Firebase
  async loginToFirebase() {
    console.log('🔑 Logging in to Firebase...');
    try {
      await this.runCommand('firebase login');
      console.log('✅ Successfully logged in to Firebase');
      return true;
    } catch (error) {
      console.error('❌ Failed to log in to Firebase:', error.message);
      return false;
    }
  }

  // Main setup method
  async setup() {
    console.log('🚀 Starting EMBC KYC Verification setup...\n');

    // Check Node.js and npm
    console.log('🔍 Checking Node.js and npm...');
    const hasNode = await this.checkNodeAndNpm();
    
    if (!hasNode) {
      console.log('ℹ️ Node.js is not installed. Installing now...');
      let nodeInstalled = false;
      
      if (this.isWindows) {
        nodeInstalled = await this.installNodeWindows();
      } else if (this.isMac) {
        nodeInstalled = await this.installNodeMac();
      } else if (this.isLinux) {
        nodeInstalled = await this.installNodeLinux();
      }
      
      if (!nodeInstalled) {
        console.error('❌ Failed to install Node.js. Please install it manually from https://nodejs.org/');
        return false;
      }
      
      // Re-check Node.js after installation
      if (!(await this.checkNodeAndNpm())) {
        console.error('❌ Node.js installation verification failed. Please restart your terminal and run the setup again.');
        return false;
      }
    }

    // Check Firebase CLI
    console.log('\n🔍 Checking Firebase CLI...');
    const hasFirebase = await this.checkFirebase();
    
    if (!hasFirebase) {
      console.log('ℹ️ Firebase CLI is not installed. Installing now...');
      if (!(await this.installFirebase())) {
        console.error('❌ Failed to install Firebase CLI. Please install it manually using: npm install -g firebase-tools');
        return false;
      }
    }

    // Install project dependencies
    console.log('\n📦 Installing project dependencies...');
    if (!(await this.installDependencies())) {
      console.error('❌ Failed to install project dependencies');
      return false;
    }

    // Login to Firebase
    console.log('\n🔑 Firebase authentication required...');
    if (!(await this.loginToFirebase())) {
      console.error('❌ Firebase login failed. Please log in manually using: firebase login');
      return false;
    }

    console.log('\n✨ Setup completed successfully! ✨');
    console.log('\nNext steps:');
    console.log('1. Configure your Firebase project in the Firebase Console');
    console.log('2. Run: npm start (to start the development server)');
    console.log('3. Run: npm run deploy (to deploy to production)');
    
    return true;
  }
}

// Run the setup
const setup = new ProjectSetup();
setup.setup().catch(error => {
  console.error('❌ Setup failed:', error);
  process.exit(1);
});
