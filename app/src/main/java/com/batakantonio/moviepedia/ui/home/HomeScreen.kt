package com.batakantonio.moviepedia.ui.home

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.batakantonio.moviepedia.R
import com.batakantonio.moviepedia.data.favorites.data.domain.presentation.FavoriteViewModel
import com.batakantonio.moviepedia.ui.components.LoadingView
import com.batakantonio.moviepedia.ui.home.components.BodyContent
import com.batakantonio.moviepedia.ui.home.components.DetailDrawer
import com.batakantonio.moviepedia.ui.home.components.SearchItemCard
import kotlinx.coroutines.launch

val defaultPadding = 16.dp
val itemSpacing = 8.dp

@SuppressLint("SuspiciousIndentation")
@OptIn(ExperimentalMaterial3Api::class)
@Suppress("COMPOSE_APPLIER_CALL_MISMATCH")
@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel = hiltViewModel(),
    favoriteViewModel: FavoriteViewModel = hiltViewModel(),
    onMovieClick: (id: Int, type: String) -> Unit,
    onClick: () -> Unit,
    onThemeChanged: () -> Unit,
    isDarkTheme: Boolean,
) {
    val snackBarHostState = remember { SnackbarHostState() }

    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val favoriteIds by favoriteViewModel.favoriteIds.collectAsStateWithLifecycle()

    val state by homeViewModel.homeState.collectAsStateWithLifecycle()
    val searchQuery by homeViewModel.searchQuery.collectAsStateWithLifecycle()

    val lazyListState = rememberLazyListState()

    val keyboardController = LocalSoftwareKeyboardController.current

    // Display error message when a timeout occurs, guiding users on next steps
    LaunchedEffect(state.error) {
        state.error?.let { errorMessage ->
            val result = snackBarHostState.showSnackbar(
                message = errorMessage,
                actionLabel = "Retry",
                duration = SnackbarDuration.Long
            )

            if (result == SnackbarResult.ActionPerformed) {
                homeViewModel.search(searchQuery)
            }
        }
    }

    // Drawer menu
    DetailDrawer(
        darkTheme = isDarkTheme,
        onThemeChanged = onThemeChanged,
        onClick = onClick,
        drawerState = drawerState,
        content = {
            // content screen (HomeScreen)
            Scaffold(
                snackbarHost = { SnackbarHost(snackBarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),

                topBar = {
                    IconButton(onClick = {
                        scope.launch { drawerState.open() }
                    }) {
                        Icon(
                            Icons.Default.Menu,
                            contentDescription = "Menu"
                        )
                    }
                },
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            // Search bar
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { homeViewModel.onSearchQueryChange(it) },
                                modifier = Modifier
                                    .fillMaxWidth(),
                                placeholder = {
                                    Text(
                                        text = "Search by title, actors or directors...",
                                        fontSize = 12.sp
                                    )
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.LightGray,
                                    unfocusedBorderColor = Color.LightGray
                                ),
                                singleLine = true,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null
                                    )
                                },
                                trailingIcon = {
                                    if (state.isSearchLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier
                                                .padding(end = 8.dp)
                                                .height(20.dp)
                                                .width(20.dp),
                                            color = MaterialTheme.colorScheme.primary,
                                            strokeWidth = 2.dp
                                        )
                                    } else if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = {
                                            homeViewModel.onSearchQueryChange("")
                                        }) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = null
                                            )
                                        }
                                    }
                                },
                                shape = ShapeDefaults.Large,
                                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = {
                                    val firstResult = state.searchResults.first()

                                    homeViewModel.search(searchQuery)
                                    if (firstResult.mediaType == "person") {
                                        homeViewModel.onSearchResultClicked(firstResult)
                                    } else {
                                        onMovieClick(firstResult.id, firstResult.mediaType)
                                    }
                                    keyboardController?.hide()
                                })
                            )
                        }

                        //TabRow
                        val tabs = listOf("Movies", "TV Series")
                        var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }

                        PrimaryTabRow(
                            selectedTabIndex = selectedTabIndex,
                            indicator = {
                                TabRowDefaults.PrimaryIndicator(
                                    modifier = Modifier.tabIndicatorLayout { measurable, constraints, tabPositions ->
                                        val currentTab = tabPositions[selectedTabIndex]
                                        val placeable = measurable.measure(
                                            constraints.copy(
                                                minWidth = currentTab.width.roundToPx(),
                                                maxWidth = currentTab.width.roundToPx()
                                            )
                                        )
                                        layout(placeable.width, placeable.height) {
                                            placeable.placeRelative(currentTab.left.roundToPx(), 0)
                                        }
                                    },
                                    height = 4.dp,
                                    color = Color(0xFF6666FF)
                                )
                            }
                        ) {
                            tabs.forEachIndexed { index, title ->
                                Tab(
                                    selected = selectedTabIndex == index,
                                    onClick = { selectedTabIndex = index },
                                    text = {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color(0xFF6666FF),
                                            fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                )
                            }
                        }
                        // Logic to pick the data based on tab
                        val upcomingList =
                            if (selectedTabIndex == 0) state.upcomingMovies else state.upcomingTvSeries
                        val trendingList =
                            if (selectedTabIndex == 0) state.trendingMovies else state.trendingTvSeries
                        val topRatedList =
                            if (selectedTabIndex == 0) state.topRatedMovies else state.topRatedTvSeries

                        BodyContent(
                            modifier = Modifier
                                .padding(vertical = 16.dp)
                                .fillMaxSize(),
                            upcomingMovies = upcomingList,
                            trendingMovies = trendingList,
                            topRatedMovies = topRatedList,
                            favoritesIds = favoriteIds,
                            onMovieClick = { id, _ ->
                                val type = if (selectedTabIndex == 0) "movie" else "tv"
                                onMovieClick(id, type)
                            },
                            onFavoriteClick = { movie ->
                                val isTv = selectedTabIndex == 1
                                favoriteViewModel.toggleFavorite(movie, isTv)
                            }
                        )
                        LoadingView(isLoading = state.isLoading)
                    }
                    AnimatedVisibility(
                        visible = searchQuery.isNotBlank() && !state.isLoading && state.error == null,
                        modifier = Modifier
                            .align(alignment = Alignment.TopCenter)
                            .padding(top = 75.dp),
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        ElevatedCard(
                            modifier = Modifier
                                .heightIn(max = 400.dp)
                                .padding(vertical = 2.dp),
                            shape = ShapeDefaults.Medium,
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = Color(0xFF1A1C1E)
                            ),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp)
                        ) {
                            LazyColumn(
                                state = lazyListState,
                                modifier = Modifier
                                    .fillMaxWidth()
                            ) {
                                items(state.searchResults) { movie ->
                                    SearchItemCard(
                                        movie = movie,
                                        onMovieClick = {
                                            scope.launch {
                                                if (movie.mediaType == "person") {
                                                    homeViewModel.onSearchResultClicked(movie)
                                                } else {
                                                    onMovieClick(movie.id, movie.mediaType)
                                                    keyboardController?.hide()
                                                }
                                            }

                                        }
                                    )
                                    HorizontalDivider(
                                        color = Color.White.copy(0.1f),
                                        thickness = 0.5.dp
                                    )
                                }
                                // Show "No matches found" if searchQuery is not empty and no results
                                if (!state.isSearchLoading && searchQuery.isNotBlank()) {
                                    item {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(50.dp),
                                            verticalArrangement = Arrangement.Center,
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(text = "No matches found")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}


enum class OnBoardingItem(
    val icon: Int,
    val title: String,
    val description: String
) {
    Page1(
        icon = R.drawable.image_hello_1,
        title = "Welcome to Moviepedia",
        description = "Your movie and TV guide. Explore trailers, cast details and upcoming releases."
    ),
    Page2(
        icon = R.drawable.image_innovation,
        title = "Deep Dives",
        description = "Go behind the scenes. Explore full biographies, complete filmographies, and the career milestones of your favorite actors and directors."
    ),
    Page3(
        icon = R.drawable.image_favorite,
        title = "Build Your Collection",
        description = "Never miss a movie again. " +
                "Search for any title, save your must-watch picks to favorites, " +
                "and create a personalized library of the films you love most.\n\n" +
                "Already bought Premium? Use 'Restore Purchases' in the menu to get it back instantly!"
    ),
    Page4(
        icon = R.drawable.image_send_feedback,
        title = "User Feedback",
        description = "If you have any issues or suggestions for the app, send me an email: \n\n " +
                "antoniobatak17@gmail.com"
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun OnBoardingPage(
    onNavigate: () -> Unit,

    ) {

    val pagerState = rememberPagerState {
        OnBoardingItem.entries.size
    }

    val gradientColor = listOf(
        Color(0xFF000000),
        Color(0xFF1F1F1F),
        Color(0xFF1E88E5),
        Color(0xFF165D9A),
    )


    val scope = rememberCoroutineScope()

    val isLastPage = pagerState.currentPage == OnBoardingItem.entries.lastIndex

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(brush = gradientBackgroundBrush(false, colors = gradientColor)),
                contentAlignment = Alignment.CenterEnd
            ) {
                TextButton(onClick = { onNavigate() }) {
                    Text(
                        text = "Skip",
                        color = Color.Cyan,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        },

        bottomBar = {
            if (isLastPage) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .background(brush = gradientBackgroundBrush(false, gradientColor)),
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Adding a button on the last page of onboarding screen
                    Button(
                        modifier = Modifier
                            .width(200.dp),
                        colors = ButtonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black,
                            disabledContainerColor = Color.White,
                            disabledContentColor = Color.Black
                        ),
                        onClick = {
                            scope.launch {
                                if (pagerState.currentPage < OnBoardingItem.entries.lastIndex) {
                                    pagerState.scrollToPage(pagerState.currentPage + 1)
                                } else {
                                    onNavigate()
                                }
                            }
                        }) {

                        Text(text = "Get Started")
                    }
                }
            }
        }


    ) { innerPaddings ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = gradientBackgroundBrush(true, colors = gradientColor))
                .padding(innerPaddings)

        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->

                val item = OnBoardingItem.entries[page]

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(brush = gradientBackgroundBrush(true, colors = gradientColor))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(item.icon),
                        contentDescription = null,
                        modifier = Modifier.size(150.dp)
                    )
                    Spacer(modifier = Modifier.height(40.dp))

                    Text(
                        text = item.title,
                        fontSize = MaterialTheme.typography.titleLarge.fontSize,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFE2E2E2),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.W500
                    )

                    Spacer(modifier = Modifier.height(16.dp))


                    // Privacy Policy text
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center
                    ) {

                        val uriHandler = LocalUriHandler.current
                        if (isLastPage) {
                            TextButton(onClick = {
                                uriHandler.openUri("https://sites.google.com/view/moviepedia-app-privacy/home")
                            }) {
                                Text(
                                    text = "Privacy Policy",
                                    fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                                    textDecoration = TextDecoration.Underline,
                                    color = Color.LightGray
                                )
                            }
                        }
                    }
                }
            }

            // Circle indicator
            Row(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .background(color = Color.Black),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(OnBoardingItem.entries.size) { index ->
                    val color = if (pagerState.currentPage == index) Color.Cyan else Color.White
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }
        }
    }
}

@Composable
fun gradientBackgroundBrush(
    isVerticalGradient: Boolean,
    colors: List<Color>
): Brush {

    val endOffSet = if (isVerticalGradient) {
        Offset(0f, Float.POSITIVE_INFINITY)
    } else {
        Offset(Float.POSITIVE_INFINITY, 0f)
    }

    return Brush.linearGradient(
        colors = colors,
        start = Offset.Zero,
        end = endOffSet
    )
}
