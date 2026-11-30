package mx.uanl.fime.voley.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import mx.uanl.fime.voley.data.local.*
import mx.uanl.fime.voley.data.repository.VoleyRepository
import mx.uanl.fime.voley.domain.*
import kotlin.random.Random

// ---------------------------------------------------------------------------
// 1. Live Match ViewModel (Sportsbook Court + Score + Timer + Live Stats)
// ---------------------------------------------------------------------------
class LiveMatchViewModel(
    private val repository: VoleyRepository
) : ViewModel() {

    private val _state = MutableStateFlow(buildInitialDemoLiveState())
    val state: StateFlow<LiveMatchState> = _state.asStateFlow()

    val roster: StateFlow<List<PlayerEntity>> = repository.observePlayers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var timerJob: Job? = null
    private var simJob: Job? = null

    init {
        startTimerLoop()
    }

    private fun buildInitialDemoLiveState(): LiveMatchState {
        val rival = UanlFaculties.findByCode("FACPYA")
        val initialEvents = listOf(
            LivePlayEvent(
                id = 4L,
                setNumber = 2,
                elapsedSeconds = 1450,
                teamSide = TeamSide.FIME,
                actionType = LiveActionType.ACE,
                description = "¡ACE! Saque directo de jugador #10 (FIME)",
                scoreSnapshot = "18 - 16",
                ballTargetX = 0.84f,
                ballTargetY = 0.28f
            ),
            LivePlayEvent(
                id = 3L,
                setNumber = 2,
                elapsedSeconds = 1412,
                teamSide = TeamSide.FIME,
                actionType = LiveActionType.BLOCK,
                description = "Bloqueo en red de jugador #4 (FIME)",
                scoreSnapshot = "17 - 16",
                ballTargetX = 0.62f,
                ballTargetY = 0.54f
            ),
            LivePlayEvent(
                id = 2L,
                setNumber = 2,
                elapsedSeconds = 1368,
                teamSide = TeamSide.OPPONENT,
                actionType = LiveActionType.KILL,
                description = "Remate ganador de FACPYA por zona 4",
                scoreSnapshot = "16 - 16",
                ballTargetX = 0.20f,
                ballTargetY = 0.72f
            ),
            LivePlayEvent(
                id = 1L,
                setNumber = 2,
                elapsedSeconds = 1320,
                teamSide = TeamSide.FIME,
                actionType = LiveActionType.KILL,
                description = "Remate contundente de jugador #12 (FIME)",
                scoreSnapshot = "16 - 15",
                ballTargetX = 0.81f,
                ballTargetY = 0.62f
            )
        )
        return LiveMatchState(
            opponent = rival,
            venue = "Gimnasio FIME (Cita 1 · 17:30)",
            currentSet = 2,
            fimeSets = 1,
            opponentSets = 0,
            fimePoints = 18,
            opponentPoints = 16,
            completedSets = listOf(SetScore(1, 25, 21)),
            possession = TeamSide.FIME,
            fimeRotationIndex = 2,
            opponentRotationIndex = 4,
            elapsedSeconds = 1455,
            isTimerRunning = true,
            isMatchFinished = false,
            fimePossessionTicks = 58,
            opponentPossessionTicks = 42,
            fimeAces = 5,
            opponentAces = 2,
            fimeKills = 22,
            opponentKills = 18,
            fimeBlocks = 7,
            opponentBlocks = 4,
            fimeDigs = 19,
            opponentDigs = 15,
            fimeErrors = 6,
            opponentErrors = 9,
            fimeStreak = 2,
            opponentStreak = 0,
            ballX = 0.84f,
            ballY = 0.28f,
            lastBallOriginX = 0.08f,
            lastBallOriginY = 0.48f,
            tickerMessage = "ACE FIME · ¡SAQUE DIRECTO DE JUGADOR #10!",
            tickerHighlightSide = TeamSide.FIME,
            playByPlay = initialEvents
        )
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _state.update { VolleyballMatchEngine.tickTimer(it) }
            }
        }
    }

    fun toggleTimer() {
        _state.update { cur ->
            if (cur.isMatchFinished) cur else cur.copy(isTimerRunning = !cur.isTimerRunning)
        }
    }

    fun selectOpponent(faculty: UanlFaculty) {
        stopSimulation()
        _state.value = LiveMatchState(
            opponent = faculty,
            venue = faculty.defaultVenue,
            isTimerRunning = true,
            tickerMessage = "NUEVO PARTIDO · OSOS FIME VS ${faculty.code} (${faculty.mascot.uppercase()})"
        )
    }

    fun resetMatch() {
        stopSimulation()
        val cur = _state.value
        _state.value = LiveMatchState(
            opponent = cur.opponent,
            venue = cur.venue,
            isTimerRunning = true,
            tickerMessage = "PARTIDO REINICIADO · SAQUE INICIAL PARA OSOS FIME"
        )
    }

    fun togglePossession() {
        _state.update { VolleyballMatchEngine.togglePossession(it) }
    }

    fun recordAction(side: TeamSide, action: LiveActionType) {
        val starters = roster.value.filter { it.isStarter }
        val playerHint = if (side == TeamSide.FIME && starters.isNotEmpty()) {
            val pick = starters[(System.currentTimeMillis() % starters.size).toInt()]
            "#${pick.jerseyNumber} ${pick.fullName.substringBefore(" ")}"
        } else null

        _state.update { cur ->
            VolleyballMatchEngine.recordAction(
                state = cur.copy(isTimerRunning = if (cur.isMatchFinished) false else true),
                beneficiary = side,
                action = action,
                playerHint = playerHint
            )
        }
    }

    fun toggleAutoSimulation() {
        if (_state.value.isAutoSimulating) {
            stopSimulation()
        } else {
            _state.update { it.copy(isAutoSimulating = true, isTimerRunning = true) }
            simJob?.cancel()
            simJob = viewModelScope.launch {
                val actions = listOf(
                    LiveActionType.KILL,
                    LiveActionType.KILL,
                    LiveActionType.ACE,
                    LiveActionType.BLOCK,
                    LiveActionType.DIG,
                    LiveActionType.OPPONENT_ERROR
                )
                while (_state.value.isAutoSimulating && !_state.value.isMatchFinished) {
                    delay(1800L)
                    val fimeWinsPlay = Random.nextFloat() < 0.56f
                    val side = if (fimeWinsPlay) TeamSide.FIME else TeamSide.OPPONENT
                    val action = actions[Random.nextInt(actions.size)]
                    recordAction(side, action)
                }
            }
        }
    }

    private fun stopSimulation() {
        simJob?.cancel()
        simJob = null
        _state.update { it.copy(isAutoSimulating = false) }
    }

    fun saveMatchToHistory() {
        val snapshot = _state.value
        viewModelScope.launch {
            repository.saveLiveMatch(snapshot)
            _state.update {
                it.copy(savedFeedback = "Partido vs ${snapshot.opponent.code} guardado en la base de datos SQLite")
            }
            delay(3500L)
            _state.update { it.copy(savedFeedback = null) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        simJob?.cancel()
    }
}

// ---------------------------------------------------------------------------
// 2. History & Statistical Reports ViewModel (10 UANL Historical Matches)
// ---------------------------------------------------------------------------
enum class MatchFilter(val label: String) {
    ALL("Todos"),
    WINS("Victorias"),
    LOSSES("Derrotas"),
    OFFICIAL("Jue 19 (17:30/19:30)")
}

class HistoryViewModel(
    private val repository: VoleyRepository
) : ViewModel() {

    private val _filter = MutableStateFlow(MatchFilter.ALL)
    val filter: StateFlow<MatchFilter> = _filter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedMatch = MutableStateFlow<MatchEntity?>(null)
    val selectedMatch: StateFlow<MatchEntity?> = _selectedMatch.asStateFlow()

    val allMatches: StateFlow<List<MatchEntity>> = repository.observeMatches()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val summary: StateFlow<SeasonSummaryStats> = allMatches
        .map { StatsCalculator.summarize(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatsCalculator.summarize(emptyList()))

    val filteredMatches: StateFlow<List<MatchEntity>> = combine(
        allMatches,
        _filter,
        _searchQuery
    ) { matches, currentFilter, query ->
        matches.filter { match ->
            val matchesFilter = when (currentFilter) {
                MatchFilter.ALL -> true
                MatchFilter.WINS -> match.isWin
                MatchFilter.LOSSES -> !match.isWin
                MatchFilter.OFFICIAL -> match.isOfficialSchedule
            }
            val matchesQuery = query.isBlank() ||
                match.opponentCode.contains(query, ignoreCase = true) ||
                match.opponentName.contains(query, ignoreCase = true) ||
                match.opponentMascot.contains(query, ignoreCase = true) ||
                match.venue.contains(query, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val selectedMatchEvents: StateFlow<List<MatchEventEntity>> = _selectedMatch
        .flatMapLatest { match ->
            if (match == null) flowOf(emptyList()) else repository.observeMatchEvents(match.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setFilter(filter: MatchFilter) {
        _filter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectMatch(match: MatchEntity?) {
        _selectedMatch.value = match
    }
}

// ---------------------------------------------------------------------------
// 3. Routines & Exercise Timing ViewModel
// ---------------------------------------------------------------------------
class RoutinesViewModel(
    private val repository: VoleyRepository
) : ViewModel() {

    val routines: StateFlow<List<RoutineWithExercises>> = repository.observeRoutines()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sessions: StateFlow<List<WorkoutSessionEntity>> = repository.observeWorkoutSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeWorkout = MutableStateFlow<ActiveWorkoutState?>(null)
    val activeWorkout: StateFlow<ActiveWorkoutState?> = _activeWorkout.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Todas")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _restOverrideSeconds = MutableStateFlow(15)
    val restOverrideSeconds: StateFlow<Int> = _restOverrideSeconds.asStateFlow()

    private val _workDeltaSeconds = MutableStateFlow(0)
    val workDeltaSeconds: StateFlow<Int> = _workDeltaSeconds.asStateFlow()

    private var workoutTimerJob: Job? = null

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun adjustDefaultRest(delta: Int) {
        _restOverrideSeconds.update { WorkoutTimingEngine.clampRestSeconds(it, delta) }
    }

    fun adjustWorkDelta(delta: Int) {
        _workDeltaSeconds.update { WorkoutTimingEngine.clampWorkDeltaSeconds(it, delta) }
    }

    fun startRoutine(routine: RoutineWithExercises, autoStart: Boolean = true) {
        val initial = WorkoutTimingEngine.startRoutine(
            routine = routine,
            restSeconds = _restOverrideSeconds.value,
            workDeltaSeconds = _workDeltaSeconds.value,
            autoStart = autoStart
        ) ?: return
        _activeWorkout.value = initial
        if (autoStart) startWorkoutTicker()
    }

    fun togglePlayPause() {
        val current = _activeWorkout.value ?: return
        if (current.isCompleted) return
        val nextRunning = !current.isRunning
        _activeWorkout.value = current.copy(isRunning = nextRunning)
        if (nextRunning) startWorkoutTicker() else workoutTimerJob?.cancel()
    }

    fun skipPhase() {
        val cur = _activeWorkout.value ?: return
        applyTransition(WorkoutTimingEngine.advancePhase(cur))
    }

    fun previousExercise() {
        val cur = _activeWorkout.value ?: return
        _activeWorkout.value = WorkoutTimingEngine.previousExercise(cur)
    }

    fun restartActiveRoutine() {
        val cur = _activeWorkout.value ?: return
        startRoutine(cur.routineWithExercises, autoStart = true)
    }

    fun closeActiveRoutine() {
        workoutTimerJob?.cancel()
        _activeWorkout.value = null
    }

    private fun startWorkoutTicker() {
        workoutTimerJob?.cancel()
        workoutTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val cur = _activeWorkout.value ?: break
                if (!cur.isRunning || cur.isCompleted) break
                applyTransition(WorkoutTimingEngine.tickOneSecond(cur))
            }
        }
    }

    private fun applyTransition(result: WorkoutTransitionResult) {
        _activeWorkout.value = result.state
        if (result.justCompletedSession) {
            workoutTimerJob?.cancel()
            val done = result.state
            viewModelScope.launch {
                repository.recordWorkoutSession(
                    routineId = done.routineWithExercises.routine.id,
                    routineTitle = done.routineWithExercises.routine.title,
                    completedDurationSeconds = done.totalElapsedSeconds.coerceAtLeast(30),
                    exercisesCompleted = done.routineWithExercises.orderedExercises.size
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        workoutTimerJob?.cancel()
    }
}

// ---------------------------------------------------------------------------
// 4. Profile & FIME Roster ViewModel
// ---------------------------------------------------------------------------
class ProfileViewModel(
    private val repository: VoleyRepository
) : ViewModel() {

    val profile: StateFlow<UserProfileEntity?> = repository.observeProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val players: StateFlow<List<PlayerEntity>> = repository.observePlayers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sessions: StateFlow<List<WorkoutSessionEntity>> = repository.observeWorkoutSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val matches: StateFlow<List<MatchEntity>> = repository.observeMatches()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun updateProfile(updated: UserProfileEntity) {
        viewModelScope.launch {
            repository.saveProfile(updated)
            showStatus("Perfil actualizado y guardado en SQLite")
        }
    }

    fun addPlayer(
        fullName: String,
        jerseyNumber: Int,
        position: String,
        career: String,
        matricula: String,
        heightCm: Int,
        verticalJumpCm: Int,
        isStarter: Boolean
    ) {
        if (fullName.isBlank()) return
        viewModelScope.launch {
            repository.addPlayer(
                PlayerEntity(
                    fullName = fullName.trim(),
                    jerseyNumber = jerseyNumber,
                    position = position,
                    career = career.trim().ifBlank { "IAS" },
                    matricula = matricula.trim(),
                    heightCm = heightCm,
                    verticalJumpCm = verticalJumpCm,
                    isStarter = isStarter
                )
            )
            showStatus("Jugador #$jerseyNumber agregado a la plantilla FIME")
        }
    }

    fun deletePlayer(player: PlayerEntity) {
        viewModelScope.launch {
            repository.deletePlayer(player)
            showStatus("Jugador #${player.jerseyNumber} eliminado del roster")
        }
    }

    private fun showStatus(msg: String) {
        viewModelScope.launch {
            _statusMessage.value = msg
            delay(3000L)
            _statusMessage.value = null
        }
    }
}

// ---------------------------------------------------------------------------
// Factory
// ---------------------------------------------------------------------------
class VoleyViewModelFactory(private val repository: VoleyRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(LiveMatchViewModel::class.java) -> LiveMatchViewModel(repository) as T
        modelClass.isAssignableFrom(HistoryViewModel::class.java) -> HistoryViewModel(repository) as T
        modelClass.isAssignableFrom(RoutinesViewModel::class.java) -> RoutinesViewModel(repository) as T
        modelClass.isAssignableFrom(ProfileViewModel::class.java) -> ProfileViewModel(repository) as T
        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
