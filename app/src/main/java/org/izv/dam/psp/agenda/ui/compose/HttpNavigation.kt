package org.izv.dam.psp.agenda.ui.compose

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import org.izv.dam.psp.agenda.model.repository.HttpRepository
import org.izv.dam.psp.agenda.ui.viewmodel.HttpViewModel

@Composable
fun HttpMainScreen() {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        HttpNavigation(innerPadding)
    }
}

@Composable
fun HttpNavigation(innerPadding: PaddingValues) {
    val repository = HttpRepository()
    val viewModel: HttpViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HttpViewModel(repository) as T
            }
        }
    )

    HttpRequestScreen(viewModel = viewModel, innerPadding = innerPadding)
}