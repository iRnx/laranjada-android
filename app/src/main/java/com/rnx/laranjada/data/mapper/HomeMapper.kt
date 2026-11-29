package com.rnx.laranjada.data.mapper

import androidx.compose.ui.graphics.Color
import com.rnx.laranjada.core.network.MediaUrlResolver
import com.rnx.laranjada.feature.home.CategoryUi
import com.rnx.laranjada.feature.home.CollectionUi
import com.rnx.laranjada.feature.home.ContinueWatchingUi
import com.rnx.laranjada.feature.home.HeroBannerUi
import com.rnx.laranjada.feature.home.HomeContentSectionUi
import com.rnx.laranjada.feature.home.HomeUiState
import com.rnx.laranjada.feature.home.MediaItemUi
import org.json.JSONArray
import org.json.JSONObject

object HomeMapper {

    fun fromJson(
        json: JSONObject
    ): HomeUiState {
        return HomeUiState(
            heroBanners =
                mapBanners(
                    json.optJSONArray(
                        "banners"
                    )
                ),

            selectedHeroIndex =
                0,

            categories =
                mapCategories(
                    json.optJSONArray(
                        "categories"
                    )
                ),

            selectedCategoryIndex =
                0,

            continueWatching =
                mapContinueWatching(
                    json.optJSONArray(
                        "continue_watching"
                    )
                ),

            comingSoon =
                mapComingSoon(
                    json.optJSONArray(
                        "coming_soon"
                    )
                ),

            contentSections =
                mapSections(
                    json.optJSONArray(
                        "sections"
                    )
                ),

            collections =
                mapCollections(
                    json.optJSONArray(
                        "collections"
                    )
                )
        )
    }

    private fun mapBanners(
        array: JSONArray?
    ): List<HeroBannerUi> {
        if (
            array == null
        ) {
            return emptyList()
        }

        return buildList {
            for (
            index in
            0 until array.length()
            ) {
                val item =
                    array.optJSONObject(
                        index
                    )
                        ?: continue

                val contentUuid =
                    item.optNullableString(
                        "content_uuid"
                    )

                val contentType =
                    item.optNullableString(
                        "content_type"
                    )

                if (
                    contentUuid.isNullOrBlank() ||
                    contentType.isNullOrBlank()
                ) {
                    continue
                }

                /*
                 * [ALTERAÇÃO]
                 *
                 * Preservamos as três versões
                 * do banner.
                 */
                val mobileImageRaw =
                    item.optNullableString(
                        "image_mobile_url"
                    )

                val desktopImageRaw =
                    item.optNullableString(
                        "image_url"
                    )

                val tvImageRaw =
                    item.optNullableString(
                        "image_tv_url"
                    )

                /*
                 * Cada versão possui fallback.
                 *
                 * Assim um banner antigo que ainda
                 * não tenha todas as três imagens
                 * continua funcionando.
                 */
                val mobileImageUrl =
                    MediaUrlResolver.resolve(
                        mobileImageRaw
                            ?: desktopImageRaw
                            ?: tvImageRaw
                    )

                val desktopImageUrl =
                    MediaUrlResolver.resolve(
                        desktopImageRaw
                            ?: mobileImageRaw
                            ?: tvImageRaw
                    )

                val tvImageUrl =
                    MediaUrlResolver.resolve(
                        tvImageRaw
                            ?: desktopImageRaw
                            ?: mobileImageRaw
                    )

                add(
                    HeroBannerUi(
                        title =
                            item.optString(
                                "title"
                            ),

                        year =
                            item.optNullableString(
                                "year"
                            )
                                ?: "",

                        rating =
                            item.optNullableString(
                                "rating"
                            )
                                ?: "",

                        genres =
                            mapStringArray(
                                item.optJSONArray(
                                    "genres"
                                )
                            ),

                        duration =
                            item.optNullableString(
                                "runtime"
                            )
                                ?: "",

                        quality =
                            "",

                        synopsis =
                            item.optNullableString(
                                "description"
                            )
                                ?: "",

                        /*
                         * Mantemos imageUrl usando
                         * a versão mobile para não
                         * alterar outros fluxos.
                         */
                        imageUrl =
                            mobileImageUrl,

                        mobileImageUrl =
                            mobileImageUrl,

                        desktopImageUrl =
                            desktopImageUrl,

                        tvImageUrl =
                            tvImageUrl,

                        gradientColors =
                            defaultGradient(
                                index
                            ),

                        uuid =
                            contentUuid,

                        contentType =
                            contentType,

                        titleImageUrl =
                            MediaUrlResolver.resolve(
                                item.optNullableString(
                                    "title_image_url"
                                )
                            )
                    )
                )
            }
        }
    }

