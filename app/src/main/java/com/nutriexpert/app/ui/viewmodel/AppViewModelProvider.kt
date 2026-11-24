
package com.nutriexpert.app.ui.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nutriexpert.app.MyApplication

/** Misma fábrica manual de ViewModels que usa MisNotesAppMVVM. */
object AppViewModelProvider {

    val Factory = viewModelFactory {

        initializer {
            LoginViewModel(
                miApp().container.usuarioRepository,
                miApp().container.sesionRepository
            )
        }

        initializer {
            RegistroViewModel(
                miApp().container.usuarioRepository
            )
        }

        initializer {
            InicioViewModel(
                miApp().container.sesionRepository
            )
        }

        initializer {
            CatalogoViewModel(
                miApp().container.catalogoRepository
            )
        }

        initializer {
            CalculoInversoViewModel()
        }

        initializer {
            PrediosViewModel(
                miApp().container.predioRepository,
                miApp().container.sesionRepository
            )
        }

        initializer {
            CalculadoraDirectaViewModel()
        }
    }
}

private fun CreationExtras.miApp(): MyApplication =
    this[APPLICATION_KEY] as MyApplication
