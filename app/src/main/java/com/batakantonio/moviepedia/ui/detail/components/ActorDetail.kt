package com.batakantonio.moviepedia.ui.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.batakantonio.moviepedia.R
import com.batakantonio.moviepedia.ui.detail.ActorViewModel
import com.batakantonio.moviepedia.ui.home.itemSpacing
import com.batakantonio.moviepedia.utils.TMDB

@Composable
fun ActorDetail(
    actorViewModel: ActorViewModel = hiltViewModel(),
    actorId: Int,
    onNavigateUp: () -> Unit
) {

    val state by actorViewModel.actorState.collectAsStateWithLifecycle()

    LaunchedEffect(key1 = actorId) {
        actorViewModel.setActorId(id = actorId)
    }

    Scaffold(topBar = {
        IconButton(onClick = { onNavigateUp() }) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null
            )
        }
    }) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {


                    val imageRequest = ImageRequest.Builder(LocalContext.current)
                        .data("${TMDB.BASE_IMAGE_URL}${state.actorDetail?.profilePath}")
                        .crossfade(true)
                        .build()

                    AsyncImage(
                        model = imageRequest,
                        contentDescription = null,
                        modifier = Modifier
                            .height(200.dp)
                            .width(200.dp),
                        contentScale = ContentScale.Crop,
                        onError = {
                            it.result.throwable.printStackTrace()
                        },
                        placeholder = painterResource(R.drawable.image_placeholder)
                    )
                }

                Spacer(modifier = Modifier.height(itemSpacing))

            }

            item {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {

                    SelectionContainer {
                        Text(
                            text = (state.actorDetail?.biography) ?: "",
                            fontWeight = FontWeight.Medium,
                            fontStyle = MaterialTheme.typography.bodySmall.fontStyle
                        )
                    }
                }
            }
        }
    }
}



