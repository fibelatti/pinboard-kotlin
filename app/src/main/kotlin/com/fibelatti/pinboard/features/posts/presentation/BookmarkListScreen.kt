package com.fibelatti.pinboard.features.posts.presentation

import android.content.ClipData
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListDefaults
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import com.fibelatti.core.android.extension.shareText
import com.fibelatti.pinboard.R
import com.fibelatti.pinboard.core.AppConfig.DEFAULT_PAGE_SIZE
import com.fibelatti.pinboard.core.AppMode
import com.fibelatti.pinboard.core.android.composable.EmptyListContent
import com.fibelatti.pinboard.core.android.composable.ErrorHandlerEffect
import com.fibelatti.pinboard.core.android.composable.LocalAppMessages
import com.fibelatti.pinboard.core.android.composable.PullRefreshLayout
import com.fibelatti.pinboard.core.android.composable.RadioSelectionDialogBottomSheet
import com.fibelatti.pinboard.core.android.composable.SelectionDialogBottomSheet
import com.fibelatti.pinboard.core.android.composable.TextWithBlockquote
import com.fibelatti.pinboard.core.android.composable.rememberJsonSheetDataSaver
import com.fibelatti.pinboard.core.android.icons.AppIcons
import com.fibelatti.pinboard.core.android.icons.ClearFilter
import com.fibelatti.pinboard.core.android.icons.Private
import com.fibelatti.pinboard.core.android.icons.ReadLater
import com.fibelatti.pinboard.core.android.icons.Save
import com.fibelatti.pinboard.core.android.icons.Share
import com.fibelatti.pinboard.core.android.icons.Sync
import com.fibelatti.pinboard.core.extension.ScrollDirection
import com.fibelatti.pinboard.core.extension.applySecureFlag
import com.fibelatti.pinboard.core.extension.copyToClipboard
import com.fibelatti.pinboard.core.extension.materialAlertDialogBuilder
import com.fibelatti.pinboard.core.extension.rememberScrollDirection
import com.fibelatti.pinboard.features.appstate.AccountSwitcherContent
import com.fibelatti.pinboard.features.appstate.AddPost
import com.fibelatti.pinboard.features.appstate.ByDateAddedNewestFirst
import com.fibelatti.pinboard.features.appstate.ByDateAddedOldestFirst
import com.fibelatti.pinboard.features.appstate.ByDateModifiedNewestFirst
import com.fibelatti.pinboard.features.appstate.ByDateModifiedOldestFirst
import com.fibelatti.pinboard.features.appstate.ByTitleAlphabetical
import com.fibelatti.pinboard.features.appstate.ByTitleAlphabeticalReverse
import com.fibelatti.pinboard.features.appstate.ClearSearch
import com.fibelatti.pinboard.features.appstate.EditPost
import com.fibelatti.pinboard.features.appstate.GetNextPostPage
import com.fibelatti.pinboard.features.appstate.Loaded
import com.fibelatti.pinboard.features.appstate.PostList
import com.fibelatti.pinboard.features.appstate.PostListContent
import com.fibelatti.pinboard.features.appstate.PostsForTag
import com.fibelatti.pinboard.features.appstate.Private
import com.fibelatti.pinboard.features.appstate.Refresh
import com.fibelatti.pinboard.features.appstate.SearchParameters
import com.fibelatti.pinboard.features.appstate.SetSorting
import com.fibelatti.pinboard.features.appstate.SortType
import com.fibelatti.pinboard.features.appstate.Unread
import com.fibelatti.pinboard.features.appstate.UserLoggedIn
import com.fibelatti.pinboard.features.appstate.ViewPost
import com.fibelatti.pinboard.features.appstate.ViewRandomPost
import com.fibelatti.pinboard.features.appstate.ViewSearch
import com.fibelatti.pinboard.features.appstate.find
import com.fibelatti.pinboard.features.appstate.pinboardQueryUrl
import com.fibelatti.pinboard.features.appstate.pinboardTagsUrl
import com.fibelatti.pinboard.features.filters.domain.model.SavedFilter
import com.fibelatti.pinboard.features.main.MainBottomAppBar
import com.fibelatti.pinboard.features.main.MainState
import com.fibelatti.pinboard.features.main.MainViewModel
import com.fibelatti.pinboard.features.posts.domain.model.PendingSync
import com.fibelatti.pinboard.features.posts.domain.model.Post
import com.fibelatti.pinboard.features.tags.domain.model.Tag
import com.fibelatti.pinboard.features.user.presentation.UserPreferencesViewModel
import com.fibelatti.ui.components.AppSheetState
import com.fibelatti.ui.components.ChipGroup
import com.fibelatti.ui.components.MultilineChipGroup
import com.fibelatti.ui.components.rememberAppSheetState
import com.fibelatti.ui.foundation.Shapes
import com.fibelatti.ui.preview.PreviewAccessibility
import com.fibelatti.ui.preview.PreviewAll
import com.fibelatti.ui.preview.PreviewThemesAndColors
import com.fibelatti.ui.theme.ExtendedTheme
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@Composable
fun BookmarkListScreen(
    modifier: Modifier = Modifier,
    mainViewModel: MainViewModel = hiltViewModel(),
    postListViewModel: PostListViewModel = hiltViewModel(),
    postDetailViewModel: PostDetailViewModel = hiltViewModel(),
    userPreferencesViewModel: UserPreferencesViewModel = hiltViewModel(),
    listState: LazyListState = rememberLazyListState(),
    cacheWindow: LazyLayoutCacheWindow = LazyListDefaults.cacheWindow(listState),
) {
    Surface(
        modifier = modifier,
        color = ExtendedTheme.colors.backgroundNoOverlay,
    ) {
        val appState by mainViewModel.appState.collectAsStateWithLifecycle()

        val postListContent by rememberUpdatedState(
            newValue = appState.content.find<PostListContent>() ?: return@Surface,
        )
        val postDetailScreenState by postDetailViewModel.screenState.collectAsStateWithLifecycle()

        val postListError by postListViewModel.error.collectAsStateWithLifecycle()
        val postDetailError by postDetailViewModel.error.collectAsStateWithLifecycle()
        val hasError by remember {
            derivedStateOf { postListError != null || postDetailError != null }
        }
        val isLoading by remember {
            derivedStateOf { (postListContent.shouldLoad != Loaded || postDetailScreenState.isLoading) && !hasError }
        }

        val userCredentials by userPreferencesViewModel.userCredentials.collectAsStateWithLifecycle()
        val userPreferences by userPreferencesViewModel.currentPreferences.collectAsStateWithLifecycle()
        val tagsClipboard = remember { mutableListOf<Tag>() }

        val localContext = LocalContext.current
        val localAppMessages = LocalAppMessages.current
        val localResources = LocalResources.current
        val localClipboard = LocalClipboard.current

        val coroutineScope = rememberCoroutineScope()

        val dataSaver = rememberJsonSheetDataSaver(Post.serializer())
        val bookmarkQuickActionsSheetState = rememberAppSheetState(dataSaver = dataSaver)
        val bookmarkDescriptionSheetState = rememberAppSheetState(dataSaver = dataSaver)
        val shareFilterResultsSheetState = rememberAppSheetState()
        val sortSelectionSheetState = rememberAppSheetState()

        LaunchedMainViewModelEffect(onSortClick = sortSelectionSheetState::showBottomSheet)
        LaunchedPostDetailViewModelEffect()
        ErrorHandlerEffect(error = postListError, handler = postListViewModel::errorHandled)
        ErrorHandlerEffect(error = postDetailError, handler = postDetailViewModel::errorHandled)

        BookmarkListScreen(
            appMode = appState.appMode,
            posts = postListContent.posts,
            isLoading = isLoading,
            onScrollDirectionChange = mainViewModel::setCurrentScrollDirection,
            onNextPageRequest = { mainViewModel.runAction(GetNextPostPage) },
            sortType = postListContent.sortType,
            searchParameters = postListContent.searchParameters,
            onActiveSearchClick = { mainViewModel.runAction(ViewSearch) },
            onClearClick = { mainViewModel.runAction(ClearSearch) },
            onSaveClick = {
                postListViewModel.saveFilter(
                    SavedFilter(
                        term = postListContent.searchParameters.term,
                        tags = postListContent.searchParameters.tags,
                        matchAll = postListContent.searchParameters.matchAll,
                        exactMatch = postListContent.searchParameters.exactMatch,
                    ),
                )
                localAppMessages.show(R.string.saved_filters_saved_feedback)
            },
            onShareClick = shareClick@{
                val username: String = userCredentials.getPinboardUsername() ?: return@shareClick
                val searchParameters: SearchParameters = postListContent.searchParameters

                when {
                    searchParameters.term.isNotBlank() && searchParameters.tags.isEmpty() -> {
                        localContext.shareText(
                            title = R.string.search_share_title,
                            text = searchParameters.pinboardQueryUrl(username = username),
                        )
                    }

                    searchParameters.term.isBlank() && searchParameters.tags.isNotEmpty() -> {
                        localContext.shareText(
                            title = R.string.search_share_title,
                            text = searchParameters.pinboardTagsUrl(username = username),
                        )
                    }

                    else -> {
                        shareFilterResultsSheetState.showBottomSheet()
                    }
                }
            },
            onPullToRefresh = { mainViewModel.runAction(Refresh()) },
            onPostClick = { post -> mainViewModel.runAction(ViewPost(post)) },
            onPostLongClick = { post ->
                bookmarkQuickActionsSheetState.showBottomSheet(post)
            },
            onTagClick = { post -> mainViewModel.runAction(PostsForTag(post)) },
            onPrivateClick = { mainViewModel.runAction(Private) },
            onReadLaterClick = { mainViewModel.runAction(Unread) },
            descriptionLines = postListContent.descriptionLines,
            sidePanelVisible = appState.sidePanelVisible,
            listState = listState,
            cacheWindow = cacheWindow,
        )

        BookmarkQuickActionsBottomSheet(
            sheetState = bookmarkQuickActionsSheetState,
            appMode = appState.appMode,
            tagsClipboard = tagsClipboard,
            hiddenPostQuickOptions = userPreferences.hiddenPostQuickOptions,
            onToggleReadLater = postDetailViewModel::toggleReadLater,
            onCopyTags = { tags ->
                tagsClipboard.clear()
                tagsClipboard.addAll(tags)

                coroutineScope.launch {
                    val clipData = ClipData.newPlainText(
                        localResources.getString(R.string.tags_title),
                        tags.joinToString(separator = " ") { it.name },
                    )
                    localClipboard.setClipEntry(ClipEntry(clipData))
                }

                localAppMessages.show(messageRes = R.string.feedback_tags_copied_to_clipboard)
            },
            onPasteTags = postDetailViewModel::addTags,
            onEdit = { post ->
                mainViewModel.runAction(action = EditPost(post))
            },
            onToggleArchive = postDetailViewModel::toggleArchived,
            onDelete = { post ->
                showDeleteConfirmationDialog(context = localContext) {
                    postDetailViewModel.deletePost(post)
                }
            },
            onSaveOfflineCopy = postDetailViewModel::saveOfflineCopy,
            onExpandDescription = { post ->
                bookmarkDescriptionSheetState.showBottomSheet(data = post)
            },
        )

        BookmarkDescriptionBottomSheet(
            sheetState = bookmarkDescriptionSheetState,
            appMode = appState.appMode,
        )

        ShareFilterResultsBottomSheet(
            sheetState = shareFilterResultsSheetState,
            searchParameters = postListContent.searchParameters,
            username = userCredentials.getPinboardUsername().orEmpty(),
        )

        SortingSelectionBottomSheet(
            sheetState = sortSelectionSheetState,
            appMode = appState.appMode,
            currentSelection = postListContent.sortType,
            onOptionSelect = { sortType -> mainViewModel.runAction(SetSorting(sortType)) },
        )
    }
}

