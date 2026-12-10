package com.afkanerd.smswithoutborders_libsmsmms.ui

import android.Manifest
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.afkanerd.lib_smsmms_android.R
import com.afkanerd.smswithoutborders_libsmsmms.data.Addresses
import com.afkanerd.smswithoutborders_libsmsmms.data.SmsManager
import com.afkanerd.smswithoutborders_libsmsmms.data.entities.Conversations
import com.afkanerd.smswithoutborders_libsmsmms.extensions.context.call
import com.afkanerd.smswithoutborders_libsmsmms.extensions.context.cancelNotification
import com.afkanerd.smswithoutborders_libsmsmms.extensions.context.getDefaultSimSubscription
import com.afkanerd.smswithoutborders_libsmsmms.extensions.context.getFileNameFromUri
import com.afkanerd.smswithoutborders_libsmsmms.extensions.context.getMimeTypeFromUri
import com.afkanerd.smswithoutborders_libsmsmms.extensions.context.getThreadId
import com.afkanerd.smswithoutborders_libsmsmms.extensions.context.isDualSim
import com.afkanerd.smswithoutborders_libsmsmms.extensions.context.isShortCode
import com.afkanerd.smswithoutborders_libsmsmms.extensions.context.makeE16PhoneNumber
import com.afkanerd.smswithoutborders_libsmsmms.extensions.context.retrieveContactName
import com.afkanerd.smswithoutborders_libsmsmms.extensions.context.settingsGetConversationsSubscriptionId
import com.afkanerd.smswithoutborders_libsmsmms.ui.components.ChatCompose
import com.afkanerd.smswithoutborders_libsmsmms.ui.components.ConversationCrudBottomBar
import com.afkanerd.smswithoutborders_libsmsmms.ui.components.FailedMessageOptionsModal
import com.afkanerd.smswithoutborders_libsmsmms.ui.components.MessageInfoAlert
import com.afkanerd.smswithoutborders_libsmsmms.ui.components.SearchCounterCompose
import com.afkanerd.smswithoutborders_libsmsmms.ui.components.SearchTopAppBarText
import com.afkanerd.smswithoutborders_libsmsmms.ui.components.ShortCodeAlert
import com.afkanerd.smswithoutborders_libsmsmms.ui.components.conversations.ConversationDropDown
import com.afkanerd.smswithoutborders_libsmsmms.ui.components.conversations.ConversationUi
import com.afkanerd.smswithoutborders_libsmsmms.ui.navigation.ContactDetailsScreenNav
import com.afkanerd.smswithoutborders_libsmsmms.ui.navigation.HomeScreenNav
import com.afkanerd.smswithoutborders_libsmsmms.ui.navigation.ImageViewScreenNav
import com.afkanerd.smswithoutborders_libsmsmms.ui.viewModels.ConversationsViewModel
import com.afkanerd.smswithoutborders_libsmsmms.ui.viewModels.CustomsConversationsViewModel
import com.afkanerd.smswithoutborders_libsmsmms.ui.viewModels.ThreadsViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield

private fun backHandler(
    context: Context,
    text: String,
    mmsUri: Uri?,
    address: String,
    subId: Long,
    viewModel: ConversationsViewModel,
    navController: NavController,
    threadId: Int,
) {
    if(text.isNotBlank()) {
        ConversationsViewModel().addDraft(
            context,
            body = text,
            mmsUri = mmsUri,
            address = address,
            subId = subId,
            threadId = threadId,
        ) {}
    }

    if(viewModel.getSelectedItemCount() > 0)
        viewModel.removeAllSelectedItems()
    else if(!navController.popBackStack()) {
        navController.navigate(HomeScreenNav()) {
            popUpTo(navController.graph.startDestinationId) {
                inclusive = true
            }
        }
    }
}
const val requiredReadPhoneStatePermissions = Manifest.permission.READ_PHONE_STATE

