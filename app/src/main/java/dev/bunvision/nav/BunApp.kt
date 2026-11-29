package dev.bunvision.nav

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.bunvision.core.design.BunBlack
import dev.bunvision.core.design.BunBottomBar
import dev.bunvision.core.design.BunMotion
import dev.bunvision.core.design.BunRed
import dev.bunvision.core.design.BunWhite
import dev.bunvision.core.design.BunvisionTheme
import dev.bunvision.core.model.Episode
import dev.bunvision.core.model.Title
import dev.bunvision.feature.BunTab
import dev.bunvision.feature.BunUiState
import dev.bunvision.feature.BunViewModel
import dev.bunvision.feature.auth.SignInScreen
import dev.bunvision.feature.detail.DetailScreen
import dev.bunvision.feature.downloads.DownloadsScreen
import dev.bunvision.feature.home.HomeScreen
import dev.bunvision.feature.laughs.LaughsScreen
import dev.bunvision.feature.news.NewsScreen
import dev.bunvision.feature.player.PlayerScreen
import dev.bunvision.feature.profile.ProfileScreen
import dev.bunvision.feature.splash.SplashScreen
import kotlinx.coroutines.delay

sealed interface Route {
    data object Main : Route
    data class Detail(val title: Title) : Route
    data class Player(val title: Title, val episode: Episode? = null) : Route
    data object Profile : Route
}

@Composable
fun BunApp(vm: BunViewModel = viewModel()) {
    var splashDone by remember { mutableStateOf(false) }
    val state = vm.state

    BunvisionTheme {
        AnimatedContent(
            targetState = when {
                !splashDone -> "splash"
                !state.signedIn -> "auth"
                else -> "app"
            },
            transitionSpec = { fadeIn(tween(360)) togetherWith fadeOut(tween(240)) },
            label = "phase",
        ) { phase ->
            when (phase) {
                "splash" -> SplashScreen(onDone = { splashDone = true })
                "auth" -> SignInScreen(onSignIn = vm::signIn)
                else -> AppContent(vm)
            }
        }
    }
}

@Composable
private fun AppContent(vm: BunViewModel) {
    val state = vm.state
    val stack = remember { mutableStateListOf<Route>(Route.Main) }
    val current = stack.last()

    val push: (Route) -> Unit = { stack.add(it) }
    val pop: () -> Unit = { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    BackHandler(enabled = stack.size > 1) { pop() }

    LaunchedEffect(state.snack) {
        if (state.snack != null) {
            delay(1_900)
            vm.consumeSnack()
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(BunBlack)
    ) {
        AnimatedContent(
            targetState = current,
            transitionSpec = {
                val enter = fadeIn(tween(300, easing = BunMotion.Glide)) +
                    scaleIn(initialScale = 0.96f, animationSpec = tween(380, easing = BunMotion.Glide))
                enter togetherWith fadeOut(tween(180))
            },
            label = "route",
        ) { route ->
            when (route) {
                Route.Main -> MainTabs(
                    state = state,
                    vm = vm,
                    onOpen = { push(Route.Detail(it)) },
                    onPlay = { title -> push(Route.Player(title, title.episodes.firstOrNull())) },
                    onProfile = { push(Route.Profile) },
                )

                is Route.Detail -> {
                    var full by remember(route.title.id) { mutableStateOf(route.title) }
                    LaunchedEffect(route.title.id) { full = vm.detail(route.title) }
                    DetailScreen(
                        title = full,
                        saved = vm.isSaved(full.id),
                        progress = state.progress[full.id],
                        related = relatedTo(full, state.catalogue),
                        sourceLabel = state.sourceLabel,
                        onBack = pop,
                        onPlay = { push(Route.Player(full, full.episodes.firstOrNull())) },
                        onPlayEpisode = { episode -> push(Route.Player(full, episode)) },
                        onOpen = { push(Route.Detail(it)) },
                        onSave = { vm.toggleSaved(full) },
                    )
                }

                is Route.Player -> PlayerScreen(
                    title = route.title,
                    episode = route.episode,
                    resolveUrl = { title, episode -> vm.streamUrl(title, episode) },
                    onBack = pop,
                    onProgress = { position, duration ->
                        vm.saveProgress(route.title.id, position, duration)
                    },
                )

                Route.Profile -> ProfileScreen(
                    displayName = vm.displayName,
                    email = state.email,
                    mode = state.mode,
                    sourceLabel = state.sourceLabel,
                    hasLibrary = vm.hasLibrary(),
                    onConnectLibrary = { url, user, pass -> vm.configureJellyfin(url, user, pass) },
                    onDisconnectLibrary = vm::disconnectJellyfin,
                    autoplayNext = state.autoplayNext,
                    autoplayPreviews = state.autoplayPreviews,
                    onAutoplayNext = vm::setAutoplayNext,
                    onAutoplayPreviews = vm::setAutoplayPreviews,
                    onBack = pop,
                    onSignOut = {
                        vm.signOut()
                        stack.clear()
                        stack.add(Route.Main)
                    },
                )
            }
        }

        AnimatedVisibility(
            visible = state.snack != null,
            enter = fadeIn(tween(160)),
            exit = fadeOut(tween(160)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 92.dp),
        ) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xF21C1C1C))
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            ) {
                Text(
                    text = state.snack.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = BunWhite,
                )
            }
        }
    }
}

