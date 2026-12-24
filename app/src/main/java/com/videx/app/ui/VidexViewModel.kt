package com.videx.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.videx.app.VidexApplication
import com.videx.app.data.local.SceneClipEntity
import com.videx.app.data.local.VideoProjectEntity
import com.videx.app.data.model.AccountState
import com.videx.app.data.model.AspectRatioOption
import com.videx.app.data.model.GenerationStage
import com.videx.app.data.model.ProjectStatus
import com.videx.app.data.model.ResolutionOption
import com.videx.app.data.remote.VidexApiClient
import com.videx.app.data.repository.PhoneSaveResult
import com.videx.app.data.repository.SmsScanResult
import com.videx.app.util.MediaStorageHelper
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class VidexTab(val labelAr: String) {
    CREATE("الاستوديو"),
    LIBRARY("مشاريعي"),
    SETTINGS("البريميوم")
}

data class StudioFormState(
    val prompt: String = "",
    val selectedDurationSec: Int = 20,
    val selectedAspectRatio: AspectRatioOption = AspectRatioOption.PORTRAIT,
    val selectedResolution: ResolutionOption = ResolutionOption.HD_720P,
    val enableBackgroundMusic: Boolean = false,
    val enableVoiceover: Boolean = false,
    val enableSmoothTransitions: Boolean = true,
    val phoneError: String? = null
)

class VidexViewModel(application: Application) : AndroidViewModel(application) {
    private val container = (application as VidexApplication).container
    private val accountRepo = container.accountRepository
    private val projectRepo = container.projectRepository
    private val scheduler = container.workScheduler

    val isMockMode: Boolean = VidexApiClient.isMockMode

    val accountState: StateFlow<AccountState> = accountRepo.accountState

    val projects: StateFlow<List<VideoProjectEntity>> = projectRepo.allProjects
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _currentTab = MutableStateFlow(VidexTab.CREATE)
    val currentTab: StateFlow<VidexTab> = _currentTab.asStateFlow()

    private val _activeGenerationProjectId = MutableStateFlow<String?>(null)
    val activeGenerationProjectId: StateFlow<String?> = _activeGenerationProjectId.asStateFlow()

    private val _selectedPlayerProjectId = MutableStateFlow<String?>(null)
    val selectedPlayerProjectId: StateFlow<String?> = _selectedPlayerProjectId.asStateFlow()

    private val _showAboutDialog = MutableStateFlow(false)
    val showAboutDialog: StateFlow<Boolean> = _showAboutDialog.asStateFlow()

    private val _formState = MutableStateFlow(StudioFormState())
    val formState: StateFlow<StudioFormState> = _formState.asStateFlow()

    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()

    fun observeProject(projectId: String): StateFlow<VideoProjectEntity?> {
        return projectRepo.observeProject(projectId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )
    }