    private fun mapCategories(
        array: JSONArray?
    ): List<CategoryUi> {
        if (
            array == null
        ) {
            return emptyList()
        }

        return buildList {
            for (
            index in
            0 until array.length()
            ) {
                val item =
                    array.optJSONObject(
                        index
                    )
                        ?: continue

                add(
                    CategoryUi(
                        name =
                            item.optString(
                                "title"
                            ),

                        slug =
                            item.optNullableString(
                                "slug"
                            )
                                ?: "",

                        contentType =
                            item.optNullableString(
                                "content_type"
                            )
                    )
                )
            }
        }
    }

    private fun mapContinueWatching(
        array: JSONArray?
    ): List<ContinueWatchingUi> {
        if (
            array == null
        ) {
            return emptyList()
        }

        return emptyList()
    }

    private fun mapComingSoon(
        array: JSONArray?
    ): List<MediaItemUi> {
        if (
            array == null
        ) {
            return emptyList()
        }

        return buildList {
            for (
            index in
            0 until array.length()
            ) {
                val item =
                    array.optJSONObject(
                        index
                    )
                        ?: continue

                val uuid =
                    item.optNullableString(
                        "uuid"
                    )
                        ?: continue

                val contentType =
                    item.optNullableString(
                        "content_type"
                    )
                        ?: continue

                add(
                    MediaItemUi(
                        title =
                            item.optNullableString(
                                "title"
                            )
                                ?: "",

                        subtitle =
                            "",

                        imageUrl =
                            MediaUrlResolver.resolve(
                                item.optNullableString(
                                    "image_url"
                                )
                            ),

                        progress =
                            null,

                        gradientColors =
                            defaultGradient(
                                600 +
                                        index
                            ),

                        uuid =
                            uuid,

                        contentType =
                            contentType,

                        comingSoon =
                            item.optBoolean(
                                "coming_soon",
                                true
                            ),

                        locked =
                            false,

                        accessMessage =
                            ""
                    )
                )
            }
        }
    }

    private fun mapSections(
        array: JSONArray?
    ): List<HomeContentSectionUi> {
        if (
            array == null
        ) {
            return emptyList()
        }

        return buildList {
            for (
            sectionIndex in
            0 until array.length()
            ) {
                val section =
                    array.optJSONObject(
                        sectionIndex
                    )
                        ?: continue

                val contentType =
                    section.optNullableString(
                        "content_type"
                    )
                        ?: ""

                val itemsArray =
                    section.optJSONArray(
                        "items"
                    )

                val items =
                    mapMediaItems(
                        array =
                            itemsArray,

                        fallbackContentType =
                            contentType,

                        sectionIndex =
                            sectionIndex
                    )

                if (
                    items.isEmpty()
                ) {
                    continue
                }

                add(
                    HomeContentSectionUi(
                        title =
                            section.optString(
                                "title"
                            ),

                        slug =
                            section.optNullableString(
                                "slug"
                            )
                                ?: "",

                        contentType =
                            contentType,

                        items =
                            items
                    )
                )
            }
        }
    }

