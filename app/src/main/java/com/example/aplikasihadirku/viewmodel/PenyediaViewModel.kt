package com.example.aplikasihadirku.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.aplikasihadirku.HadirKuApplication

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(
                repository = aplikasiHadirKu().container.hadirKuRepository
            )
        }
        initializer {
            CourseViewModel(
                repository = aplikasiHadirKu().container.hadirKuRepository
            )
        }
        initializer {
            SessionViewModel(
                repository = aplikasiHadirKu().container.hadirKuRepository
            )
        }
        initializer {
            AssignmentViewModel(
                repository = aplikasiHadirKu().container.hadirKuRepository
            )
        }
        initializer {
            StudentViewModel(
                repository = aplikasiHadirKu().container.hadirKuRepository
            )
        }
        initializer {
            ReportViewModel(
                application = aplikasiHadirKu()
            )
        }
    }
}

fun CreationExtras.aplikasiHadirKu(): HadirKuApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HadirKuApplication)