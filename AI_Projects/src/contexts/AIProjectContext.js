import React, { createContext, useContext, useState, useEffect } from 'react';
import { useSnackbar } from 'notistack';
import { useAdvancedAnimation } from '../hooks/useAdvancedAnimation';

const AIProjectContext = createContext(null);

export const AIProjectProvider = ({ children }) => {
  const { enqueueSnackbar } = useSnackbar();
  const [projects, setProjects] = useState([]);
  const [selectedProject, setSelectedProject] = useState(null);
  const [isFetching, setIsFetching] = useState(false);
  const [isSaving, setIsSaving] = useState(false);

  const { springProps: projectSpring } = useAdvancedAnimation({
    from: { opacity: 0.5, transform: 'translateY(20px)' },
    to: { opacity: 1, transform: 'translateY(0)' },
    config: { tension: 210, friction: 20 }
  });

  const createProject = async (projectData) => {
    setIsSaving(true);
    try {
      // Simulate API call
      const newProject = {
        ...projectData,
        id: Date.now().toString(),
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString(),
        status: 'draft'
      };
      
      setProjects(prev => [...prev, newProject]);
      setSelectedProject(newProject);
      enqueueSnackbar('Project created successfully', { variant: 'success' });
      return newProject;
    } catch (error) {
      enqueueSnackbar('Failed to create project', { variant: 'error' });
      throw error;
    } finally {
      setIsSaving(false);
    }
  };

  const updateProject = async (projectId, updates) => {
    setIsSaving(true);
    try {
      const updatedProjects = projects.map(project =>
        project.id === projectId ? { ...project, ...updates, updatedAt: new Date().toISOString() } : project
      );
      setProjects(updatedProjects);
      setSelectedProject(updatedProjects.find(p => p.id === projectId));
      enqueueSnackbar('Project updated successfully', { variant: 'success' });
      return updatedProjects.find(p => p.id === projectId);
    } catch (error) {
      enqueueSnackbar('Failed to update project', { variant: 'error' });
      throw error;
    } finally {
      setIsSaving(false);
    }
  };

  const deleteProject = async (projectId) => {
    setIsSaving(true);
    try {
      const updatedProjects = projects.filter(project => project.id !== projectId);
      setProjects(updatedProjects);
      if (selectedProject?.id === projectId) {
        setSelectedProject(null);
      }
      enqueueSnackbar('Project deleted successfully', { variant: 'success' });
      return true;
    } catch (error) {
      enqueueSnackbar('Failed to delete project', { variant: 'error' });
      throw error;
    } finally {
      setIsSaving(false);
    }
  };

  const fetchProjects = async () => {
    setIsFetching(true);
    try {
      // Simulate API call
      const fetchedProjects = [
        {
          id: '1',
          name: 'AI Image Generator',
          description: 'Project to generate images using AI',
          status: 'active',
          createdAt: new Date().toISOString(),
          updatedAt: new Date().toISOString()
        },
        {
          id: '2',
          name: 'Text Analysis',
          description: 'Project for text analysis and processing',
          status: 'draft',
          createdAt: new Date().toISOString(),
          updatedAt: new Date().toISOString()
        }
      ];
      setProjects(fetchedProjects);
      return fetchedProjects;
    } catch (error) {
      enqueueSnackbar('Failed to fetch projects', { variant: 'error' });
      throw error;
    } finally {
      setIsFetching(false);
    }
  };

  useEffect(() => {
    fetchProjects();
  }, []);

  return (
    <AIProjectContext.Provider
      value={{
        projects,
        selectedProject,
        isFetching,
        isSaving,
        projectSpring,
        createProject,
        updateProject,
        deleteProject,
        fetchProjects,
        setSelectedProject
      }}
    >
      {children}
    </AIProjectContext.Provider>
  );
};

export const useAIProject = () => {
  const context = useContext(AIProjectContext);
  if (!context) {
    throw new Error('useAIProject must be used within an AIProjectProvider');
  }
  return context;
};

export default AIProjectContext;
