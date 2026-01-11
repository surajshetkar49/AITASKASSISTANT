package com.example.aitaskassistant.repository;

import com.example.aitaskassistant.data.remote.FirestoreService;
import com.example.tasksocial.data.TaskDao;
import com.google.firebase.auth.FirebaseAuth;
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
public final class SyncRepository_Factory implements Factory<SyncRepository> {
  private final Provider<TaskDao> taskDaoProvider;

  private final Provider<FirestoreService> firestoreServiceProvider;

  private final Provider<FirebaseAuth> authProvider;

  public SyncRepository_Factory(Provider<TaskDao> taskDaoProvider,
      Provider<FirestoreService> firestoreServiceProvider, Provider<FirebaseAuth> authProvider) {
    this.taskDaoProvider = taskDaoProvider;
    this.firestoreServiceProvider = firestoreServiceProvider;
    this.authProvider = authProvider;
  }

  @Override
  public SyncRepository get() {
    return newInstance(taskDaoProvider.get(), firestoreServiceProvider.get(), authProvider.get());
  }

  public static SyncRepository_Factory create(Provider<TaskDao> taskDaoProvider,
      Provider<FirestoreService> firestoreServiceProvider, Provider<FirebaseAuth> authProvider) {
    return new SyncRepository_Factory(taskDaoProvider, firestoreServiceProvider, authProvider);
  }

  public static SyncRepository newInstance(TaskDao taskDao, FirestoreService firestoreService,
      FirebaseAuth auth) {
    return new SyncRepository(taskDao, firestoreService, auth);
  }
}
