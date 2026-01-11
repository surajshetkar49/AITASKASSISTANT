package com.example.tasksocial.features.task_panel.ui;

import com.example.tasksocial.features.task_panel.data.TaskRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava"
})
public final class TaskPanelViewModel_Factory implements Factory<TaskPanelViewModel> {
  private final Provider<TaskRepository> taskRepositoryProvider;

  public TaskPanelViewModel_Factory(Provider<TaskRepository> taskRepositoryProvider) {
    this.taskRepositoryProvider = taskRepositoryProvider;
  }

  @Override
  public TaskPanelViewModel get() {
    return newInstance(taskRepositoryProvider.get());
  }

  public static TaskPanelViewModel_Factory create(Provider<TaskRepository> taskRepositoryProvider) {
    return new TaskPanelViewModel_Factory(taskRepositoryProvider);
  }

  public static TaskPanelViewModel newInstance(TaskRepository taskRepository) {
    return new TaskPanelViewModel(taskRepository);
  }
}
