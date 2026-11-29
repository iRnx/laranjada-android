package com.rnx.laranjada.feature.home

import androidx.compose.ui.graphics.Color

data class HomeUiState(
    val heroBanners: List<HeroBannerUi>,
    val selectedHeroIndex: Int,
    val categories: List<CategoryUi>,
    val selectedCategoryIndex: Int,
    val continueWatching: List<ContinueWatchingUi>,
    val comingSoon: List<MediaItemUi> = emptyList(),
    val contentSections: List<HomeContentSectionUi>,
    val collections: List<CollectionUi>
)

data class HeroBannerUi(
    val title: String,
    val year: String,
    val rating: String,
    val genres: List<String>,
    val duration: String,
    val quality: String,
    val synopsis: String,

    /*
     * Mantido por compatibilidade com
     * os pontos atuais da Home.
     *
     * Continua representando a imagem
     * preferencial de mobile.
     */
    val imageUrl: String,

    /*
     * [ALTERAÇÃO]
     *
     * Agora preservamos as três artes
     * disponibilizadas pelo backend.
     */
    val mobileImageUrl: String = "",
    val desktopImageUrl: String = "",
    val tvImageUrl: String = "",

    val gradientColors: List<Color>,
    val uuid: String,
    val contentType: String,
    val titleImageUrl: String = ""
)

data class CategoryUi(
    val name: String,
    val slug: String = "",
    val contentType: String? = null
)

data class ContinueWatchingUi(
    val title: String,
    val episodeInfo: String,
    val remainingTime: String,
    val progress: Float,
    val imageUrl: String,
    val gradientColors: List<Color>,

    val contentType: String,
    val contentUuid: String,

    val seriesUuid: String? = null,

    val positionSeconds: Long,
    val durationSeconds: Long,

    val seasonNumber: Int? = null,
    val episodeNumber: Int? = null,

    val lastWatchedAt: String = "",
    val locked: Boolean = false,
    val accessMessage: String = ""
)

data class HomeContentSectionUi(
    val title: String,
    val slug: String = "",
    val contentType: String,
    val items: List<MediaItemUi>
)

data class MediaItemUi(
    val title: String,
    val subtitle: String,
    val imageUrl: String,
    val progress: Float? = null,
    val gradientColors: List<Color>,
    val uuid: String,
    val contentType: String,
    val comingSoon: Boolean = false,
    val locked: Boolean = false,
    val accessMessage: String = ""
)

data class CollectionUi(
    val uuid: String,
    val title: String,
    val imageUrl: String,
    val gradientColors: List<Color>
)