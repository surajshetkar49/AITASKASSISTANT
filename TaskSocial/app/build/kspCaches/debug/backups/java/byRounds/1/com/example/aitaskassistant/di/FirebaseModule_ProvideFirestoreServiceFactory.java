package com.example.aitaskassistant.di;

import com.example.aitaskassistant.data.remote.FirestoreService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
public final class FirebaseModule_ProvideFirestoreServiceFactory implements Factory<FirestoreService> {
  @Override
  public FirestoreService get() {
    return provideFirestoreService();
  }

  public static FirebaseModule_ProvideFirestoreServiceFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static FirestoreService provideFirestoreService() {
    return Preconditions.checkNotNullFromProvides(FirebaseModule.INSTANCE.provideFirestoreService());
  }

  private static final class InstanceHolder {
    private static final FirebaseModule_ProvideFirestoreServiceFactory INSTANCE = new FirebaseModule_ProvideFirestoreServiceFactory();
  }
}
