package com.raktaseva.connect.ui.viewmodel;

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
public final class DonorListViewModel_Factory implements Factory<DonorListViewModel> {
  private final Provider<DonorRepository> donorRepositoryProvider;

  public DonorListViewModel_Factory(Provider<DonorRepository> donorRepositoryProvider) {
    this.donorRepositoryProvider = donorRepositoryProvider;
  }

  @Override
  public DonorListViewModel get() {
    return newInstance(donorRepositoryProvider.get());
  }

  public static DonorListViewModel_Factory create(
      Provider<DonorRepository> donorRepositoryProvider) {
    return new DonorListViewModel_Factory(donorRepositoryProvider);
  }

  public static DonorListViewModel newInstance(DonorRepository donorRepository) {
    return new DonorListViewModel(donorRepository);
  }
}
