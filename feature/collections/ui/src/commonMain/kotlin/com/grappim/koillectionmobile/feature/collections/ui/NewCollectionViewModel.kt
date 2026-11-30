package com.grappim.koillectionmobile.feature.collections.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grappim.kit.logger.logcat
import com.grappim.kit.uikit.NativeText
import com.grappim.koillectionmobile.core.domain.mayHaveCreated
import com.grappim.koillectionmobile.core.domain.newestIdNamed
import com.grappim.koillectionmobile.core.form.FormPhoto
import com.grappim.koillectionmobile.core.form.FormSaveStatus
import com.grappim.koillectionmobile.core.form.toSaveMessage
import com.grappim.koillectionmobile.core.photos.JPEG_MIME_TYPE
import com.grappim.koillectionmobile.core.photos.PhotoFiles
import com.grappim.koillectionmobile.core.photos.next
import com.grappim.koillectionmobile.feature.collections.domain.CollectionListChanges
import com.grappim.koillectionmobile.feature.collections.domain.CollectionsRepository
import com.grappim.koillectionmobile.strings.RString
import com.grappim.koillectionmobile.strings.generated.resources.collection_form_save_error_photo
import com.grappim.koillectionmobile.strings.generated.resources.collection_form_save_unfinished
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel

/**
 * The new-collection form: a title and an optional image (plan §5 decision 9). The save creates
 * the collection, as a child of [parentId] or at the top level when it is null, then uploads the
 * image. The server picks the color.
 *
 * The title and the photo are kept in [savedStateHandle], so they survive process death. Once
 * the collection exists, its id is kept there too, so a retry after a process death uploads the
 * image to it and never creates a second collection.
 *
 * A create whose answer was lost may have made the collection anyway (M14.18). The next try then
 * looks for the newest collection with the same title next to it. If there is one, the form asks
 * whether to use it or to make a new one ([NewCollectionUiState.lostCreateName]).
 *
 * The photo is a cache file ([PhotoFiles]). It is deleted when it is removed or replaced, after a
 * successful save, and when the form leaves the back stack ([onCleared]).
 *
 * [parentId] arrives through `parametersOf` at the call site, as in `CollectionViewModel`.
 */
