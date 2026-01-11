package com.example.tasksocial.di;

import com.example.tasksocial.data.TaskDao;
import com.example.tasksocial.features.task_panel.data.TaskRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DatabaseModule_ProvideTaskRepositoryFactory implements Factory<TaskRepository> {
  private final Provider<TaskDao> taskDaoProvider;

  public DatabaseModule_ProvideTaskRepositoryFactory(Provider<TaskDao> taskDaoProvider) {
    this.taskDaoProvider = taskDaoProvider;
  }

  @Override
  public TaskRepository get() {
    return provideTaskRepository(taskDaoProvider.get());
  }

  public static DatabaseModule_ProvideTaskRepositoryFactory create(
      Provider<TaskDao> taskDaoProvider) {
    return new DatabaseModule_ProvideTaskRepositoryFactory(taskDaoProvider);
  }

  public static TaskRepository provideTaskRepository(TaskDao taskDao) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideTaskRepository(taskDao));
  }
}
