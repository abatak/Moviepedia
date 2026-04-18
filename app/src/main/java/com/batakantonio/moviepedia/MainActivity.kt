package com.batakantonio.moviepedia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.batakantonio.moviepedia.ui.home.HomeViewModel
import com.batakantonio.moviepedia.ui.navigation.MovieScreens
import com.batakantonio.moviepedia.ui.navigation.NavGraph
import com.batakantonio.moviepedia.ui.theme.MoviepediaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MoviepediaTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        NavGraph(
                            viewModel = viewModel,
                            onMovieClick = { id, type ->
                                val destination = if (type.equals("tv", ignoreCase = true)) {
                                    MovieScreens.TvSeries(id)
                                } else {
                                    MovieScreens.Detail(id)
                                }
                                viewModel.backStack.add(destination)
                            },
                            )
                    }
                }
            }
        }
    }
}