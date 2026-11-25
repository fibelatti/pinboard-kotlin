package com.fibelatti.pinboard.features.linkding.data

import com.fibelatti.core.platform.ConnectivityInfoProvider
import com.fibelatti.pinboard.MockDataProvider.SAMPLE_HASH
import com.fibelatti.pinboard.MockDataProvider.SAMPLE_URL_VALID
import com.fibelatti.pinboard.MockDataProvider.createBookmarkLocal
import com.fibelatti.pinboard.MockDataProvider.createPost
import com.fibelatti.pinboard.core.util.DateFormatter
import com.fibelatti.pinboard.features.posts.data.model.PendingSyncDto
import com.fibelatti.pinboard.features.posts.domain.model.PendingSync
import com.google.common.truth.Truth.assertThat
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpStatusCode
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class PostsDataSourceLinkdingApiDeleteTest {

    private val mockApi = mockk<LinkdingApi>()
    private val mockDao = mockk<BookmarksDao>(relaxUnitFun = true)
    private val mockRemoteMapper = mockk<BookmarkRemoteMapper>()
    private val mockLocalMapper = mockk<BookmarkLocalMapper>()
    private val mockDateFormatter = mockk<DateFormatter>(relaxed = true)
    private val mockConnectivityInfoProvider = mockk<ConnectivityInfoProvider> {
        every { isConnected() } returns true
    }

    private val dataSource = PostsDataSourceLinkdingApi(
        linkdingApi = mockApi,
        linkdingDao = mockDao,
        bookmarkRemoteMapper = mockRemoteMapper,
        bookmarkLocalMapper = mockLocalMapper,
        dateFormatter = mockDateFormatter,
        connectivityInfoProvider = mockConnectivityInfoProvider,
    )

    @Test
    fun `GIVEN remote returns 404 WHEN delete is called THEN the local row is removed AND not marked pending`() =
        runTest {
            // GIVEN
            val post = createPost(pendingSync = PendingSync.DELETE)
            coEvery { mockApi.deleteBookmark(id = SAMPLE_HASH) } throws ClientRequestException(
                response = mockk(relaxed = true) { every { status } returns HttpStatusCode.NotFound },
                cachedResponseText = "",
            )

            // WHEN
            val result = dataSource.delete(post)

            // THEN
            assertThat(result.isSuccess).isTrue()
            coVerify { mockDao.deleteBookmark(id = SAMPLE_HASH) }
            coVerify(exactly = 0) { mockDao.saveBookmarks(any()) }
        }

    @Test
    fun `GIVEN remote fails with a server error WHEN delete is called THEN the row is marked pending delete`() =
        runTest {
            // GIVEN
            val post = createPost(pendingSync = null)
            val existing = createBookmarkLocal(pendingSync = null)
            coEvery { mockApi.deleteBookmark(id = SAMPLE_HASH) } throws ServerResponseException(
                response = mockk(relaxed = true) {
                    every { status } returns HttpStatusCode.InternalServerError
                },
                cachedResponseText = "",
            )
            coEvery { mockDao.getBookmark(id = SAMPLE_HASH, url = SAMPLE_URL_VALID) } returns existing

            // WHEN
            val result = dataSource.delete(post)

            // THEN
            assertThat(result.isSuccess).isTrue()
            coVerify(exactly = 0) { mockDao.deleteBookmark(id = any()) }
            coVerify {
                mockDao.saveBookmarks(
                    withArg { saved ->
                        assertThat(saved.single())
                            .isEqualTo(existing.copy(pendingSync = PendingSyncDto.DELETE))
                    },
                )
            }
        }
}
