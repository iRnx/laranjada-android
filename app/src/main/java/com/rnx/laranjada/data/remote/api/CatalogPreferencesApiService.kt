package com.rnx.laranjada.data.remote.api

import com.rnx.laranjada.core.network.ApiHttpClient
import com.rnx.laranjada.core.network.ApiHttpException
import com.rnx.laranjada.core.network.MediaUrlResolver
import org.json.JSONArray
import org.json.JSONObject

enum class CatalogOrderKind(
    val apiValue: String,
    val endpoint: String
) {
    CATEGORIES(
        apiValue = "categories",
        endpoint = "/api/v1/catalog/preferences/categories/order/"
    ),
    COLLECTIONS(
        apiValue = "collections",
        endpoint = "/api/v1/catalog/preferences/collections/order/"
    )
}

data class CatalogOrderItem(
    val orderKey: String,
    val title: String,
    val position: Int,
    val slug: String = "",
    val uuid: String = "",
    val imageUrl: String = ""
)

data class CatalogOrderSnapshot(
    val profileUuid: String,
    val kind: CatalogOrderKind,
    val originalOrder: List<String>,
    val items: List<CatalogOrderItem>
)

data class CatalogOrderSaveResult(
    val profileUuid: String,
    val order: List<String>
)

class CatalogOrderApiException(
    val statusCode: Int,
    val code: String,
    message: String,
    val responseBody: String
) : Exception(message)

object CatalogPreferencesApiService {

    suspend fun getOrder(
        kind: CatalogOrderKind
    ): CatalogOrderSnapshot {

        val response =
            ApiHttpClient.get(
                kind.endpoint
            )

        if (!response.isSuccessful) {
            throw catalogError(
                statusCode = response.statusCode,
                body = response.body
            )
        }

        val json =
            response.requireSuccessJson()

        val profileUuid =
            json.optString("profile")
                .trim()

        val order =
            json.optJSONArray("order")
                .toStringList()

        val items =
            json.optJSONArray("items")
                .toItems(kind)

        return CatalogOrderSnapshot(
            profileUuid = profileUuid,
            kind = kind,
            originalOrder = order,
            items = items
        )
    }

    suspend fun saveOrder(
        kind: CatalogOrderKind,
        profileUuid: String,
        originalOrder: List<String>,
        order: List<String>
    ): CatalogOrderSaveResult {

        AuthApiService.csrf()

        val body =
            JSONObject()
                .put(
                    "profile",
                    profileUuid
                )
                .put(
                    "original",
                    JSONArray(originalOrder)
                )
                .put(
                    "order",
                    JSONArray(order)
                )

        val response =
            ApiHttpClient.putJson(
                path = kind.endpoint,
                body = body,
                requiresCsrf = true
            )

        if (!response.isSuccessful) {
            throw catalogError(
                statusCode = response.statusCode,
                body = response.body
            )
        }

        val json =
            response.requireSuccessJson()

        return CatalogOrderSaveResult(
            profileUuid =
                json.optString("profile")
                    .trim(),
            order =
                json.optJSONArray("order")
                    .toStringList()
        )
    }

    private fun catalogError(
        statusCode: Int,
        body: String
    ): Exception {

        val json =
            runCatching {
                JSONObject(body)
            }.getOrNull()

        val code =
            json?.optString("code")
                .orEmpty()
                .trim()

        val message =
            json?.optString("error")
                .orEmpty()
                .ifBlank {
                    json?.optString("detail")
                        .orEmpty()
                }
                .ifBlank {
                    runCatching {
                        ApiHttpException(
                            statusCode,
                            body
                        ).message
                    }.getOrNull()
                        .orEmpty()
                }
                .ifBlank {
                    "Não foi possível atualizar a ordem."
                }

        return CatalogOrderApiException(
            statusCode = statusCode,
            code = code,
            message = message,
            responseBody = body
        )
    }

    private fun JSONArray?.toStringList():
            List<String> {

        if (this == null) {
            return emptyList()
        }

        return buildList {
            for (
                index in
                0 until length()
            ) {
                val value =
                    optString(index)
                        .trim()

                if (value.isNotBlank()) {
                    add(value)
                }
            }
        }
    }

    private fun JSONArray?.toItems(
        kind: CatalogOrderKind
    ): List<CatalogOrderItem> {

        if (this == null) {
            return emptyList()
        }

        return buildList {

            for (
                index in
                0 until length()
            ) {

                val item =
                    optJSONObject(index)
                        ?: continue

                val orderKey =
                    item.optString(
                        "order_key"
                    ).trim()

                val title =
                    item.optString(
                        "title"
                    ).trim()

                if (
                    orderKey.isBlank() ||
                    title.isBlank()
                ) {
                    continue
                }

                add(
                    CatalogOrderItem(
                        orderKey =
                            orderKey,
                        title =
                            title,
                        position =
                            item.optInt(
                                "position",
                                index + 1
                            ),
                        slug =
                            item.optString(
                                "slug"
                            ).trim(),
                        uuid =
                            item.optString(
                                "uuid"
                            ).trim(),
                        imageUrl =
                            if (
                                kind ==
                                CatalogOrderKind.COLLECTIONS
                            ) {
                                MediaUrlResolver.resolve(
                                    item.optString(
                                        "image_url"
                                    ).trim()
                                )
                            } else {
                                ""
                            }
                    )
                )
            }
        }
    }
}
