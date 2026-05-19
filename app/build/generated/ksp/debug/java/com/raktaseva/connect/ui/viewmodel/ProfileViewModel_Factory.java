package com.raktaseva.connect.ui.viewmodel;

import com.raktaseva.connect.data.repository.AuthRepository;
import com.raktaseva.connect.data.repository.DonorRepository;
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
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class ProfileViewModel_Factory implements Factory<ProfileViewModel> {
  private final Provider<AuthRepository> authRepositoryProvider;

  private final Provider<DonorRepository> donorRepositoryProvider;

  public ProfileViewModel_Factory(Provider<AuthRepository> authRepositoryProvider,
      Provider<DonorRepository> donorRepositoryProvider) {
    this.authRepositoryProvider = authRepositoryProvider;
    this.donorRepositoryProvider = donorRepositoryProvider;
  }

  @Override
  public ProfileViewModel get() {
    return newInstance(authRepositoryProvider.get(), donorRepositoryProvider.get());
  }

  public static ProfileViewModel_Factory create(Provider<AuthRepository> authRepositoryProvider,
      Provider<DonorRepository> donorRepositoryProvider) {
    return new ProfileViewModel_Factory(authRepositoryProvider, donorRepositoryProvider);
  }

  public static ProfileViewModel newInstance(AuthRepository authRepository,
      DonorRepository donorRepository) {
    return new ProfileViewModel(authRepository, donorRepository);
  }
}
