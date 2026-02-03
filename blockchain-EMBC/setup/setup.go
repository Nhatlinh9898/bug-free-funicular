package main

import (
	"fmt"
	"log"
	"os"
	"os/exec"
	"runtime"
	"strings"
)

// Dependency represents a required tool or library
type Dependency struct {
	Name        string
	Description string
	CheckCmd    []string
	InstallCmd  map[string]string // OS -> command
	VersionArgs []string
}

// Setup handles project setup and dependency management
type Setup struct {
	Dependencies []Dependency
}

// NewSetup creates a new Setup instance with default dependencies
func NewSetup() *Setup {
	return &Setup{
		Dependencies: []Dependency{
			{
				Name:        "go",
				Description: "Go programming language",
				CheckCmd:    []string{"go", "version"},
				InstallCmd: map[string]string{
					"linux":   "sudo apt-get update && sudo apt-get install -y golang",
					"darwin":  "brew install go",
					"windows": "choco install golang",
				},
				VersionArgs: []string{"version"},
			},
			{
				Name:        "docker",
				Description: "Docker container platform",
				CheckCmd:    []string{"docker", "--version"},
				InstallCmd: map[string]string{
					"linux":   "curl -fsSL https://get.docker.com | sh",
					"darwin":  "brew install --cask docker",
					"windows": "choco install docker-desktop",
				},
				VersionArgs: []string{"--version"},
			},
			{
				Name:        "docker-compose",
				Description: "Docker Compose",
				CheckCmd:    []string{"docker-compose", "--version"},
				InstallCmd: map[string]string{
					"linux":   "sudo apt-get install -y docker-compose-plugin",
					"darwin":  "brew install docker-compose",
					"windows": "choco install docker-compose",
				},
				VersionArgs: []string{"--version"},
			},
			{
				Name:        "git",
				Description: "Git version control",
				CheckCmd:    []string{"git", "--version"},
				InstallCmd: map[string]string{
					"linux":   "sudo apt-get install -y git",
					"darwin":  "brew install git",
					"windows": "choco install git",
				},
				VersionArgs: []string{"--version"},
			},
		},
	}
}

// CheckDependencies checks if all required dependencies are installed
func (s *Setup) CheckDependencies() (bool, []string) {
	var missing []string
	for _, dep := range s.Dependencies {
		_, err := exec.LookPath(dep.CheckCmd[0])
		if err != nil {
			missing = append(missing, dep.Name)
		}
	}
	return len(missing) == 0, missing
}

// InstallDependency installs a specific dependency
func (s *Setup) InstallDependency(name string) error {
	osName := runtime.GOOS
	for _, dep := range s.Dependencies {
		if dep.Name == name {
			installCmd, exists := dep.InstallCmd[osName]
			if !exists {
				return fmt.Errorf("no installation command for %s on %s", name, osName)
			}

			var cmd *exec.Cmd
			if osName == "windows" {
				cmd = exec.Command("cmd", "/C", installCmd)
			} else {
				cmd = exec.Command("sh", "-c", installCmd)
			}

			cmd.Stdout = os.Stdout
			cmd.Stderr = os.Stderr
			return cmd.Run()
		}
	}
	return fmt.Errorf("dependency %s not found", name)
}

// InstallAllDependencies installs all missing dependencies
func (s *Setup) InstallAllDependencies() error {
	_, missing := s.CheckDependencies()
	if len(missing) == 0 {
		fmt.Println("All dependencies are already installed.")
		return nil
	}

	fmt.Printf("The following dependencies will be installed: %s\n", strings.Join(missing, ", "))
	for _, dep := range missing {
		fmt.Printf("Installing %s...\n", dep)
		err := s.InstallDependency(dep)
		if err != nil {
			return fmt.Errorf("failed to install %s: %v", dep, err)
		}
	}
	return nil
}

// InstallGoDependencies installs Go dependencies using go mod
func (s *Setup) InstallGoDependencies() error {
	fmt.Println("Installing Go dependencies...")
	cmd := exec.Command("go", "mod", "download")
	cmd.Stdout = os.Stdout
	cmd.Stderr = os.Stderr
	return cmd.Run()
}

// BuildProject builds the project
func (s *Setup) BuildProject() error {
	fmt.Println("Building the project...")
	cmd := exec.Command("go", "build", "./...")
	cmd.Stdout = os.Stdout
	cmd.Stderr = os.Stderr
	return cmd.Run()
}

// RunTests runs the project tests
func (s *Setup) RunTests() error {
	fmt.Println("Running tests...")
	cmd := exec.Command("go", "test", "./...")
	cmd.Stdout = os.Stdout
	cmd.Stderr = os.Stderr
	return cmd.Run()
}

func main() {
	setup := NewSetup()

	// Check if all dependencies are installed
	if ok, missing := setup.CheckDependencies(); !ok {
		fmt.Printf("Missing dependencies: %s\n", strings.Join(missing, ", "))
		fmt.Println("Would you like to install them? (y/n)")
		var response string
		_, err := fmt.Scanln(&response)
		if err != nil || (response != "y" && response != "Y") {
			os.Exit(1)
		}

		err := setup.InstallAllDependencies()
		if err != nil {
			log.Fatalf("Failed to install dependencies: %v", err)
		}
	}

	// Install Go dependencies
	err := setup.InstallGoDependencies()
	if err != nil {
		log.Fatalf("Failed to install Go dependencies: %v", err)
	}

	// Build the project
	err = setup.BuildProject()
	if err != nil {
		log.Fatalf("Failed to build the project: %v", err)
	}

	// Run tests
	err = setup.RunTests()
	if err != nil {
		log.Fatalf("Tests failed: %v", err)
	}

	fmt.Println("Setup completed successfully!")
}
