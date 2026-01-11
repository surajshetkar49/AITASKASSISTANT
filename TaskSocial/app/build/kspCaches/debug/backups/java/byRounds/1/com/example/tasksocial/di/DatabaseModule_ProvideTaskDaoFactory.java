package com.example.tasksocial.di;

import com.example.tasksocial.data.TaskDao;
import com.example.tasksocial.data.TaskDatabase;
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
public final class DatabaseModule_ProvideTaskDaoFactory implements Factory<TaskDao> {
  private final Provider<TaskDatabase> taskDatabaseProvider;

  public DatabaseModule_ProvideTaskDaoFactory(Provider<TaskDatabase> taskDatabaseProvider) {
    this.taskDatabaseProvider = taskDatabaseProvider;
  }

  @Override
  public TaskDao get() {
    return provideTaskDao(taskDatabaseProvider.get());
  }

  public static DatabaseModule_ProvideTaskDaoFactory create(
      Provider<TaskDatabase> taskDatabaseProvider) {
    return new DatabaseModule_ProvideTaskDaoFactory(taskDatabaseProvider);
  }

  public static TaskDao provideTaskDao(TaskDatabase taskDatabase) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideTaskDao(taskDatabase));
  }
}