private fun lifecycleObservations(
    onResumeChangeCallback: () -> Unit,
    onDestroyChangeCallback: () -> Unit,
) : LifecycleEventObserver {
    val observer = LifecycleEventObserver { _, event ->
        if(event == Lifecycle.Event.ON_DESTROY) {
            onDestroyChangeCallback()
        }
        if(event == Lifecycle.Event.ON_RESUME) {
            onResumeChangeCallback()
        }
    }
    return observer
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class,
    ExperimentalPermissionsApi::class
)
@Composable
fun ConversationsMainLayout(
    addresses: Addresses,
    navController: NavController,
    threadsViewModel: ThreadsViewModel,
    conversationsViewModel: ConversationsViewModel,
    searchQuery: String? = null,
    text: String = "",
    foldOpen: Boolean = false,
    threadId: Int? = null,
    imageUri: Uri? = null,
    customComposable: (@Composable () -> Unit)? = null,
    customMenuItems: (@Composable ((Boolean) -> Unit) -> Unit)? = null,
    customsConversationsViewModel: CustomsConversationsViewModel? = null,
    customDataView: (@Composable (Conversations) -> Unit)? = null,
) {

    val readPhoneStatePermission = rememberPermissionState(requiredReadPhoneStatePermissions)
    if(!readPhoneStatePermission.status.isGranted) {
        navController.navigate(HomeScreenNav())
        return
    }

    val context = LocalContext.current
    val inPreviewMode = LocalInspectionMode.current
    val lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val coroutineScope = remember { CoroutineScope(Dispatchers.Default) }
    val scrollBehaviour = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

    val address = remember{ if (addresses.isLocal) addresses.getAddress else addresses.getFullE164Address }

    var typingText by remember{ mutableStateOf(text) }
    var typingMmsImage by remember{ mutableStateOf<Uri?>(null) }

    val subscriptionIdPrefs by context.settingsGetConversationsSubscriptionId(address)
        .collectAsState(null, coroutineScope.coroutineContext)

    var subscriptionId by remember{ mutableLongStateOf(
        context.getDefaultSimSubscription() ?: -1) }

    var highlightedMessage by remember{ mutableStateOf<Conversations?>(null) }

    var isBlocked by remember { mutableStateOf( false ) }

    var contactName by remember{ mutableStateOf( context
        .retrieveContactName(address) ?: address )}

    val isMute by conversationsViewModel.isMuted.collectAsStateWithLifecycle()
    val isArchived by conversationsViewModel.isArchived.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf(searchQuery) }
    var searchIndex by remember { mutableIntStateOf(0) }

    var threadId by remember { mutableIntStateOf(
        if(inPreviewMode) 0 else { threadId ?: context.getThreadId(address) })
    }

    val messages = remember(threadId) {
        conversationsViewModel.getConversations(context, threadId) { cui ->
            navController.navigate(
                ImageViewScreenNav(
                    contentUri = cui.conversation.mms_content_uri.toString(),
                    address = contactName,
                    date = "", // TODO
                    filename = cui.conversation.mms_filename
                        ?: System.currentTimeMillis()
                            .toString(),
                    mimeType = cui.conversation.mms_mimetype ?: "image/jpeg",
                )
            )
        }
    }

    val inboxMessagesItems = messages.collectAsLazyPagingItems()
    var showFailedRetryModal by rememberSaveable { mutableStateOf(false) }
    var searchIndexes by remember { mutableStateOf(emptyList<Int>())}

    val selectedItems by conversationsViewModel.selectedItems.collectAsState()

    var openAlertDialog by remember { mutableStateOf(false)}

    val isShortCode = if(inPreviewMode) false else isShortCode(address)

    var openInfoAlert by remember { mutableStateOf(false) }


    val listState = rememberLazyListState()
    DisposableEffect(lifecycleOwner) {
        val observer = lifecycleObservations(
            onDestroyChangeCallback = {
                if(typingText.isNotBlank()) {
                    conversationsViewModel.addDraft(
                        context,
                        body = typingText,
                        mmsUri = typingMmsImage,
                        address = address,
                        subId = subscriptionId,
                        threadId = threadId,
                    ) {}
                }
            },
            onResumeChangeCallback = {
                context.cancelNotification(threadId)
                if(text.isBlank()) {
                    conversationsViewModel.fetchDraft(context, threadId) {
                        typingText = it?.sms?.body!!
                        conversationsViewModel.clearDraft(context, it)
                        if(searchQuery.isNullOrEmpty()) {
                            scope.launch{
                                listState.animateScrollToItem(0)
                            }
                        }
                    }
                }

                threadsViewModel.get(context, threadId) {
                    it?.let { thread ->
                        threadsViewModel.update(context, listOf(thread.apply {
                            this.unread = false
                        }))
                    }
                }
            }
        )

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(subscriptionIdPrefs) {
        if(context.isDualSim()) {
            subscriptionIdPrefs?.let { subscriptionId = it }
        }
    }

    LaunchedEffect(Unit){
        if(!searchQuery.isNullOrEmpty()) {
            conversationsViewModel.search(
                context,
                searchQuery!!,
                threadId=threadId
            ) { indexes ->
                searchIndexes = indexes
            }
        }
    }

    val isSecured by (customsConversationsViewModel?.isSecured ?: MutableStateFlow(false))
        .collectAsStateWithLifecycle()

    var rememberMenuExpanded by remember{ mutableStateOf(false) }
    ConversationDropDown(
        context = context,
        expanded = rememberMenuExpanded,
        navController = navController,
        address = address,
        threadId = threadId,
        isMute = isMute,
        isBlocked = isBlocked,
        isArchived = isArchived,
        threadsViewModel = threadsViewModel,
        conversationsViewModel = conversationsViewModel,
        customMenuItems = customMenuItems,
        onArchiveCallback = {
            backHandler(
                context,
                typingText,
                typingMmsImage,
                address,
                subscriptionId,
                viewModel = conversationsViewModel,
                navController = navController,
                threadId = threadId,
            )
        },
        onDropDownCloseCallback = { rememberMenuExpanded = false }
    )

    BackHandler {
        if(!searchQuery.isNullOrEmpty()) searchQuery = ""
        else backHandler(
            context = context,
            text = typingText,
            mmsUri = typingMmsImage,
            address = address,
            subId = subscriptionId,
            viewModel = conversationsViewModel,
            navController = navController,
            threadId = threadId,
        )
    }

    Scaffold (
        modifier = Modifier
            .safeDrawingPadding()
            .nestedScroll(scrollBehaviour.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    if(searchQuery.isNullOrEmpty()) {
                        TextButton(onClick = {
                            navController.navigate(
                                ContactDetailsScreenNav(
                                    address = address,
                                    encryptionAvailable = isSecured,
                                    subscriptionId = subscriptionId.toInt()
                                )
                            )
                        }) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    if(LocalInspectionMode.current) "Template" else contactName,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if(isMute || inPreviewMode) {
                                    Spacer(Modifier.padding(4.dp))
                                    Icon(
                                        Icons.Filled.NotificationsOff,
                                        "muted",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                if (isSecured || inPreviewMode) {
                                    Spacer(Modifier.padding(4.dp))
                                    Icon(
                                        Icons.Filled.Security,
                                        "secured",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                    else {
                        SearchTopAppBarText(
                            searchQuery!!,
                            cancelCallback = { searchQuery = "" }
                        ) {
                            searchIndexes = emptyList()
                            searchQuery = it
                        }
                    }
                },
                navigationIcon = {
                    if(!foldOpen) {
                        IconButton(onClick = {
                            if(!searchQuery.isNullOrEmpty()) searchQuery = ""
                            else backHandler(
                                context = context,
                                text = typingText,
                                mmsUri = typingMmsImage,
                                address = address,
                                subId = subscriptionId,
                                viewModel = conversationsViewModel,
                                navController = navController,
                                threadId = threadId,
                            )
                            conversationsViewModel.removeAllSelectedItems()
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack,
                                stringResource(R.string.go_back))
                        }
                    }
                },
                actions = {
                    if(searchQuery.isNullOrEmpty()) {
                        if(!isShortCode) {
                            IconButton(onClick = { context.call(address) }) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = stringResource(R.string.call)
                                )
                            }
                        }
                        IconButton(onClick = {
                            rememberMenuExpanded = true
                        }) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = stringResource(R.string.open_menu)
                            )
                        }

                    }
                },
                scrollBehavior = scrollBehaviour
            )
        },
        bottomBar = {
            if(selectedItems.isNotEmpty()) {
                ConversationCrudBottomBar(
                    conversationsViewModel,
                    navController,
                    onInfoRequested = {
                        openInfoAlert = true
                        highlightedMessage = it
                    },
                    onCompleted = { conversationsViewModel.removeAllSelectedItems() }
                ) {
                    conversationsViewModel.removeAllSelectedItems()
                }
            }
            else if(!searchQuery.isNullOrEmpty()) {
                SearchCounterCompose(
                    index = (searchIndex + 1).toString(),
                    total=searchIndexes.size.toString(),
                    forwardClick = {
                        if(searchIndex + 1 >= searchIndexes.size)
                            searchIndex = 0
                        else searchIndex += 1
                        scope.launch {
                            if(searchIndexes.size >= searchIndex)
                                listState.animateScrollToItem(
                                    searchIndexes[searchIndex],
                                    0
                                )
                        }
                    },
                    backwardClick = {
                        if(searchIndex - 1 < 0)
                            searchIndex = searchIndexes.size - 1
                        else searchIndex -= 1
                        scope.launch {
                            listState.animateScrollToItem(
                                searchIndexes[searchIndex],
                                0
                            )
                        }
                    }
                )
            }
            else if(isShortCode) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.conversation_shortcode_description),
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp
                    )
                    TextButton(onClick = {
                        openAlertDialog = true
                    }) {
                        Text(
                            stringResource(R.string.conversation_shortcode_action_button),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
            else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    ChatCompose(
                        value = typingText,
                        subscriptionId = subscriptionId,
                        simCardChooserCallback = {
                            navController.navigate(
                                ContactDetailsScreenNav(
                                    address,
                                    isSecured,
                                    subscriptionId.toInt()
                                )
                            )
                        },
                        valueChanged = {
                            typingText = it
                        },
                        mmsValueChanged = {
                            typingMmsImage = it
                        },
                        mmsCancelledCallback = {
                            typingMmsImage = null
                        },
                        sendMmsCallback = {
                            conversationsViewModel.sendMms(
                                context,
                                it,
                                text = typingText,
                                address = addresses,
                                subscriptionId = subscriptionId,
                                threadId = threadId,
                                filename = context.getFileNameFromUri(it)
                                    ?: System.currentTimeMillis().toString(),
                                mimeType = context.getMimeTypeFromUri(it) ?: "image/jpeg"
                            ){}
                            typingMmsImage = null
                            typingText = ""
                        },
                        smsSendCallback = {
                            if (customsConversationsViewModel != null) {
                                customsConversationsViewModel.sendSms(
                                    context,
                                    text = typingText,
                                    address = addresses,
                                    subscriptionId = subscriptionId,
                                    threadId = threadId,
                                    data = null,
                                    bundle = null
                                ){}
                            } else {
                                conversationsViewModel.sendSms(
                                    context,
                                    text = typingText,
                                    address = addresses,
                                    subscriptionId = subscriptionId,
                                    threadId = threadId,
                                    data = null,
                                    bundle = null
                                ){}
                            }
                            typingText = ""
                        },
                        imageUri = imageUri
                    )
                }
            }
        },
    ) { innerPadding ->

        val listState = rememberLazyListState()
        val scope = rememberCoroutineScope()

        // Store the first item's ID
        var lastTopItemId by remember { mutableStateOf<Any?>(null) }

        LaunchedEffect(inboxMessagesItems) {
            snapshotFlow {
                // Peek at index 0 without triggering page loads
                if (inboxMessagesItems.itemCount > 0) inboxMessagesItems.peek(0)?.id else null
            }
                .filterNotNull()
                .distinctUntilChanged()
                .collect { newTopId ->
                    if (lastTopItemId != null && lastTopItemId != newTopId) {
                        // A new message arrived at index 0
                        scope.launch {
                            // Yield execution to allow Compose to finish the layout pass for index 0
                            yield()

                            // Force the scroll
                            listState.animateScrollToItem(0)
                        }
                    }
                    lastTopItemId = newTopId
                }
        }

        Box(
            modifier = Modifier
                .padding(innerPadding)
                .imePadding()
        ) {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = listState,
                reverseLayout = true,
            ) {
                items(
                    count = inboxMessagesItems.itemCount,
                    key =  inboxMessagesItems.itemKey{ it.id },
                    contentType = inboxMessagesItems.itemContentType { it.conversation.sms?.type }
                ) { index ->
                    val conversationsUi = inboxMessagesItems[index]
                    conversationsUi?.let { conversationUi ->
                        val conversation = conversationUi.conversation
                        if(conversation.sms_data != null) {
                            customDataView?.invoke(conversation)
                        } else {
                            val isSelected = remember(selectedItems) {
                                selectedItems.contains(conversationsUi)
                            }

                            ConversationUi(
                                modifier = Modifier.animateItem(),
                                conversationsUi = conversationsUi,
                                isSelected = isSelected,
                                searchQuery = searchQuery,
                                onFailClickCallback = {
                                    highlightedMessage = conversation
                                    showFailedRetryModal = true
                                },
                                onLongClickCallback = {
                                    conversationsUi.onLongClick(conversationsUi)
                                },
                                onClickCallback = {
                                    conversationsUi.onClick(conversationsUi)
                                },
                                cuiList = inboxMessagesItems.itemSnapshotList.items,
                                index = index
                            )
                        }
                    }

                }
            }

            val showScrollToBottom by remember {
                derivedStateOf {
                    listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
                }
            }

            if(showScrollToBottom) {
                Button(
                    onClick = {
                        searchQuery = null
                        searchIndexes = emptyList()
                        searchIndex = 0

                        scope.launch { listState.animateScrollToItem(0) }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.outline
                    ),
                    contentPadding = PaddingValues(8.dp),
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.BottomCenter)
                        .clip(CircleShape)
                        .size(50.dp)
                ) {
                    Icon(
                        modifier = Modifier.size(50.dp),
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.down_to_latest_content),
                        tint= MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }

            if(openAlertDialog) {
                ShortCodeAlert {
                    openAlertDialog = false
                }
            }

            if(openInfoAlert && highlightedMessage != null) {
                MessageInfoAlert( highlightedMessage!!) {
                    highlightedMessage = null
                    openInfoAlert = false
                }
            }
        }

        if(showFailedRetryModal) {
            FailedMessageOptionsModal(
                retryCallback = {
                    showFailedRetryModal = false
                    highlightedMessage?.let { conversation ->
                        conversationsViewModel.delete(context, listOf(conversation)) {
                            if(conversation.mms_content_uri != null) {
                                val uri = conversation.mms_content_uri!!.toUri()
                                conversationsViewModel.sendMms(
                                    context,
                                    uri,
                                    text = conversation.mms_text ?: conversation.sms?.body ?: "",
                                    address = addresses,
                                    subscriptionId = subscriptionId,
                                    threadId = threadId,
                                    filename = context.getFileNameFromUri(uri)
                                        ?: System.currentTimeMillis().toString(),
                                    mimeType = context.getMimeTypeFromUri(uri) ?: "image/jpeg"
                                ){}
                                typingMmsImage = null
                                typingText = ""
                            } else {
                                conversationsViewModel.sendSms(
                                    context,
                                    text = conversation.sms?.body!!,
                                    address = addresses,
                                    subscriptionId = conversation.sms?.sub_id!!,
                                    threadId = conversation.sms?.thread_id!!,
                                    data = null
                                ){
                                    highlightedMessage = null
                                }
                            }
                        }
                    }
                },
                deleteCallback = {
                    showFailedRetryModal = false
                    highlightedMessage?.let { conversation ->
                        conversationsViewModel.delete( context, listOf(conversation)) {
                            highlightedMessage = null
                        }
                    }
                },
            ){
                highlightedMessage = null
            }
        }

        if (customComposable != null) {
            customsConversationsViewModel?.apply {
                setConversationAddress(addresses)
                setConversationThreadId(threadId)
                setConversationSubscriptionId(subscriptionId)
            }
            customComposable()
        }
    }
}

@Preview
@Composable
fun ConversationsMainPreview() {
    val context = LocalContext.current
    val address = Addresses.build(context, "234567890")
    ConversationsMainLayout(
        navController = rememberNavController(),
        threadsViewModel = remember { ThreadsViewModel() },
        conversationsViewModel = remember { ConversationsViewModel() },
        addresses = address,
    )
}

@Preview
@Composable
fun ConversationsMain_Converse_only_preview() {
    val context = LocalContext.current
    val address = Addresses.build(context, "234567890")
    ConversationsMainLayout(
        navController = rememberNavController(),
        threadsViewModel = remember { ThreadsViewModel() },
        conversationsViewModel = remember { ConversationsViewModel() },
        addresses = address,
        imageUri = "".toUri()
    )
}

