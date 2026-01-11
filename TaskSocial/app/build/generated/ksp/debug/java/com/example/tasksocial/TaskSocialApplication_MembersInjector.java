package com.example.tasksocial;

import androidx.hilt.work.HiltWorkerFactory;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class TaskSocialApplication_MembersInjector implements MembersInjector<TaskSocialApplication> {
  private final Provider<HiltWorkerFactory> workerFactoryProvider;

  public TaskSocialApplication_MembersInjector(Provider<HiltWorkerFactory> workerFactoryProvider) {
    this.workerFactoryProvider = workerFactoryProvider;
  }

  public static MembersInjector<TaskSocialApplication> create(
      Provider<HiltWorkerFactory> workerFactoryProvider) {
    return new TaskSocialApplication_MembersInjector(workerFactoryProvider);
  }

  @Override
  public void injectMembers(TaskSocialApplication instance) {
    injectWorkerFactory(instance, workerFactoryProvider.get());
  }

  @InjectedFieldSignature("com.example.tasksocial.TaskSocialApplication.workerFactory")
  public static void injectWorkerFactory(TaskSocialApplication instance,
      HiltWorkerFactory workerFactory) {
    instance.workerFactory = workerFactory;
  }
}
