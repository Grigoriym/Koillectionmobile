package com.grappim.koillectionmobile.feature.items.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.grappim.kit.uikit.NativeText
import com.grappim.kit.uikit.asString
import com.grappim.kit.uikit.widgets.topbar.LocalTopBarConfig
import com.grappim.kit.uikit.widgets.topbar.NavigationIconConfig
import com.grappim.kit.uikit.widgets.topbar.TopBarActionTextButton
import com.grappim.kit.uikit.widgets.topbar.TopBarConfig
import com.grappim.koillectionmobile.core.photos.PhotoPreview
import com.grappim.koillectionmobile.core.photos.rememberPhotoSources
import com.grappim.koillectionmobile.core.ui.LostCreateDialog
import com.grappim.koillectionmobile.strings.RString
import com.grappim.koillectionmobile.strings.generated.resources.add_item_add_field
import com.grappim.koillectionmobile.strings.generated.resources.add_item_apply_template
import com.grappim.koillectionmobile.strings.generated.resources.add_item_discard_text
import com.grappim.koillectionmobile.strings.generated.resources.add_item_discard_title
import com.grappim.koillectionmobile.strings.generated.resources.add_item_main_image
import com.grappim.koillectionmobile.strings.generated.resources.add_item_make_main
import com.grappim.koillectionmobile.strings.generated.resources.add_item_name_label
import com.grappim.koillectionmobile.strings.generated.resources.add_item_photo_label
import com.grappim.koillectionmobile.strings.generated.resources.add_item_pick_photos
import com.grappim.koillectionmobile.strings.generated.resources.add_item_remove_photo
import com.grappim.koillectionmobile.strings.generated.resources.add_item_retry
import com.grappim.koillectionmobile.strings.generated.resources.add_item_rotate_photo
import com.grappim.koillectionmobile.strings.generated.resources.add_item_save
import com.grappim.koillectionmobile.strings.generated.resources.add_item_save_partial
import com.grappim.koillectionmobile.strings.generated.resources.add_item_section_photos
import com.grappim.koillectionmobile.strings.generated.resources.add_item_take_photo
import com.grappim.koillectionmobile.strings.generated.resources.add_item_title
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** [onOpenItem] gets the new item's id once the save is done, to open it. */
@Composable
fun AddItemScreen(
    collectionId: String,
    onBack: () -> Unit,
    onOpenItem: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AddItemViewModel = koinViewModel { parametersOf(collectionId) }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnSaved by rememberUpdatedState(onOpenItem)
    LaunchedEffect(uiState.savedItemId) {
        uiState.savedItemId?.let { currentOnSaved(it) }
    }
    AddItemContent(uiState = uiState, onBack = onBack, modifier = modifier)
}

