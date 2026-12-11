// Debug builds only: the entity group's screens over the mock core, for screenshots held against
// the iOS snapshots (android/PORTING.md).
//
//   android/scripts/shot.sh out.png -n app.ztunesmusic.android.entity/app.ztunes.gallery.EntityActivity -e page playlist
//   pages: search | search-results | search-suggest | search-videos | charts | new-releases | made-for-you |
//          whats-new | playlist | playlist-find | playlist-sort | editorial | liked | album | artist |
//          discography | shelf | mood | radio | mix | credits | about
//   or any deep link: -e link "encore://playlist/LOCALPLAYLIST:1?find=one" (several, separated by spaces)
package app.ztunes.gallery

import android.graphics.Color as PlatformColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import app.ztunes.app.AppModel
import app.ztunes.app.ProvideApp
import app.ztunes.app.Route
import app.ztunes.app.SheetSubject
import app.ztunes.app.Tab
import app.ztunes.components.ActionSheet
import app.ztunes.components.Marquee
import app.ztunes.components.ShareSheet
import app.ztunes.core.Discography
import app.ztunes.core.FixtureSource
import app.ztunes.core.MockCoreClient
import app.ztunes.core.likedPlaylistId
import app.ztunes.design.ArtworkCache
import app.ztunes.design.Detent
import app.ztunes.design.NavigationStack
import app.ztunes.design.Palette
import app.ztunes.design.PresentationBackground
import app.ztunes.design.PresentationCornerRadius
import app.ztunes.design.PresentationDetents
import app.ztunes.design.PresentationDragIndicator
import app.ztunes.design.Radius
import app.ztunes.design.Sheet
import app.ztunes.design.ZtunesTheme
import app.ztunes.screens.AboutRecommendationsSheet
import app.ztunes.screens.AlbumView
import app.ztunes.screens.ArtistView
import app.ztunes.screens.ChartsView
import app.ztunes.screens.CreditsPresenter
import app.ztunes.screens.DailyMixView
import app.ztunes.screens.MadeForYouView
import app.ztunes.screens.MoodView
import app.ztunes.screens.NewReleasesView
import app.ztunes.screens.PlaylistView
import app.ztunes.screens.RadioView
import app.ztunes.screens.SearchResultsView
import app.ztunes.screens.SearchView
import app.ztunes.screens.ShelfGridView
import app.ztunes.screens.WhatsNewView
import app.ztunes.shell.SheetGlass
import kotlinx.coroutines.delay

class EntityActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(SystemBarStyle.dark(PlatformColor.TRANSPARENT), SystemBarStyle.dark(PlatformColor.TRANSPARENT))
        super.onCreate(savedInstanceState)
        ArtworkCache.stubbed = intent.getStringExtra("art") != "live"
        Marquee.atRest = true
        ShareSheet.attach(this)
        // The core's pure discography function, as the real client installs it (the chips of the mock's artist).
        try {
            System.loadLibrary("encore_ffi")
            Discography.coreDiscography = { app.ztunes.core.ffi.discography(it) }
        } catch (_: Throwable) {}
        val page = intent.getStringExtra("page") ?: "search"
        val links: List<String> = intent.getStringExtra("link")?.split(" ") ?: when (page) {
            "search" -> listOf("encore://search")
            "search-results" -> listOf("encore://search?q=daft%20punk")
            "search-suggest" -> listOf("encore://search?q=daft%20p&suggest=1")
            "search-videos" -> listOf("encore://search?q=daft%20punk&chip=videos")
            "search-podcasts" -> listOf("encore://search?q=huberman&chip=podcasts")
            "charts" -> listOf("encore://charts")
            "new-releases" -> listOf("encore://new-releases")
            "made-for-you" -> listOf("encore://made-for-you")
            "whats-new" -> listOf("encore://whats-new")
            "playlist" -> listOf("encore://playlist/LOCALPLAYLIST:1")
            "playlist-find" -> listOf("encore://playlist/LOCALPLAYLIST:1?find=one")
            "playlist-find-open" -> listOf("encore://playlist/LOCALPLAYLIST:1?find=")
            "playlist-nomatch" -> listOf("encore://playlist/LOCALPLAYLIST:1?find=zzzz")
            "playlist-sort" -> listOf("encore://playlist/LOCALPLAYLIST:1?sort=title")
            "editorial" -> listOf("encore://play/LOCALPLAYLIST:1?index=1&pause=1", "encore://playlist/VLPLhwykgk4XwFlhenPwRXKx3pcOmCYfNe0Q")
            "mfy-playlist" -> listOf("encore://playlist/MFY_DAILY_1")
            "liked" -> listOf("encore://liked")
            "artist" -> listOf("encore://play/LOCALPLAYLIST:1?index=1&pause=1", "encore://artist/UCRr1xG_2WIDs18a6cIiCxeA")
            "discography" -> listOf("encore://discography/UCRr1xG_2WIDs18a6cIiCxeA")
            "discography-singles" -> listOf("encore://discography/UCRr1xG_2WIDs18a6cIiCxeA?filter=singles")
            "shelf" -> listOf("encore://shelf/podcat:1303?title=Comedy")
            "about" -> listOf("encore://about-recommendations")
            else -> emptyList()
        }
        val app = AppModel(MockCoreClient(FixtureSource.assets(this)))
        setContent {
            ZtunesTheme {
                ProvideApp(app) {
                    var ready by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        app.start()
                        val pool = (app.core as MockCoreClient).pool
                        when (page) {
                            "album" -> pool.firstOrNull { it.albumId != null }?.albumId?.let { app.router.push(Route.Album(it)) }
                            "mood" -> app.router.push(Route.Mood("ggMPOg1uX1JOQWZFeDByc2Jm", "Chill"))
                            "radio" -> pool.firstOrNull()?.let { app.router.push(Route.Radio("song", it.videoId, it.title)) }
                            "mix" -> app.router.push(Route.DailyMix("dailymix:a", "Your Mix 1", "Capital Cities, Justice and more", "mfy:Your Mix 1#0"))
                            "credits" -> { app.router.push(Route.Playlist("LOCALPLAYLIST:1")); pool.firstOrNull()?.let { CreditsPresenter.present(it, app, afterSheet = false) } }
                        }
                        for (l in links) { app.router.handle(l, app); delay(450) }
                        app.toast = null
                        ready = true
                    }
                    Box(Modifier.fillMaxSize().background(Palette.base)) {
                        if (ready) {
                            val tab = app.router.tab
                            NavigationStack(path = app.router.path(tab), onPop = { app.router.pop() }, root = {
                                if (tab == Tab.search) SearchView() else Box(Modifier.fillMaxSize())
                            }) { route ->
                                when (route) {
                                    is Route.Album -> AlbumView(id = route.id)
                                    is Route.Artist -> ArtistView(id = route.id)
                                    is Route.Playlist -> PlaylistView(id = route.id)
                                    is Route.DailyMix -> DailyMixView(id = route.id, title = route.title, subtitle = route.subtitle, art = route.thumbnail)
                                    Route.Liked -> PlaylistView(id = likedPlaylistId)
                                    is Route.Shelf -> ShelfGridView(id = route.id, title = route.title)
                                    is Route.Radio -> RadioView(kind = route.kind, id = route.id, name = route.name)
                                    is Route.SearchResults -> SearchResultsView(query = route.query)
                                    is Route.Mood -> MoodView(params = route.params, title = route.title)
                                    Route.MadeForYou -> MadeForYouView()
                                    Route.WhatsNew -> WhatsNewView()
                                    Route.Charts -> ChartsView()
                                    Route.NewReleases -> NewReleasesView()
                                    else -> Box(Modifier.fillMaxSize())
                                }
                            }
                        }
                    }
                    Sheet(item = app.sheet, onDismiss = { app.sheet = null }) { subject ->
                        PresentationDragIndicator(true)
                        PresentationBackground { SheetGlass() }
                        PresentationCornerRadius(Radius.glassSheet)
                        PresentationDetents(Detent.medium, Detent.large)
                        if (subject == SheetSubject.AboutRecommendations) AboutRecommendationsSheet() else ActionSheet(subject)
                    }
                    CreditsPresenter.Host()
                }
            }
        }
    }
}