@KoinViewModel
class NewCollectionViewModel(
    @InjectedParam private val parentId: String?,
    private val collectionsRepository: CollectionsRepository,
    private val photoFiles: PhotoFiles,
    private val collectionListChanges: CollectionListChanges,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val draft: NewCollectionDraft =
        savedStateHandle.get<String>(DRAFT_KEY)?.let { json.decodeFromString<NewCollectionDraft>(it) }
            ?: NewCollectionDraft()

    private var record: NewCollectionRecord =
        savedStateHandle.get<String>(SAVE_KEY)?.let { json.decodeFromString<NewCollectionRecord>(it) }
            ?: NewCollectionRecord()

    /** The image bytes of the last save attempt, so a retry does not prepare the photo again. */
    private var pendingImage: ByteArray? = null

    /** The collection that the open `LostCreateDialog` question is about. */
    private var lostCreateId: String? = null

    private val _uiState = MutableStateFlow(
        NewCollectionUiState(
            title = draft.title,
            photo = draft.photo,
            savedCollectionId = record.savedCollectionId,
            save = if (record.createdId != null && record.savedCollectionId == null) {
                FormSaveStatus.Failed(
                    NativeText.Resource(RString.collection_form_save_unfinished),
                    isPartial = true
                )
            } else {
                null
            },
            onTitleChange = ::changeTitle,
            onPhotosAdd = ::addPhotos,
            onPhotoRotate = ::rotatePhoto,
            onPhotoRemove = ::removePhoto,
            onSave = ::save,
            onRetrySave = ::retrySave,
            onEditForm = ::editForm,
            onUseLostCreate = ::useLostCreate,
            onCreateNew = ::createNew,
            onLostCreateDismiss = ::dismissLostCreate
        )
    )
    val uiState: StateFlow<NewCollectionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState
                .map { NewCollectionDraft(it.title, it.photo) }
                .distinctUntilChanged()
                .collect { savedStateHandle[DRAFT_KEY] = json.encodeToString(it) }
        }
    }

    private fun changeTitle(title: String) {
        _uiState.update { it.copy(title = title) }
    }

    /**
     * The first of [uris] becomes the image and replaces the one before, which is deleted. The
     * other [uris] are not used: the picker can return more than one.
     */
    private fun addPhotos(uris: List<String>) {
        val uri = uris.firstOrNull() ?: return
        val old = _uiState.value.photo
        _uiState.update { it.copy(photo = FormPhoto(uri)) }
        photoFiles.delete(listOfNotNull(old?.uri) + uris.drop(1))
    }

    private fun rotatePhoto() {
        _uiState.update { s -> s.copy(photo = s.photo?.let { it.copy(rotation = it.rotation.next()) }) }
    }

    private fun removePhoto() {
        val old = _uiState.value.photo ?: return
        _uiState.update { it.copy(photo = null) }
        photoFiles.delete(listOf(old.uri))
    }

    private fun save() {
        val state = _uiState.value
        if (!state.canSave || state.save != null) return
        pendingImage = null
        runSave()
    }

    private fun retrySave() {
        if (_uiState.value.save !is FormSaveStatus.Failed) return
        runSave()
    }

    /** Only when nothing exists on the server yet: the form can still change. */
    private fun editForm() {
        val status = _uiState.value.save
        if (status !is FormSaveStatus.Failed || status.isPartial) return
        _uiState.update { it.copy(save = null) }
    }

    private fun runSave() {
        val form = _uiState.value
        val photo = form.photo
        val total = if (photo == null) 1 else 2
        _uiState.update {
            it.copy(
                save = if (photo != null &&
                    pendingImage == null
                ) {
                    FormSaveStatus.Preparing
                } else {
                    sending(total)
                }
            )
        }
        viewModelScope.launch {
            val image = if (photo == null) {
                null
            } else {
                pendingImage ?: try {
                    photoFiles.prepare(photo.uri, photo.rotation)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // Any failure to read or encode the photo; the platform part names none in particular.
                    logcat(tag = TAG) { "Preparing the photo failed: $e" }
                    fail(NativeText.Resource(RString.collection_form_save_error_photo))
                    return@launch
                }
            }
            pendingImage = image

            val id = record.createdId ?: run {
                _uiState.update { it.copy(save = sending(total)) }
                createCollection(form.title.trim()) ?: return@launch
            }

            if (image != null) {
                _uiState.update { it.copy(save = FormSaveStatus.Sending(done = 1, total = total)) }
                collectionsRepository.uploadCollectionImage(id, image, IMAGE_FILE_NAME, JPEG_MIME_TYPE)
                    .onFailure {
                        fail(it.toSaveMessage(uploadFailed = true))
                        return@launch
                    }
            }

            keepRecord(NewCollectionRecord(createdId = id, savedCollectionId = id))
            photoFiles.delete(listOfNotNull(photo?.uri))
            collectionListChanges.notifyChanged(parentId)
            _uiState.update { it.copy(savedCollectionId = id) }
        }
    }

    /**
     * Creates the collection and returns its id, or null when the save stopped. After a create
     * whose answer was lost, a collection with [title] next to it stops the save with a question.
     */
    private suspend fun createCollection(title: String): String? {
        if (record.createUnknown) {
            val siblings = if (parentId == null) {
                collectionsRepository.getCollections().map { all -> all.filter { it.parentId == null } }
            } else {
                collectionsRepository.getChildren(parentId)
            }
            val foundId = siblings
                .getOrElse {
                    fail(it.toSaveMessage(uploadFailed = false))
                    return null
                }
                .newestIdNamed(title, nameOf = { it.title }, idOf = { it.id })
            if (foundId != null) {
                lostCreateId = foundId
                fail(NativeText.Resource(RString.collection_form_save_unfinished))
                _uiState.update { it.copy(lostCreateName = title) }
                return null
            }
        }
        keepRecord(record.copy(createUnknown = true))
        val created = collectionsRepository.createCollection(title, parentId).getOrElse {
            keepRecord(record.copy(createUnknown = it.mayHaveCreated()))
            fail(it.toSaveMessage(uploadFailed = false))
            return null
        }
        keepRecord(NewCollectionRecord(createdId = created.id))
        return created.id
    }

    /** The collection of the question is the one the lost create made: the save goes on with it. */
    private fun useLostCreate() {
        val id = lostCreateId ?: return
        lostCreateId = null
        keepRecord(record.copy(createdId = id, createUnknown = false))
        _uiState.update { it.copy(lostCreateName = null) }
        runSave()
    }

    /** The collection of the question is another one: the save makes a new collection. */
    private fun createNew() {
        if (lostCreateId == null) return
        lostCreateId = null
        keepRecord(record.copy(createUnknown = false))
        _uiState.update { it.copy(lostCreateName = null) }
        runSave()
    }

    /** No answer: the failed save stays, and the next try asks again. */
    private fun dismissLostCreate() {
        lostCreateId = null
        _uiState.update { it.copy(lostCreateName = null) }
    }

    private fun sending(total: Int): FormSaveStatus = if (record.createdId == null) {
        FormSaveStatus.Sending(done = 0, total = total)
    } else {
        FormSaveStatus.Sending(done = 1, total = total)
    }

    private fun fail(message: NativeText) {
        _uiState.update {
            it.copy(save = FormSaveStatus.Failed(message, isPartial = record.createdId != null))
        }
    }

    private fun keepRecord(newRecord: NewCollectionRecord) {
        record = newRecord
        savedStateHandle[SAVE_KEY] = json.encodeToString(newRecord)
    }

    override fun onCleared() {
        photoFiles.delete(listOfNotNull(_uiState.value.photo?.uri))
    }
}

/** What [NewCollectionViewModel] keeps of the form across process death. */
@Serializable
private data class NewCollectionDraft(val title: String = "", val photo: FormPhoto? = null)

/**
 * What [NewCollectionViewModel] keeps of a save across process death: [createdId] once the
 * collection exists, and [savedCollectionId] once the save is done. [createUnknown]: a create was
 * sent and no answer said whether it made the collection.
 */
@Serializable
private data class NewCollectionRecord(
    val createdId: String? = null,
    val savedCollectionId: String? = null,
    val createUnknown: Boolean = false
)

private const val DRAFT_KEY = "new_collection_draft"
private const val SAVE_KEY = "new_collection_save"
private const val IMAGE_FILE_NAME = "collection.jpg"
private const val TAG = "NewCollectionViewModel"

private val json = Json { ignoreUnknownKeys = true }