@Composable
private fun AddItemContent(uiState: AddItemUiState, onBack: () -> Unit, modifier: Modifier = Modifier) {
    // One back tap must not lose a filled form (M3.7): the arrow and the system back ask first.
    var isDiscardShown by rememberSaveable { mutableStateOf(false) }
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = uiState.hasInput,
        onBackCompleted = { isDiscardShown = true }
    )
    LostCreateDialog(
        name = uiState.lostCreateName,
        onUse = uiState.onUseLostCreate,
        onCreateNew = uiState.onCreateNew,
        onDismiss = uiState.onLostCreateDismiss
    )
    uiState.templatePicker?.let { picker ->
        TemplatePickerDialog(
            picker = picker,
            onPick = uiState.onTemplatePick,
            onRetry = uiState.onRetryTemplates,
            onDismiss = uiState.onCloseTemplates
        )
    }
    if (isDiscardShown) {
        DiscardDialog(
            title = RString.add_item_discard_title,
            text = RString.add_item_discard_text,
            onDiscard = {
                isDiscardShown = false
                onBack()
            },
            onDismiss = { isDiscardShown = false }
        )
    }
    val topBarController = LocalTopBarConfig.current
    val currentOnBack by rememberUpdatedState(onBack)
    val currentOnSave by rememberUpdatedState(uiState.onSave)
    val hasInput = uiState.hasInput
    val isSaveShown = uiState.save == null
    val canSave = uiState.canSave
    LaunchedEffect(hasInput, isSaveShown, canSave) {
        topBarController.update(
            TopBarConfig(
                title = NativeText.Resource(RString.add_item_title),
                navigationIcon = NavigationIconConfig.Back(
                    onBackClick = { if (hasInput) isDiscardShown = true else currentOnBack() }
                ),
                actions = if (isSaveShown) {
                    persistentListOf(
                        TopBarActionTextButton(
                            text = NativeText.Resource(RString.add_item_save),
                            enabled = canSave,
                            onClick = { currentOnSave() }
                        )
                    )
                } else {
                    persistentListOf()
                }
            )
        )
    }
    Scaffold(modifier = modifier.fillMaxSize()) { padding ->
        val save = uiState.save
        if (save != null) {
            SaveView(
                status = save,
                partialText = RString.add_item_save_partial,
                onRetry = uiState.onRetrySave,
                onEditForm = uiState.onEditForm,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
            return@Scaffold
        }
        val duplicates = uiState.duplicateLabels
        val photoSources = rememberPhotoSources(onPhotos = uiState.onPhotosAdd)
        // The slot a photo source was started for. Saved: the camera often pushes the process out.
        var slotTarget by rememberSaveable { mutableStateOf(NO_SLOT) }
        val slotSources = rememberPhotoSources(onPhotos = { uris ->
            uiState.onSlotPhotos(slotTarget, uris)
            slotTarget = NO_SLOT
        })
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(PADDING)
        ) {
            item(key = "name") {
                OutlinedTextField(
                    value = uiState.name,
                    onValueChange = uiState.onNameChange,
                    label = { Text(stringResource(RString.add_item_name_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = PADDING)
                        .padding(top = PADDING)
                )
            }
            item(key = "photos-title") {
                Text(
                    text = stringResource(RString.add_item_section_photos),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = PADDING)
                )
            }
            itemsIndexed(uiState.photos, key = { _, photo -> "photo-${photo.id}" }) { index, photo ->
                PhotoRowEditor(
                    photo = photo,
                    isMain = index == 0,
                    labelError = labelError(photo.label, duplicates),
                    uiState = uiState,
                    modifier = Modifier.padding(horizontal = PADDING)
                )
            }
            items(uiState.imageSlots, key = { "slot-${it.id}" }) { slot ->
                ImageSlotEditor(
                    slot = slot,
                    labelError = if (slot.uri != null) labelError(slot.label, duplicates) else null,
                    uiState = uiState,
                    sources = slotSources,
                    onSourceUse = { slotTarget = it },
                    previewSize = PREVIEW_SIZE,
                    modifier = Modifier.padding(horizontal = PADDING)
                )
            }
            if (photoSources != null) {
                item(key = "add-photo") {
                    Row(
                        modifier = Modifier.padding(horizontal = PADDING),
                        horizontalArrangement = Arrangement.spacedBy(TAG_SPACING)
                    ) {
                        OutlinedButton(onClick = photoSources.takePhoto) {
                            Text(stringResource(RString.add_item_take_photo))
                        }
                        OutlinedButton(onClick = photoSources.pickPhotos) {
                            Text(stringResource(RString.add_item_pick_photos))
                        }
                    }
                }
            }
            items(uiState.fields, key = { "field-${it.id}" }) { row ->
                FieldRowEditor(
                    label = row.label,
                    value = row.value,
                    type = row.type,
                    choiceListId = row.choiceListId,
                    labelError = labelError(row.label, duplicates),
                    canChangeType = true,
                    choiceLists = uiState.choiceLists,
                    actions = FieldRowActions(
                        onLabelChange = { uiState.onLabelChange(row.id, it) },
                        onValueChange = { uiState.onValueChange(row.id, it) },
                        onTypeChange = { uiState.onTypeChange(row.id, it) },
                        onChoiceListChange = { uiState.onChoiceListChange(row.id, it) },
                        onCheckedChange = { uiState.onCheckedChange(row.id, it) },
                        onChoiceToggle = { uiState.onChoiceToggle(row.id, it) },
                        onRetryChoiceLists = uiState.onRetryChoiceLists,
                        onRemove = { uiState.onRemoveField(row.id) }
                    ),
                    modifier = Modifier.padding(horizontal = PADDING)
                )
            }
            item(key = "add-field") {
                Row(
                    modifier = Modifier.padding(horizontal = PADDING),
                    horizontalArrangement = Arrangement.spacedBy(TAG_SPACING)
                ) {
                    OutlinedButton(onClick = uiState.onAddField) {
                        Icon(imageVector = Icons.Filled.Add, contentDescription = null)
                        Text(stringResource(RString.add_item_add_field))
                    }
                    OutlinedButton(onClick = uiState.onOpenTemplates) {
                        Text(stringResource(RString.add_item_apply_template))
                    }
                }
            }
            if (!uiState.defaultTemplateError.isEmpty()) {
                item(key = "default-template-error") {
                    Row(
                        modifier = Modifier.padding(horizontal = PADDING),
                        horizontalArrangement = Arrangement.spacedBy(TAG_SPACING),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.defaultTemplateError.asString(),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = uiState.onRetryDefaultTemplate) {
                            Text(stringResource(RString.add_item_retry))
                        }
                    }
                }
            }
            if (uiState.skippedTemplateFields.isNotEmpty()) {
                item(key = "skipped") {
                    SkippedFieldsNote(
                        skipped = uiState.skippedTemplateFields,
                        onDismiss = uiState.onSkippedDismiss,
                        modifier = Modifier.padding(horizontal = PADDING)
                    )
                }
            }
            item(key = "tags") {
                TagPicker(
                    tagGroups = uiState.tagGroups,
                    selectedTagIds = uiState.selectedTagIds,
                    newTagLabels = uiState.newTagLabels,
                    isLoading = uiState.isLoadingTags,
                    error = uiState.tagsError,
                    onTagToggle = uiState.onTagToggle,
                    onNewTag = uiState.onNewTag,
                    onNewTagRemove = uiState.onNewTagRemove,
                    onRetry = uiState.onRetryTags,
                    modifier = Modifier
                        .padding(horizontal = PADDING)
                        .padding(bottom = PADDING)
                )
            }
        }
    }
}

