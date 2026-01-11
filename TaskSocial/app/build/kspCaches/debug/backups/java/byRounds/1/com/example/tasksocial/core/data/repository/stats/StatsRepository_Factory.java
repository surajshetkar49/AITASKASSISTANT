package com.example.tasksocial.core.data.repository.stats;

import android.content.SharedPreferences;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class StatsRepository_Factory implements Factory<StatsRepository> {
  private final Provider<SharedPreferences> prefsProvider;

  public StatsRepository_Factory(Provider<SharedPreferences> prefsProvider) {
    this.prefsProvider = prefsProvider;
  }

  @Override
  public StatsRepository get() {
    return newInstance(prefsProvider.get());
  }

  public static StatsRepository_Factory create(Provider<SharedPreferences> prefsProvider) {
    return new StatsRepository_Factory(prefsProvider);
  }

  public static StatsRepository newInstance(SharedPreferences prefs) {
    return new StatsRepository(prefs);
  }
}