    fun observeScenes(projectId: String): StateFlow<List<SceneClipEntity>> {
        return projectRepo.observeScenes(projectId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    fun selectTab(tab: VidexTab) {
        _activeGenerationProjectId.value = null
        _selectedPlayerProjectId.value = null
        _currentTab.value = tab
    }

    fun openAboutDialog(open: Boolean) {
        _showAboutDialog.value = open
    }

    fun openGenerationStatus(projectId: String) {
        _selectedPlayerProjectId.value = null
        _activeGenerationProjectId.value = projectId
    }

    fun closeGenerationStatus() {
        _activeGenerationProjectId.value = null
        _currentTab.value = VidexTab.LIBRARY
    }

    fun openPlayer(projectId: String) {
        _activeGenerationProjectId.value = null
        _selectedPlayerProjectId.value = projectId
    }

    fun closePlayer() {
        _selectedPlayerProjectId.value = null
    }

    fun updatePrompt(value: String) {
        _formState.update { it.copy(prompt = value) }
    }

    fun selectDuration(seconds: Int) {
        val isPremium = accountState.value.isPremium
        if (seconds > 30 && !isPremium) {
            emitMessage("مدد 60ث–120ث متاحة في باقة بريميوم — يتم التفعيل تلقائياً برسالة المطور")
            return
        }
        _formState.update { it.copy(selectedDurationSec = seconds) }
    }

    fun selectAspectRatio(ratio: AspectRatioOption) {
        _formState.update { it.copy(selectedAspectRatio = ratio) }
    }

    fun selectResolution(resolution: ResolutionOption) {
        val isPremium = accountState.value.isPremium
        if (resolution.isPremiumOnly && !isPremium) {
            emitMessage("دقة 1080p العالية متاحة لمشتركي بريميوم")
            return
        }
        _formState.update { it.copy(selectedResolution = resolution) }
    }

    fun toggleMusic(enabled: Boolean) {
        if (!accountState.value.isPremium) {
            emitMessage("الموسيقى الخلفية ميزة بريميوم")
            return
        }
        _formState.update { it.copy(enableBackgroundMusic = enabled) }
    }

    fun toggleVoiceover(enabled: Boolean) {
        if (!accountState.value.isPremium) {
            emitMessage("التعليق الصوتي ميزة بريميوم")
            return
        }
        _formState.update { it.copy(enableVoiceover = enabled) }
    }

    fun toggleSmoothTransitions(enabled: Boolean) {
        if (!accountState.value.isPremium) {
            emitMessage("الانتقالات السلسة ميزة بريميوم")
            return
        }
        _formState.update { it.copy(enableSmoothTransitions = enabled) }
    }

    fun clearPhoneError() {
        _formState.update { it.copy(phoneError = null) }
    }

    fun savePhoneAndLogin(rawPhone: String) {
        viewModelScope.launch {
            when (val res = accountRepo.savePhoneNumber(rawPhone)) {
                is PhoneSaveResult.InvalidPhone -> {
                    _formState.update {
                        it.copy(phoneError = "يرجى إدخال رقم يمني صحيح يبدأ بـ 7 ومكون من 9 أرقام")
                    }
                }
                is PhoneSaveResult.Success -> {
                    _formState.update { it.copy(phoneError = null) }
                    emitMessage("تم ربط حسابك بالرقم ${res.phoneE164}")
                    // Automatically scan inbox for prior developer activation SMS after reinstall
                    val scanResult = accountRepo.scanInboxForDeveloperActivation(force = false)
                    if (scanResult == SmsScanResult.Activated) {
                        emitMessage("تمت استعادة اشتراك البريميوم تلقائياً!")
                    }
                }
            }
        }
    }

    fun scanSmsManuallyForRecovery() {
        viewModelScope.launch {
            when (accountRepo.scanInboxForDeveloperActivation(force = true)) {
                SmsScanResult.Activated -> emitMessage("تم تفعيل بريميوم تلقائياً من رسالة المطور!")
                SmsScanResult.AlreadyPremium -> emitMessage("حسابك مفعّل بالفعل على باقة بريميوم")
                SmsScanResult.PermissionMissing -> emitMessage("يرجى منح إذن قراءة الرسائل أولاً")
                SmsScanResult.NotFound -> emitMessage("لم يتم العثور على رسالة تفعيل صالحة من المطور")
            }
        }
    }

    fun startVideoGeneration() {
        val state = _formState.value
        val prompt = state.prompt.trim()
        if (prompt.length < 5) {
            emitMessage("اكتب وصفاً أو فكرة للقصة أولاً")
            return
        }

        val isPremium = accountState.value.isPremium
        val finalDuration = if (!isPremium && state.selectedDurationSec > 30) 30 else state.selectedDurationSec
        val finalResolution = if (!isPremium) ResolutionOption.HD_720P else state.selectedResolution
        val projectId = "vdx_${UUID.randomUUID().toString().take(12)}"
        val title = prompt.take(36).trim() + if (prompt.length > 36) "…" else ""

        val entity = VideoProjectEntity(
            id = projectId,
            title = title,
            prompt = prompt,
            durationSec = finalDuration,
            totalScenes = finalDuration / 10,
            completedScenes = 0,
            resolution = finalResolution.code,
            aspectRatio = state.selectedAspectRatio.code,
            hasWatermark = !isPremium,
            isPremiumProject = isPremium,
            enableBackgroundMusic = isPremium && state.enableBackgroundMusic,
            enableVoiceover = isPremium && state.enableVoiceover,
            enableSmoothTransitions = isPremium && state.enableSmoothTransitions,
            status = ProjectStatus.QUEUED.name,
            progressPercent = 4,
            stageMessage = GenerationStage.ANALYZING.labelAr
        )

        viewModelScope.launch {
            projectRepo.createProject(entity)
            val workId = scheduler.enqueueFullGeneration(projectId = projectId, isPriority = isPremium)
            projectRepo.createProject(entity.copy(workChainId = workId))
            _activeGenerationProjectId.value = projectId
            _formState.update { it.copy(prompt = "") }
        }
    }

    fun resumeProject(project: VideoProjectEntity) {
        viewModelScope.launch {
            val isPremium = accountState.value.isPremium
            projectRepo.updateProgress(
                project.id,
                ProjectStatus.QUEUED.name,
                project.progressPercent.coerceAtLeast(5),
                GenerationStage.ANALYZING.labelAr
            )
            scheduler.enqueueFullGeneration(project.id, isPriority = isPremium)
            _activeGenerationProjectId.value = project.id
        }
    }

    fun regenerateSingleScene(projectId: String, sceneIndex: Int) {
        if (!accountState.value.isPremium) {
            emitMessage("إعادة توليد مشهد واحد متاحة في باقة بريميوم فقط")
            return
        }
        viewModelScope.launch {
            projectRepo.updateProgress(
                projectId,
                ProjectStatus.GENERATING.name,
                30,
                GenerationStage.GENERATING.labelAr
            )
            scheduler.enqueueRegenerateSingleScene(
                projectId = projectId,
                sceneIndex = sceneIndex,
                isPriority = true
            )
            _activeGenerationProjectId.value = projectId
            _selectedPlayerProjectId.value = null
            emitMessage("جارٍ إعادة توليد المشهد ${sceneIndex + 1} فقط دون إعادة الفيديو كاملاً")
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            if (_selectedPlayerProjectId.value == projectId) _selectedPlayerProjectId.value = null
            if (_activeGenerationProjectId.value == projectId) _activeGenerationProjectId.value = null
            projectRepo.deleteProject(projectId)
            emitMessage("تم حذف المشروع")
        }
    }

    fun saveVideoToGallery(project: VideoProjectEntity) {
        viewModelScope.launch {
            val result = MediaStorageHelper.saveVideoToGallery(
                context = getApplication(),
                sourcePath = project.outputVideoPath,
                displayTitle = project.title
            )
            result.onSuccess {
                emitMessage("تم حفظ الفيديو في الاستوديو بنجاح")
            }.onFailure { err ->
                emitMessage(err.localizedMessage ?: "تعذّر حفظ الفيديو")
            }
        }
    }

    fun shareVideo(project: VideoProjectEntity) {
        val ok = MediaStorageHelper.shareVideo(
            context = getApplication(),
            videoPath = project.outputVideoPath,
            title = project.title
        )
        if (!ok) {
            emitMessage("ملف الفيديو غير متاح للمشاركة حالياً")
        }
    }

    fun logoutPhone() {
        accountRepo.logoutPhone()
        _activeGenerationProjectId.value = null
        _selectedPlayerProjectId.value = null
    }

    private fun emitMessage(msg: String) {
        viewModelScope.launch { _events.emit(msg) }
    }
}