// region ViewModel setup
@Composable
private fun LaunchedMainViewModelEffect(
    mainViewModel: MainViewModel = hiltViewModel(),
    onSortClick: () -> Unit,
) {
    val localLifecycle = LocalLifecycleOwner.current.lifecycle
    val currentOnSortClick by rememberUpdatedState(onSortClick)

    LaunchedEffect(Unit) {
        mainViewModel.menuItemClicks(contentType = PostListContent::class)
            .onEach { (menuItem, _) ->
                when (menuItem) {
                    is MainState.MenuItemComponent.SearchBookmarks -> {
                        mainViewModel.runAction(ViewSearch)
                    }

                    is MainState.MenuItemComponent.SortBookmarks -> {
                        currentOnSortClick()
                    }

                    is MainState.MenuItemComponent.RandomBookmark -> {
                        mainViewModel.runAction(ViewRandomPost)
                    }

                    is MainState.MenuItemComponent.SyncBookmarks -> {
                        mainViewModel.runAction(Refresh(force = true))
                    }

                    else -> Unit
                }
            }
            .flowWithLifecycle(localLifecycle)
            .launchIn(this)
        mainViewModel.fabClicks(contentType = PostListContent::class)
            .onEach { mainViewModel.runAction(AddPost) }
            .flowWithLifecycle(localLifecycle)
            .launchIn(this)
        mainViewModel.actionButtonClicks(contentType = AccountSwitcherContent::class)
            .onEach { data ->
                if (data is AppMode) {
                    mainViewModel.runAction(UserLoggedIn(appMode = data))
                }
            }
            .flowWithLifecycle(localLifecycle)
            .launchIn(this)
    }
}

