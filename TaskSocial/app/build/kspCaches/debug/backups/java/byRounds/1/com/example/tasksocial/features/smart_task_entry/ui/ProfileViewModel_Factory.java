package com.example.tasksocial.features.smart_task_entry.ui;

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
public final class ProfileViewModel_Factory implements Factory<ProfileViewModel> {
  private final Provider<StatsRepository> statsRepositoryProvider;

  public ProfileViewModel_Factory(Provider<StatsRepository> statsRepositoryProvider) {
    this.statsRepositoryProvider = statsRepositoryProvider;
  }

  @Override
  public ProfileViewModel get() {
    return newInstance(statsRepositoryProvider.get());
  }

  public static ProfileViewModel_Factory create(Provider<StatsRepository> statsRepositoryProvider) {
    return new ProfileViewModel_Factory(statsRepositoryProvider);
  }

  public static ProfileViewModel newInstance(StatsRepository statsRepository) {
    return new ProfileViewModel(statsRepository);
  }
}
