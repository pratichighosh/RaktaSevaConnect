package com.raktaseva.connect.ui.viewmodel;

import com.raktaseva.connect.data.repository.AuthRepository;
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
public final class RequestViewModel_Factory implements Factory<RequestViewModel> {
  private final Provider<RequestRepository> requestRepositoryProvider;

  private final Provider<AuthRepository> authRepositoryProvider;

  private final Provider<LocationHelper> locationHelperProvider;

  public RequestViewModel_Factory(Provider<RequestRepository> requestRepositoryProvider,
      Provider<AuthRepository> authRepositoryProvider,
      Provider<LocationHelper> locationHelperProvider) {
    this.requestRepositoryProvider = requestRepositoryProvider;
    this.authRepositoryProvider = authRepositoryProvider;
    this.locationHelperProvider = locationHelperProvider;
  }

  @Override
  public RequestViewModel get() {
    return newInstance(requestRepositoryProvider.get(), authRepositoryProvider.get(), locationHelperProvider.get());
  }

  public static RequestViewModel_Factory create(
      Provider<RequestRepository> requestRepositoryProvider,
      Provider<AuthRepository> authRepositoryProvider,
      Provider<LocationHelper> locationHelperProvider) {
    return new RequestViewModel_Factory(requestRepositoryProvider, authRepositoryProvider, locationHelperProvider);
  }

  public static RequestViewModel newInstance(RequestRepository requestRepository,
      AuthRepository authRepository, LocationHelper locationHelper) {
    return new RequestViewModel(requestRepository, authRepository, locationHelper);
  }
}
