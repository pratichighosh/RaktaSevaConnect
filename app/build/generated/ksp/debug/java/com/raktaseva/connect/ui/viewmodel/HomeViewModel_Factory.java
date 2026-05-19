package com.raktaseva.connect.ui.viewmodel;

import com.raktaseva.connect.data.repository.AuthRepository;
import com.raktaseva.connect.data.repository.DonorRepository;
import com.raktaseva.connect.data.repository.RequestRepository;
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
public final class HomeViewModel_Factory implements Factory<HomeViewModel> {
  private final Provider<AuthRepository> authRepositoryProvider;

  private final Provider<DonorRepository> donorRepositoryProvider;

  private final Provider<RequestRepository> requestRepositoryProvider;

  private final Provider<LocationHelper> locationHelperProvider;

  public HomeViewModel_Factory(Provider<AuthRepository> authRepositoryProvider,
      Provider<DonorRepository> donorRepositoryProvider,
      Provider<RequestRepository> requestRepositoryProvider,
      Provider<LocationHelper> locationHelperProvider) {
    this.authRepositoryProvider = authRepositoryProvider;
    this.donorRepositoryProvider = donorRepositoryProvider;
    this.requestRepositoryProvider = requestRepositoryProvider;
    this.locationHelperProvider = locationHelperProvider;
  }

  @Override
  public HomeViewModel get() {
    return newInstance(authRepositoryProvider.get(), donorRepositoryProvider.get(), requestRepositoryProvider.get(), locationHelperProvider.get());
  }

  public static HomeViewModel_Factory create(Provider<AuthRepository> authRepositoryProvider,
      Provider<DonorRepository> donorRepositoryProvider,
      Provider<RequestRepository> requestRepositoryProvider,
      Provider<LocationHelper> locationHelperProvider) {
    return new HomeViewModel_Factory(authRepositoryProvider, donorRepositoryProvider, requestRepositoryProvider, locationHelperProvider);
  }

  public static HomeViewModel newInstance(AuthRepository authRepository,
      DonorRepository donorRepository, RequestRepository requestRepository,
      LocationHelper locationHelper) {
    return new HomeViewModel(authRepository, donorRepository, requestRepository, locationHelper);
  }
}
