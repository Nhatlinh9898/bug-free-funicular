const { execSync } = require('child_process');
const fs = require('fs');
const path = require('path');

class DependencyInstaller {
    constructor() {
        this.requiredDependencies = {
            // Core EMBC dependencies
            '@embc/identity': '^1.0.0',
            '@embc/client': '^1.0.0',
            '@embc/network': '^1.0.0',
            '@embc/common': '^1.0.0',
            '@embc/protos': '^1.0.0',
            
            // Development dependencies
            'typescript': '^4.0.0',
            '@types/node': '^14.0.0',
            '@types/long': '^4.0.0',
            'ts-node': '^10.0.0',
            
            // Testing frameworks
            'chai': '^4.3.0',
            'mocha': '^9.0.0',
            'nyc': '^15.0.0',
            'sinon': '^11.0.0'
        };
    }

    /**
     * Check if Node.js and npm are installed
     */
    checkNodeAndNpm() {
        try {
            const nodeVersion = execSync('node --version').toString().trim();
            const npmVersion = execSync('npm --version').toString().trim();
            
            console.log(`✅ Node.js version: ${nodeVersion}`);
            console.log(`✅ npm version: ${npmVersion}`);
            
            return true;
        } catch (error) {
            console.error('❌ Node.js or npm is not installed or not in PATH');
            console.error('Please install Node.js from https://nodejs.org/');
            return false;
        }
    }

    /**
     * Install all required dependencies
     */
    installDependencies() {
        if (!this.checkNodeAndNpm()) {
            console.error('❌ Cannot proceed without Node.js and npm');
            return false;
        }

        try {
            console.log('📦 Installing dependencies...');
            
            // Install production dependencies
            const prodDeps = Object.entries(this.requiredDependencies)
                .filter(([pkg]) => !pkg.startsWith('@types/') && pkg !== 'typescript' && pkg !== 'ts-node')
                .map(([pkg, version]) => `${pkg}@${version}`)
                .join(' ');
            
            if (prodDeps) {
                execSync(`npm install --save ${prodDeps}`, { stdio: 'inherit' });
            }

            // Install dev dependencies
            const devDeps = Object.entries(this.requiredDependencies)
                .filter(([pkg]) => pkg.startsWith('@types/') || pkg === 'typescript' || pkg === 'ts-node')
                .map(([pkg, version]) => `${pkg}@${version}`)
                .join(' ');
            
            if (devDeps) {
                execSync(`npm install --save-dev ${devDeps}`, { stdio: 'inherit' });
            }

            console.log('✅ Dependencies installed successfully');
            return true;
            
        } catch (error) {
            console.error('❌ Error installing dependencies:', error.message);
            return false;
        }
    }

    /**
     * Update package.json with required scripts and configurations
     */
    updatePackageJson() {
        try {
            const packageJsonPath = path.join(process.cwd(), 'package.json');
            const packageJson = JSON.parse(fs.readFileSync(packageJsonPath, 'utf8'));
            
            // Add or update scripts
            packageJson.scripts = {
                ...packageJson.scripts,
                'start': 'node index.js',
                'build': 'tsc',
                'test': 'mocha',
                'coverage': 'nyc mocha',
                'lint': 'eslint . --ext .ts,.js',
                'prepare': 'npm run build'
            };

            // Add or update other configurations
            packageJson.main = 'dist/index.js';
            packageJson.types = 'dist/index.d.ts';
            
            fs.writeFileSync(packageJsonPath, JSON.stringify(packageJson, null, 2));
            console.log('✅ Updated package.json');
            return true;
            
        } catch (error) {
            console.error('❌ Error updating package.json:', error.message);
            return false;
        }
    }

    /**
     * Create or update tsconfig.json
     */
    updateTsConfig() {
        try {
            const tsConfigPath = path.join(process.cwd(), 'tsconfig.json');
            const tsConfig = {
                compilerOptions: {
                    target: 'es2018',
                    module: 'commonjs',
                    moduleResolution: 'node',
                    esModuleInterop: true,
                    declaration: true,
                    declarationMap: true,
                    sourceMap: true,
                    noUnusedLocals: true,
                    noImplicitReturns: true,
                    outDir: 'dist',
                    rootDir: 'src',
                    lib: ['es2018', 'esnext.asynciterable'],
                    types: ['node'],
                    resolveJsonModule: true,
                    skipLibCheck: true,
                    forceConsistentCasingInFileNames: true
                },
                include: ['src/**/*.ts'],
                exclude: ['node_modules', '**/*.spec.ts']
            };
            
            fs.writeFileSync(tsConfigPath, JSON.stringify(tsConfig, null, 2));
            console.log('✅ Updated tsconfig.json');
            return true;
            
        } catch (error) {
            console.error('❌ Error updating tsconfig.json:', error.message);
            return false;
        }
    }

    /**
     * Run the complete setup process
     */
    async setup() {
        console.log('🚀 Starting project setup...');
        
        // 1. Check Node.js and npm
        if (!this.checkNodeAndNpm()) {
            return false;
        }
        
        // 2. Install dependencies
        if (!this.installDependencies()) {
            return false;
        }
        
        // 3. Update package.json
        if (!this.updatePackageJson()) {
            return false;
        }
        
        // 4. Update tsconfig.json
        if (!this.updateTsConfig()) {
            return false;
        }
        
        console.log('🎉 Project setup completed successfully!');
        return true;
    }
}

// Run the setup if this file is executed directly
if (require.main === module) {
    const installer = new DependencyInstaller();
    installer.setup().then(success => {
        process.exit(success ? 0 : 1);
    });
}

module.exports = DependencyInstaller;
