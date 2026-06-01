package com.thiranxpro.features.project;

import com.thiranxpro.data.dto.Project;
import com.thiranxpro.data.repository.ThiranXProDB;

import java.util.List;

class ProjectModel {

    private final ProjectView projectView;

    ProjectModel(ProjectView projectView) {
        this.projectView = projectView;
    }

    List<Project> getProjects(Long managerId) {
        return ThiranXProDB.getInstance().getProjectsByManager(managerId);
    }

    void createProject(Project project) {
        if (project.getName() == null || project.getName().isEmpty()) {
            projectView.onProjectCreationFailed("Project name cannot be empty");
            return;
        }
        Project created = ThiranXProDB.getInstance().addProject(project);
        if (created != null) {
            projectView.onProjectCreated(created);
        } else {
            projectView.onProjectCreationFailed("Internal error");
        }
    }
}
