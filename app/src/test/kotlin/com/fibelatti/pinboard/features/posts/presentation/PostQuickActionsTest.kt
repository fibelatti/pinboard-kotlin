package com.fibelatti.pinboard.features.posts.presentation

import com.fibelatti.pinboard.core.AppMode
import com.fibelatti.pinboard.features.posts.domain.model.Post
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class PostQuickActionsTest {

    @ParameterizedTest
    @CsvSource(
        "PINBOARD, description, '', true",
        "PINBOARD, '', notes, false",
        "PINBOARD, '', '', false",
        "LINKDING, description, '', true",
        "LINKDING, '', notes, true",
        "LINKDING, '', '', false",
    )
    fun `ExpandDescription is available only when there is content to expand`(
        appMode: AppMode,
        description: String,
        notes: String,
        expected: Boolean,
    ) {
        val post = Post.EMPTY.copy(description = description, notes = notes)

        val result = PostQuickActions.allOptions(post = post, appMode = appMode)

        assertThat(result.contains(PostQuickActions.ExpandDescription(post))).isEqualTo(expected)
    }
}