@Composable
private fun LaunchedPostDetailViewModelEffect(
    postDetailViewModel: PostDetailViewModel = hiltViewModel(),
) {
    val screenState by postDetailViewModel.screenState.collectAsStateWithLifecycle()

    val localContext = LocalContext.current
    val localAppMessages = LocalAppMessages.current

    SideEffect(screenState) {
        val current = screenState
        when {
            current.deleted.getOrNull() == true -> {
                localAppMessages.show(R.string.posts_deleted_feedback)
                postDetailViewModel.userNotified()
            }

            current.deleted.isFailure -> {
                localContext.materialAlertDialogBuilder().apply {
                    setMessage(R.string.posts_deleted_error)
                    setPositiveButton(R.string.hint_ok) { dialog, _ -> dialog?.dismiss() }
                }.applySecureFlag().show()
            }

            current.updated.getOrNull() == true -> {
                localAppMessages.show(R.string.posts_updated_feedback)
                postDetailViewModel.userNotified()
            }

            current.updated.isFailure -> {
                localAppMessages.show(R.string.posts_updated_error)
                postDetailViewModel.userNotified()
            }
        }
    }

    OfflineCopySaveEffect(
        isSavingOfflineCopy = screenState.isSavingOfflineCopy,
        offlineCopySaved = screenState.offlineCopySaved,
        truncated = screenState.offlineCopy?.truncated == true,
        handler = postDetailViewModel::userNotified,
    )
}
// endregion ViewModel setup

