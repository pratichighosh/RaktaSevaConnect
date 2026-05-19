package com.raktaseva.connect.ui.viewmodel;

import com.raktaseva.connect.data.repository.AuthRepository;
import com.raktaseva.connect.utils.LocationHelper;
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
public final class AuthViewModel_Factory implements Factory<AuthViewModel> {
  private final Provider<AuthRepository> authRepositoryProvider;

  private final Provider<LocationHelper> locationHelperProvider;

  public AuthViewModel_Factory(Provider<AuthRepository> authRepositoryProvider,
      Provider<LocationHelper> locationHelperProvider) {
    this.authRepositoryProvider = authRepositoryProvider;
    this.locationHelperProvider = locationHelperProvider;
  }

  @Override
  public AuthViewModel get() {
    return newInstance(authRepositoryProvider.get(), locationHelperProvider.get());
  }

  public static AuthViewModel_Factory create(Provider<AuthRepository> authRepositoryProvider,
      Provider<LocationHelper> locationHelperProvider) {
    return new AuthViewModel_Factory(authRepositoryProvider, locationHelperProvider);
  }

  public static AuthViewModel newInstance(AuthRepository authRepository,
      LocationHelper locationHelper) {
    return new AuthViewModel(authRepository, locationHelper);
  }
}
