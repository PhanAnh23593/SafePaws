package com.hanoipetadoption.core.utils

data class PageWindow(
    val page: Int,
    val pageCount: Int,
    val fromIndex: Int,
    val toIndex: Int,
)

/** Resolves a valid page even when deleting or filtering shrinks the collection. */
fun pageWindow(itemCount: Int, requestedPage: Int, pageSize: Int): PageWindow {
    require(itemCount >= 0)
    require(pageSize > 0)
    val pageCount = if (itemCount == 0) 1 else (itemCount - 1) / pageSize + 1
    val page = requestedPage.coerceIn(1, pageCount)
    val fromIndex = (page - 1) * pageSize
    val toIndex = fromIndex + minOf(pageSize, itemCount - fromIndex)
    return PageWindow(page, pageCount, fromIndex, toIndex)
}
