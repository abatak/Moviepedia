package com.batakantonio.moviepedia.di

import android.content.Context
import androidx.core.content.edit
import com.batakantonio.moviepedia.BuildConfig
import com.batakantonio.moviepedia.data.common.ApiMapper
import com.batakantonio.moviepedia.data.domain.Movie
import com.batakantonio.moviepedia.data.domain.repo.MovieRepository
import com.batakantonio.moviepedia.data.domain.repo_impl.MovieRepositoryImpl
import com.batakantonio.moviepedia.data.mapper_impl.MovieApiMapperImpl
import com.batakantonio.moviepedia.data.models.MovieDTO
import com.batakantonio.moviepedia.data.movie_detail.Actor
import com.batakantonio.moviepedia.data.movie_detail.ActorDTO
import com.batakantonio.moviepedia.data.movie_detail.MovieDetailDTO
import com.batakantonio.moviepedia.data.movie_detail.MovieTrailer
import com.batakantonio.moviepedia.data.movie_detail.MovieTrailerResult
import com.batakantonio.moviepedia.data.movie_detail.api.MovieDetailApiService
import com.batakantonio.moviepedia.data.movie_detail.domain.MovieDetailRepository
import com.batakantonio.moviepedia.data.movie_detail.domain.MovieTrailerRepository
import com.batakantonio.moviepedia.data.movie_detail.domain.model.MovieDetail
import com.batakantonio.moviepedia.data.movie_detail.mapper_impl.ActorDetailMapperImpl
import com.batakantonio.moviepedia.data.movie_detail.mapper_impl.MovieDetailMapperImpl
import com.batakantonio.moviepedia.data.movie_detail.mapper_impl.MovieTrailerMapperImpl
import com.batakantonio.moviepedia.data.movie_detail.repository_impl.MovieDetailRepositoryImpl
import com.batakantonio.moviepedia.data.movie_detail.repository_impl.MovieTrailerRepositoryImpl
import com.batakantonio.moviepedia.data.remote.api.MovieApiService
import com.batakantonio.moviepedia.utils.TMDB.BASE_URL
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.ANDROID
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders.ContentType
import io.ktor.http.URLProtocol
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideKtorClient(): HttpClient {
        return HttpClient(Android) {
            install(ContentNegotiation) {
                json(Json {
                    prettyPrint = true
                    coerceInputValues = true
                    ignoreUnknownKeys = true
                })
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 10_000
                connectTimeoutMillis = 10_000
            }

            install(Logging) {
                logger = Logger.ANDROID
                level = LogLevel.ALL
            }

            install(DefaultRequest) {
                url {
                    host = BASE_URL
                    protocol = URLProtocol.HTTPS
                    parameters.append("api_key", BuildConfig.TMDB_API_KEY)
                }
                header(ContentType, "application/json")
            }
        }
    }

    @Provides
    @Singleton
    fun provideMovieApiService(client: HttpClient): MovieApiService {
        return MovieApiService(client)
    }

    @Provides
    @Singleton
    fun provideMovieDetailApiService(client: HttpClient): MovieDetailApiService {
        return MovieDetailApiService(client)
    }


    @Provides
    @Singleton
    fun provideMovieRepository(
        movieApiService: MovieApiService,
        mapper: ApiMapper<List<Movie>, MovieDTO>
    ): MovieRepository = MovieRepositoryImpl(
        movieApiService, mapper
    )


    @Provides
    @Singleton
    fun provideMovieDetailRepository(
        movieDetailApiService: MovieDetailApiService,
        movieDetailMapper: ApiMapper<MovieDetail, MovieDetailDTO>,
        movieMapper: ApiMapper<List<Movie>, MovieDTO>,
        actorDetailMapper: ApiMapper<Actor, ActorDTO>
    ): MovieDetailRepository = MovieDetailRepositoryImpl(
        movieDetailApiService, movieDetailMapper, movieMapper, actorDetailMapper
    )


    @Provides
    @Singleton
    fun provideMovieTrailerRepository(
        movieDetailApiService: MovieDetailApiService,
        movieTrailerMapper: ApiMapper<List<MovieTrailer>, MovieTrailerResult>
    ): MovieTrailerRepository = MovieTrailerRepositoryImpl(
        movieDetailApiService, movieTrailerMapper
    )

    @Provides
    @Singleton
    fun provideMovieMapper(): ApiMapper<List<Movie>, MovieDTO> = MovieApiMapperImpl()

    @Provides
    @Singleton
    fun provideMovieDetailMapper(): ApiMapper<MovieDetail, MovieDetailDTO> = MovieDetailMapperImpl()

    @Provides
    @Singleton
    fun provideActorDetailMapper(): ApiMapper<Actor, ActorDTO> = ActorDetailMapperImpl()

    @Provides
    @Singleton
    fun provideMovieTrailerMapper(): ApiMapper<List<MovieTrailer>, MovieTrailerResult> =
        MovieTrailerMapperImpl()

    @Singleton
    class OnBoardingStore @Inject constructor(
        @ApplicationContext context: Context
    ) {

        /*
            This opens (or creates) the XML file on the phone's storage
            named 'moviepedia_prefs'. This file stays on the phone if the user closes the app
            or restarts their phone
         */
        private val sharedPrefs = context
            .getSharedPreferences("moviepedia_prefs", Context.MODE_PRIVATE)

        /*
           Read function. Looking for key 'completed'. If it doesn't
           find it, it returns false by default.
         */
        fun isOnBoardingComplete(): Boolean {
            return sharedPrefs.getBoolean("completed", false)
        }

        // Saves the value to 'completed' key
        fun saveStatus(completed: Boolean) {
            sharedPrefs.edit { putBoolean("completed", completed) }
        }
    }

    @Singleton
    class ThemeMode @Inject constructor(
        @ApplicationContext context: Context
    ) {
        private val prefs = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)

        fun isDarkMode(): Boolean {
            return prefs.getBoolean("save", false)
        }

        fun saveThemeMode(isDark: Boolean) {
            return prefs.edit {
                putBoolean("save", isDark)
            }
        }
    }
}





