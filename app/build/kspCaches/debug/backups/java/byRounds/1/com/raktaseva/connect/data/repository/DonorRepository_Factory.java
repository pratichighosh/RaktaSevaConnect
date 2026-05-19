package com.raktaseva.connect.data.repository;

import com.google.firebase.firestore.FirebaseFirestore;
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
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class DonorRepository_Factory implements Factory<DonorRepository> {
  private final Provider<FirebaseFirestore> firestoreProvider;

  public DonorRepository_Factory(Provider<FirebaseFirestore> firestoreProvider) {
    this.firestoreProvider = firestoreProvider;
  }

  @Override
  public DonorRepository get() {
    return newInstance(firestoreProvider.get());
  }

  public static DonorRepository_Factory create(Provider<FirebaseFirestore> firestoreProvider) {
    return new DonorRepository_Factory(firestoreProvider);
  }

  public static DonorRepository newInstance(FirebaseFirestore firestore) {
    return new DonorRepository(firestore);
  }
}