/**
 * One photo: the preview, then the main-image title or the image field's label, and the photo's
 * buttons. Only an image field has a "make main" button.
 */
@Composable
private fun PhotoRowEditor(
    photo: PhotoRow,
    isMain: Boolean,
    labelError: StringResource?,
    uiState: AddItemUiState,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(TAG_SPACING)
    ) {
        PhotoPreview(uri = photo.uri, rotation = photo.rotation, modifier = Modifier.size(PREVIEW_SIZE))
        Column(modifier = Modifier.weight(1f)) {
            if (isMain) {
                Text(text = stringResource(RString.add_item_main_image), style = MaterialTheme.typography.labelLarge)
            } else {
                OutlinedTextField(
                    value = photo.label,
                    onValueChange = { uiState.onPhotoLabelChange(photo.id, it) },
                    label = { Text(stringResource(RString.add_item_photo_label)) },
                    singleLine = true,
                    isError = labelError != null,
                    supportingText = labelError?.let { { Text(stringResource(it)) } },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Row {
                IconButton(onClick = { uiState.onPhotoRotate(photo.id) }) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(RString.add_item_rotate_photo)
                    )
                }
                if (!isMain) {
                    IconButton(onClick = { uiState.onPhotoMakeMain(photo.id) }) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = stringResource(RString.add_item_make_main)
                        )
                    }
                }
                IconButton(onClick = { uiState.onPhotoRemove(photo.id) }) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(RString.add_item_remove_photo)
                    )
                }
            }
        }
    }
}

private val PADDING = 16.dp
private val TAG_SPACING = 8.dp
private val PREVIEW_SIZE = 120.dp

/** No slot waits for a photo. Form ids start at 0. */
private const val NO_SLOT = -1