@Composable
private fun MainTabs(
    state: BunUiState,
    vm: BunViewModel,
    onOpen: (Title) -> Unit,
    onPlay: (Title) -> Unit,
    onProfile: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            AnimatedContent(
                targetState = state.tab,
                transitionSpec = {
                    (fadeIn(tween(240, easing = BunMotion.Glide)) +
                        androidx.compose.animation.slideInHorizontally(
                            tween(320, easing = BunMotion.Glide)
                        ) { it / 18 })
                        .togetherWith(fadeOut(tween(130)))
                },
                label = "tab",
            ) { tab ->
                when (tab) {
                    BunTab.HOME -> HomeScreen(
                        state = state,
                        films = vm.films(),
                        series = vm.series(),
                        featuredFilms = vm.featuredFilms(),
                        featuredSeries = vm.featuredSeries(),
                        genres = vm.genres(),
                        onOpen = onOpen,
                        onPlay = onPlay,
                        onSave = vm::toggleSaved,
                        onProfile = onProfile,
                        onSearch = { vm.selectTab(BunTab.LAUGHS) },
                        onHomeTab = vm::selectHomeTab,
                        onCategory = vm::selectCategory,
                    )

                    BunTab.NEWS -> NewsScreen(
                        items = vm.news(),
                        onOpen = onOpen,
                    )

                    BunTab.LAUGHS -> LaughsScreen(
                        state = state,
                        laughs = vm.laughs(),
                        all = state.catalogue,
                        onQuery = vm::onQueryChange,
                        onOpen = onOpen,
                    )

                    BunTab.DOWNLOADS -> DownloadsScreen(
                        saved = state.myList,
                        inProgress = state.continueWatching,
                        smartDownloads = state.smartDownloads,
                        onSmartDownloads = vm::setSmartDownloads,
                        onOpen = onOpen,
                    )
                }
            }

            if (state.booting && state.feed == null) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(BunBlack),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = BunRed, strokeWidth = 2.dp)
                }
            }
        }
        BunBottomBar(
            selected = state.tab,
            onSelect = vm::selectTab,
        )
    }
}

private fun relatedTo(title: Title, pool: List<Title>): List<Title> {
    val sameGenre = pool.filter { other ->
        other.id != title.id && other.genres.any { it in title.genres }
    }
    val fallback = pool.filter { it.id != title.id }
    return (sameGenre + fallback).distinctBy { it.id }.take(10)
}