    private fun mapMediaItems(
        array: JSONArray?,
        fallbackContentType: String,
        sectionIndex: Int
    ): List<MediaItemUi> {
        if (
            array == null
        ) {
            return emptyList()
        }

        return buildList {
            for (
            index in
            0 until array.length()
            ) {
                val item =
                    array.optJSONObject(
                        index
                    )
                        ?: continue

                val uuid =
                    item.optNullableString(
                        "uuid"
                    )
                        ?: continue

                val year =
                    item.optNullableString(
                        "year"
                    )

                val rating =
                    item.optNullableString(
                        "rating"
                    )

                val subtitle =
                    buildString {
                        if (
                            !year.isNullOrBlank()
                        ) {
                            append(
                                year
                            )
                        }

                        if (
                            !rating.isNullOrBlank() &&
                            rating != "0" &&
                            rating != "0.0"
                        ) {
                            if (
                                isNotBlank()
                            ) {
                                append(
                                    " • "
                                )
                            }

                            append(
                                rating
                            )
                        }
                    }

                add(
                    MediaItemUi(
                        title =
                            item.optString(
                                "title"
                            ),

                        subtitle =
                            subtitle,

                        imageUrl =
                            MediaUrlResolver.resolve(
                                item.optNullableString(
                                    "image_url"
                                )
                            ),

                        progress =
                            null,

                        gradientColors =
                            defaultGradient(
                                sectionIndex +
                                        index
                            ),

                        uuid =
                            uuid,

                        contentType =
                            item.optNullableString(
                                "content_type"
                            )
                                ?: fallbackContentType,

                        locked =
                            item.optBoolean(
                                "is_locked",
                                false
                            ),

                        accessMessage =
                            item.optJSONObject(
                                "watch_access"
                            )
                                ?.optNullableString(
                                    "message"
                                )
                                .orEmpty()
                    )
                )
            }
        }
    }

    private fun mapCollections(
        array: JSONArray?
    ): List<CollectionUi> {
        if (
            array == null
        ) {
            return emptyList()
        }

        return buildList {
            for (
            index in
            0 until array.length()
            ) {
                val item =
                    array.optJSONObject(
                        index
                    )
                        ?: continue

                val uuid =
                    item.optNullableString(
                        "uuid"
                    )
                        ?: continue

                add(
                    CollectionUi(
                        uuid =
                            uuid,

                        title =
                            item.optString(
                                "title"
                            ),

                        imageUrl =
                            MediaUrlResolver.resolve(
                                item.optNullableString(
                                    "image_url"
                                )
                            ),

                        gradientColors =
                            defaultGradient(
                                index
                            )
                    )
                )
            }
        }
    }

    private fun mapStringArray(
        array: JSONArray?
    ): List<String> {
        if (
            array == null
        ) {
            return emptyList()
        }

        return buildList {
            for (
            index in
            0 until array.length()
            ) {
                val value =
                    array.opt(
                        index
                    )

                when (
                    value
                ) {
                    is JSONObject -> {
                        val label =
                            value.optNullableString(
                                "name"
                            )
                                ?: value.optNullableString(
                                    "title"
                                )
                                ?: value.optNullableString(
                                    "label"
                                )

                        if (
                            !label.isNullOrBlank()
                        ) {
                            add(
                                label
                            )
                        }
                    }

                    is String -> {
                        val normalized =
                            value.trim()

                        if (
                            normalized.isNotBlank()
                        ) {
                            add(
                                normalized
                            )
                        }
                    }

                    else -> {
                        val normalized =
                            value
                                ?.toString()
                                ?.trim()
                                .orEmpty()

                        if (
                            normalized.isNotBlank() &&
                            normalized != "null"
                        ) {
                            add(
                                normalized
                            )
                        }
                    }
                }
            }
        }
    }

    private fun JSONObject.optNullableString(
        name: String
    ): String? {
        if (
            isNull(
                name
            )
        ) {
            return null
        }

        val value =
            optString(
                name
            )
                .trim()

        return value.ifBlank {
            null
        }
    }

    private fun defaultGradient(
        index: Int
    ): List<Color> {
        val gradients =
            listOf(
                listOf(
                    Color(
                        0xFF08121A
                    ),
                    Color(
                        0xFF0A0A0B
                    )
                ),

                listOf(
                    Color(
                        0xFF1E3A8A
                    ),
                    Color(
                        0xFF020617
                    )
                ),

                listOf(
                    Color(
                        0xFF7F1D1D
                    ),
                    Color(
                        0xFF111827
                    )
                ),

                listOf(
                    Color(
                        0xFF14532D
                    ),
                    Color(
                        0xFF020617
                    )
                ),

                listOf(
                    Color(
                        0xFF4C1D95
                    ),
                    Color(
                        0xFF111827
                    )
                ),

                listOf(
                    Color(
                        0xFF713F12
                    ),
                    Color(
                        0xFF111827
                    )
                )
            )

        return gradients[
            index %
                    gradients.size
        ]
    }
}