// region Content
@Composable
fun BookmarkListScreen(
    appMode: AppMode,
    posts: PostList?,
    isLoading: Boolean,
    onScrollDirectionChange: (ScrollDirection) -> Unit,
    onNextPageRequest: () -> Unit,
    sortType: SortType,
    searchParameters: SearchParameters,
    onActiveSearchClick: () -> Unit,
    onClearClick: () -> Unit,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit,
    onPullToRefresh: () -> Unit,
    onPostClick: (Post) -> Unit,
    onPostLongClick: (Post) -> Unit,
    onTagClick: (Tag) -> Unit,
    onPrivateClick: () -> Unit,
    onReadLaterClick: () -> Unit,
    descriptionLines: Int,
    sidePanelVisible: Boolean,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    cacheWindow: LazyLayoutCacheWindow = LazyListDefaults.cacheWindow(listState),
) {
    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        val windowInsets = WindowInsets.safeDrawing
            .only(if (sidePanelVisible) WindowInsetsSides.Start else WindowInsetsSides.Horizontal)
            .add(WindowInsets(left = 16.dp, right = 16.dp, bottom = 8.dp))

        AnimatedVisibility(visible = searchParameters.isActive()) {
            ActiveSearch(
                appMode = appMode,
                onViewClick = onActiveSearchClick,
                onClearClick = onClearClick,
                onSaveClick = onSaveClick,
                onShareClick = onShareClick,
                modifier = Modifier.windowInsetsPadding(windowInsets),
            )
        }

        AnimatedVisibility(visible = isLoading) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(windowInsets)
                    .testTag(tag = "list-loading-indicator"),
                color = MaterialTheme.colorScheme.primary,
            )
        }

        if (posts == null && !isLoading) {
            EmptyListContent(
                title = stringResource(id = R.string.posts_empty_title),
                description = stringResource(id = R.string.posts_empty_description),
            )
        } else if (posts != null) {
            val scrollDirection by listState.rememberScrollDirection()
            val currentOnScrollDirectionChanged by rememberUpdatedState(onScrollDirectionChange)

            val shouldRequestNewPage by remember {
                derivedStateOf {
                    listState.layoutInfo.run {
                        visibleItemsInfo.isNotEmpty() &&
                            visibleItemsInfo.last().index >= totalItemsCount - (DEFAULT_PAGE_SIZE / 2)
                    }
                }
            }
            val currentOnNextPageRequested by rememberUpdatedState(onNextPageRequest)

            SideEffect(posts.canPaginate, shouldRequestNewPage) {
                if (posts.canPaginate && shouldRequestNewPage) currentOnNextPageRequested()
            }

            SideEffect(scrollDirection) {
                currentOnScrollDirectionChanged(scrollDirection)
            }

            val listWindowInsets = WindowInsets.safeDrawing
                .only(if (sidePanelVisible) WindowInsetsSides.Start else WindowInsetsSides.Horizontal)
                .add(WindowInsets(top = 8.dp, bottom = MainBottomAppBar.ContentClearance))

            PullRefreshLayout(
                onPullToRefresh = onPullToRefresh,
                listState = listState,
                cacheWindow = cacheWindow,
                contentPadding = listWindowInsets.asPaddingValues(),
            ) {
                items(posts.list, key = { it.id }) { post ->
                    BookmarkItem(
                        appMode = appMode,
                        post = post,
                        sortType = sortType,
                        alphabetizeTags = posts.alphabetizeTags,
                        onPostClick = onPostClick,
                        onPostLongClick = onPostLongClick,
                        descriptionLines = descriptionLines,
                        onTagClick = onTagClick,
                        onPrivateClick = onPrivateClick,
                        onReadLaterClick = onReadLaterClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveSearch(
    appMode: AppMode,
    onViewClick: () -> Unit,
    onClearClick: () -> Unit,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val minHeight = 36.dp
        val padding = PaddingValues(horizontal = 8.dp)

        FilledTonalButton(
            onClick = onViewClick,
            shapes = ExtendedTheme.defaultButtonShapes,
            modifier = Modifier.heightIn(min = minHeight),
            contentPadding = padding,
        ) {
            Text(
                text = stringResource(id = R.string.search_active),
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        FilledTonalButton(
            onClick = onClearClick,
            shapes = ExtendedTheme.defaultButtonShapes,
            modifier = Modifier.heightIn(min = minHeight),
            contentPadding = padding,
        ) {
            Icon(
                imageVector = AppIcons.ClearFilter,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }

        FilledTonalButton(
            onClick = onSaveClick,
            shapes = ExtendedTheme.defaultButtonShapes,
            modifier = Modifier.heightIn(min = minHeight),
            contentPadding = padding,
        ) {
            Icon(
                imageVector = AppIcons.Save,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }

        if (AppMode.PINBOARD == appMode) {
            FilledTonalButton(
                onClick = onShareClick,
                shapes = ExtendedTheme.defaultButtonShapes,
                modifier = Modifier.heightIn(min = minHeight),
                contentPadding = padding,
            ) {
                Icon(
                    imageVector = AppIcons.Share,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun BookmarkItem(
    appMode: AppMode,
    post: Post,
    sortType: SortType,
    alphabetizeTags: Boolean,
    onPostClick: (Post) -> Unit,
    onPostLongClick: (Post) -> Unit,
    descriptionLines: Int,
    onTagClick: (Tag) -> Unit,
    onPrivateClick: () -> Unit,
    onReadLaterClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 8.dp),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = { onPostClick(post) },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onPostLongClick(post)
                    },
                ),
            shape = Shapes.StandaloneShape,
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(
                modifier = Modifier.padding(start = 16.dp, top = 28.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (post.pendingSync != null) {
                    PendingSyncIndicator(
                        text = when (post.pendingSync) {
                            PendingSync.ADD -> stringResource(id = R.string.posts_pending_add)
                            PendingSync.UPDATE -> stringResource(id = R.string.posts_pending_update)
                            PendingSync.DELETE -> stringResource(id = R.string.posts_pending_delete)
                            PendingSync.ARCHIVE -> stringResource(id = R.string.posts_pending_archive)
                            PendingSync.UNARCHIVE -> stringResource(id = R.string.posts_pending_unarchive)
                        },
                    )
                }

                Text(
                    text = post.displayTitle,
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.onSurface,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2,
                    style = MaterialTheme.typography.titleMediumEmphasized.copy(fontSize = 18.sp),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    post.resolvedFaviconUrl?.let { faviconUrl ->
                        val painter: AsyncImagePainter = rememberAsyncImagePainter(model = faviconUrl)
                        val faviconState: AsyncImagePainter.State by painter.state.collectAsStateWithLifecycle()

                        AnimatedVisibility(
                            visible = faviconState is AsyncImagePainter.State.Success,
                            modifier = Modifier.size(16.dp),
                        ) {
                            Image(
                                painter = painter,
                                contentDescription = null,
                            )
                        }
                    }

                    Text(
                        text = post.url,
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                if (descriptionLines > 0 && post.displayDescription.isNotBlank()) {
                    TextWithBlockquote(
                        text = post.displayDescription,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = descriptionLines,
                        clickableLinks = false,
                    )
                }

                if (descriptionLines > 0 && AppMode.LINKDING == appMode && !post.notes.isNullOrBlank()) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 4.dp),
                    )

                    TextWithBlockquote(
                        text = post.notes,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = descriptionLines,
                        clickableLinks = false,
                    )
                }

                if (!post.tags.isNullOrEmpty()) {
                    val tags = remember(post.tags, alphabetizeTags) {
                        post.tags
                            .run { if (alphabetizeTags) sortedBy { it.name } else this }
                            .map { tag -> ChipGroup.Item(text = tag.name) }
                    }

                    MultilineChipGroup(
                        items = tags,
                        onItemClick = { item -> onTagClick(post.tags.first { tag -> tag.name == item.text }) },
                        modifier = Modifier.padding(top = 8.dp),
                        itemTextStyle = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                        ),
                    )
                }
            }
        }

        BookmarkFlags(
            time = if (sortType == ByDateModifiedNewestFirst || sortType == ByDateModifiedOldestFirst) {
                post.displayDateModified
            } else {
                post.displayDateAdded
            },
            private = post.private,
            readLater = post.readLater,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(y = (-12).dp, x = (-12).dp),
            onPrivateClick = onPrivateClick,
            onReadLaterClick = onReadLaterClick,
        )
    }
}

@Composable
fun PendingSyncIndicator(
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = AppIcons.Sync,
            contentDescription = null,
            modifier = Modifier.size(12.dp),
            tint = MaterialTheme.colorScheme.primary,
        )

        Text(
            text = text,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
        )
    }
}

@Composable
private fun BookmarkFlags(
    time: String,
    private: Boolean?,
    readLater: Boolean?,
    modifier: Modifier = Modifier,
    onPrivateClick: () -> Unit = {},
    onReadLaterClick: () -> Unit = {},
) {
    Row(
        modifier = modifier.height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (private == true) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .shadow(elevation = 2.dp, shape = MaterialTheme.shapes.medium)
                    .background(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    )
                    .clickable(onClick = onPrivateClick)
                    .padding(all = 8.dp)
                    .testTag("private-flag"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = AppIcons.Private,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        if (readLater == true) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .shadow(elevation = 2.dp, shape = MaterialTheme.shapes.medium)
                    .background(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    )
                    .clickable(onClick = onReadLaterClick)
                    .padding(all = 8.dp)
                    .testTag("read-later-flag"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = AppIcons.ReadLater,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        if (time.isNotEmpty()) {
            Text(
                text = time,
                modifier = Modifier
                    .fillMaxHeight()
                    .shadow(elevation = 2.dp, shape = MaterialTheme.shapes.medium)
                    .background(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    )
                    .padding(all = 8.dp),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            )
        }
    }
}
// endregion Content

// region Bottom sheets
@Composable
private fun BookmarkQuickActionsBottomSheet(
    sheetState: AppSheetState,
    appMode: AppMode,
    tagsClipboard: List<Tag>,
    hiddenPostQuickOptions: Set<String>,
    onToggleReadLater: (Post) -> Unit,
    onCopyTags: (List<Tag>) -> Unit,
    onPasteTags: (Post, List<Tag>) -> Unit,
    onEdit: (Post) -> Unit,
    onToggleArchive: (Post) -> Unit,
    onDelete: (Post) -> Unit,
    onSaveOfflineCopy: (Post) -> Unit,
    onExpandDescription: (Post) -> Unit,
) {
    val post: Post = sheetState.bottomSheetData() ?: return
    val localContext = LocalContext.current
    val localResources = LocalResources.current
    val localUriHandler = LocalUriHandler.current

    val allOptions: Map<PostQuickActions, Boolean> = remember(
        key1 = post,
        key2 = tagsClipboard,
        key3 = hiddenPostQuickOptions,
    ) {
        PostQuickActions.allOptions(post = post, appMode = appMode, tagsClipboard = tagsClipboard)
            .associateWith { option -> option.serializedName in hiddenPostQuickOptions }
    }

    SelectionDialogBottomSheet(
        sheetState = sheetState,
        title = stringResource(R.string.quick_actions_title),
        options = allOptions,
        optionName = { option -> localResources.getString(option.title) },
        optionIcon = PostQuickActions::icon,
        onOptionSelect = { option ->
            when (option) {
                is PostQuickActions.ToggleReadLater -> {
                    onToggleReadLater(post)
                }

                is PostQuickActions.CopyTags -> {
                    onCopyTags(option.tags)
                }

                is PostQuickActions.PasteTags -> {
                    onPasteTags(post, option.tags)
                }

                is PostQuickActions.Edit -> {
                    onEdit(post)
                }

                is PostQuickActions.ToggleArchived -> {
                    onToggleArchive(post)
                }

                is PostQuickActions.Delete -> {
                    onDelete(post)
                }

                is PostQuickActions.SaveOfflineCopy -> {
                    onSaveOfflineCopy(post)
                }

                is PostQuickActions.CopyUrl -> {
                    localContext.copyToClipboard(label = post.displayTitle, text = post.url)
                }

                is PostQuickActions.Share -> {
                    localContext.shareText(title = R.string.posts_share_title, text = post.url)
                }

                is PostQuickActions.ExpandDescription -> {
                    onExpandDescription(post)
                }

                is PostQuickActions.OpenBrowser -> {
                    localUriHandler.openUri(post.url)
                }

                is PostQuickActions.SearchWayback -> {
                    localUriHandler.openUri("https://web.archive.org/web/*/${post.url}")
                }

                is PostQuickActions.SendToWayback -> {
                    localUriHandler.openUri("https://web.archive.org/save/${post.url}")
                }

                is PostQuickActions.SendToArchiveToday -> {
                    localUriHandler.openUri("https://archive.today/submit/?url=${post.url}")
                }

                is PostQuickActions.SendToGhostArchive -> {
                    localUriHandler.openUri("https://ghostarchive.org/save/${post.url}")
                }
            }
        },
    )
}

@Composable
private fun SortingSelectionBottomSheet(
    sheetState: AppSheetState,
    appMode: AppMode,
    currentSelection: SortType,
    onOptionSelect: (SortType) -> Unit,
) {
    val localResources = LocalResources.current

    RadioSelectionDialogBottomSheet(
        sheetState = sheetState,
        title = stringResource(R.string.menu_main_sorting),
        options = buildList {
            add(ByDateAddedNewestFirst)
            add(ByDateAddedOldestFirst)

            if (AppMode.LINKDING == appMode) {
                add(ByDateModifiedNewestFirst)
                add(ByDateModifiedOldestFirst)
            }

            add(ByTitleAlphabetical)
            add(ByTitleAlphabeticalReverse)
        },
        optionName = { option ->
            val resId: Int = when (option) {
                is ByDateAddedNewestFirst -> R.string.sorting_by_date_added_newest_first
                is ByDateAddedOldestFirst -> R.string.sorting_by_date_added_oldest_first
                is ByDateModifiedNewestFirst -> R.string.sorting_by_date_modified_newest_first
                is ByDateModifiedOldestFirst -> R.string.sorting_by_date_modified_oldest_first
                is ByTitleAlphabetical -> R.string.sorting_by_title_alphabetical
                is ByTitleAlphabeticalReverse -> R.string.sorting_by_title_alphabetical_reverse
            }

            localResources.getString(resId)
        },
        currentSelection = currentSelection,
        onOptionSelect = onOptionSelect,
    )
}

@Composable
private fun ShareFilterResultsBottomSheet(
    sheetState: AppSheetState,
    searchParameters: SearchParameters,
    username: String,
) {
    val localContext = LocalContext.current
    val localResources = LocalResources.current

    SelectionDialogBottomSheet(
        sheetState = sheetState,
        title = stringResource(R.string.search_share_title),
        options = ShareSearchOption.entries,
        optionName = { option ->
            when (option) {
                ShareSearchOption.QUERY -> localResources.getString(R.string.search_share_query)
                ShareSearchOption.TAGS -> localResources.getString(R.string.search_share_tags)
            }
        },
        onOptionSelect = { option ->
            val url = when (option) {
                ShareSearchOption.QUERY -> searchParameters.pinboardQueryUrl(username = username)
                ShareSearchOption.TAGS -> searchParameters.pinboardTagsUrl(username = username)
            }
            localContext.shareText(R.string.search_share_title, url)
        },
    )
}
// endregion Bottoms sheets

// region Previews
@Composable
@PreviewAll
private fun BookmarkListScreenPreview(
    @PreviewParameter(provider = PostListProvider::class) posts: List<Post>,
) {
    ExtendedTheme {
        BookmarkListScreen(
            appMode = AppMode.LINKDING,
            posts = PostList(
                list = posts,
                totalCount = posts.size,
                canPaginate = false,
                alphabetizeTags = true,
            ),
            isLoading = true,
            onScrollDirectionChange = {},
            onNextPageRequest = {},
            sortType = ByDateModifiedNewestFirst,
            searchParameters = SearchParameters(term = "bookmark"),
            onActiveSearchClick = {},
            onClearClick = {},
            onSaveClick = {},
            onShareClick = {},
            onPullToRefresh = {},
            onPostClick = {},
            onPostLongClick = {},
            onTagClick = {},
            onPrivateClick = {},
            onReadLaterClick = {},
            descriptionLines = 5,
            sidePanelVisible = false,
        )
    }
}

@Composable
@PreviewThemesAndColors
@PreviewAccessibility
private fun ActiveSearchPreview() {
    ExtendedTheme {
        Box {
            ActiveSearch(
                onViewClick = {},
                onClearClick = {},
                onSaveClick = {},
                onShareClick = {},
                appMode = AppMode.LINKDING,
            )
        }
    }
}

@Composable
@PreviewThemesAndColors
@PreviewAccessibility
private fun BookmarkItemPreview(
    @PreviewParameter(provider = PostProvider::class) post: Post,
) {
    ExtendedTheme {
        Box(
            modifier = Modifier
                .background(ExtendedTheme.colors.backgroundNoOverlay)
                .safeDrawingPadding(),
        ) {
            BookmarkItem(
                appMode = AppMode.LINKDING,
                post = post,
                sortType = ByDateModifiedNewestFirst,
                alphabetizeTags = true,
                onPostClick = {},
                onPostLongClick = {},
                descriptionLines = 5,
                onTagClick = {},
                onPrivateClick = {},
                onReadLaterClick = {},
            )
        }
    }
}
// endregion Previews
