package com.example.aitaskassistant.viewmodel;

import com.example.aitaskassistant.repository.SyncRepository;
import com.example.aitaskassistant.repository.TaskRepository;
import com.example.tasksocial.core.data.repository.stats.StatsRepository;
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
public final class TaskViewModel_Factory implements Factory<TaskViewModel> {
  private final Provider<TaskRepository> taskRepositoryProvider;

  private final Provider<SyncRepository> syncRepositoryProvider;

  private final Provider<StatsRepository> statsRepositoryProvider;

  public TaskViewModel_Factory(Provider<TaskRepository> taskRepositoryProvider,
      Provider<SyncRepository> syncRepositoryProvider,
      Provider<StatsRepository> statsRepositoryProvider) {
    this.taskRepositoryProvider = taskRepositoryProvider;
    this.syncRepositoryProvider = syncRepositoryProvider;
    this.statsRepositoryProvider = statsRepositoryProvider;
  }

  @Override
  public TaskViewModel get() {
    return newInstance(taskRepositoryProvider.get(), syncRepositoryProvider.get(), statsRepositoryProvider.get());
  }

  public static TaskViewModel_Factory create(Provider<TaskRepository> taskRepositoryProvider,
      Provider<SyncRepository> syncRepositoryProvider,
      Provider<StatsRepository> statsRepositoryProvider) {
    return new TaskViewModel_Factory(taskRepositoryProvider, syncRepositoryProvider, statsRepositoryProvider);
  }

  public static TaskViewModel newInstance(TaskRepository taskRepository,
      SyncRepository syncRepository, StatsRepository statsRepository) {
    return new TaskViewModel(taskRepository, syncRepository, statsRepository);
  }
}
