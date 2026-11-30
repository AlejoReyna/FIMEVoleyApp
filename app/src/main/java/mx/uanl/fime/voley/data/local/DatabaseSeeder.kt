package mx.uanl.fime.voley.data.local

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DatabaseSeeder {

    suspend fun seedIfEmpty(db: FimeVoleyDatabase) = withContext(Dispatchers.IO) {
        val matchDao = db.matchDao()
        val playerDao = db.playerDao()
        val workoutDao = db.workoutDao()
        val profileDao = db.userProfileDao()

        if (matchDao.countMatches() == 0) {
            seedMatchesAndEvents(matchDao)
        }
        if (playerDao.countPlayers() == 0) {
            playerDao.insertPlayers(initialPlayers())
        }
        if (workoutDao.countRoutines() == 0) {
            seedRoutines(workoutDao)
        }
        if (profileDao.countProfiles() == 0) {
            profileDao.upsertProfile(
                UserProfileEntity(
                    id = 1,
                    fullName = "Jugador #7",
                    matricula = "DEMO-07",
                    career = "IAS · Ing. Administrador de Sistemas",
                    role = "Capitán / Analista Táctico",
                    position = "Colocador",
                    jerseyNumber = 7,
                    heightCm = 183,
                    verticalReachCm = 318,
                    bio = "Selectivo Varonil Osos FIME — Torneo Intrauniversitario UANL 2026. Enfoque en lectura de bloqueo, saque flotado táctico y análisis de posesión.",
                    preferredRestSeconds = 15
                )
            )
        }
    }

    private suspend fun seedMatchesAndEvents(matchDao: MatchDao) {
        val baseTs = 1795130000000L
        val matches = listOf(
            // 1. Jueves 19 Nov 17:30 hrs (Cita 1 oficial)
            MatchEntity(
                opponentCode = "FACPYA",
                opponentName = "Fac. de Contaduría Pública y Administración",
                opponentMascot = "Elefantes",
                opponentColorHex = 0xFFE53935,
                matchDate = "Jue 19 Nov 2026",
                matchTime = "17:30 hrs",
                venue = "Gimnasio FIME (Cita 1)",
                tournamentPhase = "Jornada Oficial · Semifinal Grupo A",
                fimeSets = 3,
                opponentSets = 1,
                setScores = "25-21, 22-25, 25-19, 25-18",
                durationSeconds = 5640,
                fimePossessionPct = 58,
                opponentPossessionPct = 42,
                fimeAces = 9,
                opponentAces = 4,
                fimeKills = 54,
                opponentKills = 44,
                fimeBlocks = 14,
                opponentBlocks = 8,
                fimeDigs = 46,
                opponentDigs = 39,
                fimeErrors = 13,
                opponentErrors = 20,
                fimeAttackEffPct = 47,
                opponentAttackEffPct = 33,
                mvpName = "Jugador #10 (21 pts, 4 aces)",
                isOfficialSchedule = true,
                notes = "Partido principal del jueves 19 (17:30 hrs). Excelente dominio de posesión en sets 3 y 4 con doble bloqueo por zona 4.",
                createdAtMillis = baseTs
            ),
            // 2. Jueves 19 Nov 19:30 hrs (Cita 2 oficial)
            MatchEntity(
                opponentCode = "FOD",
                opponentName = "Fac. de Organización Deportiva",
                opponentMascot = "Guerreros",
                opponentColorHex = 0xFF00B0FF,
                matchDate = "Jue 19 Nov 2026",
                matchTime = "19:30 hrs",
                venue = "Gimnasio FIME (Cita 2)",
                tournamentPhase = "Jornada Oficial · Clásico Universitario",
                fimeSets = 2,
                opponentSets = 3,
                setScores = "25-23, 21-25, 25-20, 20-25, 13-15",
                durationSeconds = 7140,
                fimePossessionPct = 49,
                opponentPossessionPct = 51,
                fimeAces = 7,
                opponentAces = 9,
                fimeKills = 61,
                opponentKills = 64,
                fimeBlocks = 13,
                opponentBlocks = 15,
                fimeDigs = 58,
                opponentDigs = 55,
                fimeErrors = 19,
                opponentErrors = 17,
                fimeAttackEffPct = 38,
                opponentAttackEffPct = 41,
                mvpName = "Jugador #4 (19 pts, 6 bloqueos)",
                isOfficialSchedule = true,
                notes = "Segundo encuentro del jueves 19 (19:30 hrs). Partido a 5 sets de altísima intensidad frente a Guerreros de FOD.",
                createdAtMillis = baseTs - 86_400_000L * 1
            ),
            // 3. FIME vs FIC
            MatchEntity(
                opponentCode = "FIC",
                opponentName = "Fac. de Ingeniería Civil",
                opponentMascot = "Castores",
                opponentColorHex = 0xFFFF9100,
                matchDate = "Mar 17 Nov 2026",
                matchTime = "18:00 hrs",
                venue = "Polideportivo Tigres",
                tournamentPhase = "Clásico de Ingenierías · J8",
                fimeSets = 3,
                opponentSets = 0,
                setScores = "25-17, 25-20, 25-16",
                durationSeconds = 4080,
                fimePossessionPct = 64,
                opponentPossessionPct = 36,
                fimeAces = 11,
                opponentAces = 3,
                fimeKills = 45,
                opponentKills = 29,
                fimeBlocks = 12,
                opponentBlocks = 5,
                fimeDigs = 37,
                opponentDigs = 31,
                fimeErrors = 9,
                opponentErrors = 19,
                fimeAttackEffPct = 56,
                opponentAttackEffPct = 24,
                mvpName = "Jugador #7 (38 asistencias, 3 aces)",
                isOfficialSchedule = false,
                notes = "Barrida limpia en 3 sets en el clásico de ingenierías con 64% de posesión ofensiva.",
                createdAtMillis = baseTs - 86_400_000L * 3
            ),
            // 4. FIME vs FCQ
            MatchEntity(
                opponentCode = "FCQ",
                opponentName = "Fac. de Ciencias Químicas",
                opponentMascot = "Alquimistas",
                opponentColorHex = 0xFFAA00FF,
                matchDate = "Vie 13 Nov 2026",
                matchTime = "17:00 hrs",
                venue = "Gimnasio Luis E. Todd",
                tournamentPhase = "Torneo Intrauniversitario · J7",
                fimeSets = 3,
                opponentSets = 1,
                setScores = "25-19, 23-25, 25-18, 25-21",
                durationSeconds = 5400,
                fimePossessionPct = 55,
                opponentPossessionPct = 45,
                fimeAces = 8,
                opponentAces = 6,
                fimeKills = 52,
                opponentKills = 43,
                fimeBlocks = 11,
                opponentBlocks = 9,
                fimeDigs = 44,
                opponentDigs = 41,
                fimeErrors = 15,
                opponentErrors = 18,
                fimeAttackEffPct = 44,
                opponentAttackEffPct = 35,
                mvpName = "Jugador #12 (17 pts, 52% ataque)",
                isOfficialSchedule = false,
                notes = "Ajuste táctico en el tercer set cerrando la diagonal del opuesto de FCQ.",
                createdAtMillis = baseTs - 86_400_000L * 6
            ),
            // 5. FIME vs FARQ
            MatchEntity(
                opponentCode = "FARQ",
                opponentName = "Fac. de Arquitectura",
                opponentMascot = "Alacranes",
                opponentColorHex = 0xFFFFD600,
                matchDate = "Mar 10 Nov 2026",
                matchTime = "19:00 hrs",
                venue = "Gimnasio FIME",
                tournamentPhase = "Torneo Intrauniversitario · J6",
                fimeSets = 3,
                opponentSets = 2,
                setScores = "25-22, 20-25, 25-23, 22-25, 15-11",
                durationSeconds = 6900,
                fimePossessionPct = 52,
                opponentPossessionPct = 48,
                fimeAces = 6,
                opponentAces = 7,
                fimeKills = 63,
                opponentKills = 59,
                fimeBlocks = 15,
                opponentBlocks = 11,
                fimeDigs = 61,
                opponentDigs = 54,
                fimeErrors = 18,
                opponentErrors = 21,
                fimeAttackEffPct = 42,
                opponentAttackEffPct = 37,
                mvpName = "Jugador #10 (24 pts)",
                isOfficialSchedule = false,
                notes = "Remontada en el quinto set con racha de 5-0 al saque de FIME.",
                createdAtMillis = baseTs - 86_400_000L * 9
            ),
            // 6. FIME vs FACDYC
            MatchEntity(
                opponentCode = "FACDYC",
                opponentName = "Fac. de Derecho y Criminología",
                opponentMascot = "Lechuzas",
                opponentColorHex = 0xFF3D5AFE,
                matchDate = "Vie 06 Nov 2026",
                matchTime = "18:30 hrs",
                venue = "Polideportivo Tigres",
                tournamentPhase = "Torneo Intrauniversitario · J5",
                fimeSets = 1,
                opponentSets = 3,
                setScores = "21-25, 25-22, 19-25, 20-25",
                durationSeconds = 5520,
                fimePossessionPct = 44,
                opponentPossessionPct = 56,
                fimeAces = 5,
                opponentAces = 10,
                fimeKills = 42,
                opponentKills = 53,
                fimeBlocks = 8,
                opponentBlocks = 13,
                fimeDigs = 38,
                opponentDigs = 47,
                fimeErrors = 22,
                opponentErrors = 14,
                fimeAttackEffPct = 29,
                opponentAttackEffPct = 45,
                mvpName = "Jugador #2 (19 defensas)",
                isOfficialSchedule = false,
                notes = "El servicio potente de FACDYC complicó la recepción en sets 3 y 4; se identificó área de mejora en pase libre.",
                createdAtMillis = baseTs - 86_400_000L * 13
            ),
            // 7. FIME vs MEDICINA
            MatchEntity(
                opponentCode = "MEDICINA",
                opponentName = "Fac. de Medicina",
                opponentMascot = "Víboras",
                opponentColorHex = 0xFF00E5FF,
                matchDate = "Mar 03 Nov 2026",
                matchTime = "17:30 hrs",
                venue = "Gimnasio Campus Salud",
                tournamentPhase = "Torneo Intrauniversitario · J4",
                fimeSets = 3,
                opponentSets = 0,
                setScores = "25-15, 25-18, 25-21",
                durationSeconds = 3960,
                fimePossessionPct = 62,
                opponentPossessionPct = 38,
                fimeAces = 10,
                opponentAces = 2,
                fimeKills = 47,
                opponentKills = 28,
                fimeBlocks = 10,
                opponentBlocks = 4,
                fimeDigs = 35,
                opponentDigs = 29,
                fimeErrors = 11,
                opponentErrors = 18,
                fimeAttackEffPct = 54,
                opponentAttackEffPct = 26,
                mvpName = "Jugador #9 (16 pts, 4 bloqueos)",
                isOfficialSchedule = false,
                notes = "Dominio total en ataque rápido por el centro con rotación completa de la banca.",
                createdAtMillis = baseTs - 86_400_000L * 16
            ),
            // 8. FIME vs FCC
            MatchEntity(
                opponentCode = "FCC",
                opponentName = "Fac. de Ciencias de la Comunicación",
                opponentMascot = "Pericos",
                opponentColorHex = 0xFF76FF03,
                matchDate = "Jue 29 Oct 2026",
                matchTime = "19:00 hrs",
                venue = "Gimnasio Mederos",
                tournamentPhase = "Torneo Intrauniversitario · J3",
                fimeSets = 3,
                opponentSets = 1,
                setScores = "25-18, 25-20, 22-25, 25-17",
                durationSeconds = 5280,
                fimePossessionPct = 57,
                opponentPossessionPct = 43,
                fimeAces = 8,
                opponentAces = 5,
                fimeKills = 50,
                opponentKills = 39,
                fimeBlocks = 12,
                opponentBlocks = 7,
                fimeDigs = 43,
                opponentDigs = 38,
                fimeErrors = 14,
                opponentErrors = 19,
                fimeAttackEffPct = 46,
                opponentAttackEffPct = 32,
                mvpName = "Jugador #15 (18 pts, 3 aces)",
                isOfficialSchedule = false,
                notes = "Victoria sólida de visita en Unidad Mederos con alto porcentaje de contraataque.",
                createdAtMillis = baseTs - 86_400_000L * 21
            ),
            // 9. FIME vs FCB
            MatchEntity(
                opponentCode = "FCB",
                opponentName = "Fac. de Ciencias Biológicas",
                opponentMascot = "Delfines",
                opponentColorHex = 0xFF1DE9B6,
                matchDate = "Mar 27 Oct 2026",
                matchTime = "17:30 hrs",
                venue = "Gimnasio Luis E. Todd",
                tournamentPhase = "Torneo Intrauniversitario · J2",
                fimeSets = 0,
                opponentSets = 3,
                setScores = "22-25, 20-25, 23-25",
                durationSeconds = 4560,
                fimePossessionPct = 46,
                opponentPossessionPct = 54,
                fimeAces = 4,
                opponentAces = 8,
                fimeKills = 37,
                opponentKills = 45,
                fimeBlocks = 6,
                opponentBlocks = 11,
                fimeDigs = 34,
                opponentDigs = 42,
                fimeErrors = 19,
                opponentErrors = 12,
                fimeAttackEffPct = 30,
                opponentAttackEffPct = 46,
                mvpName = "Jugador #4 (12 pts)",
                isOfficialSchedule = false,
                notes = "Sets cerrados decididos en los últimos 3 puntos por errores en el servicio.",
                createdAtMillis = baseTs - 86_400_000L * 23
            ),
            // 10. FIME vs FAPSI
            MatchEntity(
                opponentCode = "FAPSI",
                opponentName = "Fac. de Psicología",
                opponentMascot = "Lobos",
                opponentColorHex = 0xFFFF4081,
                matchDate = "Vie 23 Oct 2026",
                matchTime = "18:00 hrs",
                venue = "Gimnasio FIME",
                tournamentPhase = "Torneo Intrauniversitario · J1",
                fimeSets = 3,
                opponentSets = 2,
                setScores = "24-26, 25-21, 25-19, 21-25, 15-12",
                durationSeconds = 6780,
                fimePossessionPct = 53,
                opponentPossessionPct = 47,
                fimeAces = 9,
                opponentAces = 6,
                fimeKills = 59,
                opponentKills = 54,
                fimeBlocks = 13,
                opponentBlocks = 10,
                fimeDigs = 53,
                opponentDigs = 49,
                fimeErrors = 17,
                opponentErrors = 20,
                fimeAttackEffPct = 43,
                opponentAttackEffPct = 36,
                mvpName = "Jugador #10 (22 pts, cierre en Set 5)",
                isOfficialSchedule = false,
                notes = "Debut de temporada en casa remontando un primer set extendido 24-26.",
                createdAtMillis = baseTs - 86_400_000L * 27
            )
        )

        matches.forEachIndexed { index, match ->
            val id = matchDao.insertMatch(match)
            // Seed sample key play-by-play events for each historical match
            val sampleEvents = listOf(
                MatchEventEntity(
                    matchId = id,
                    setNumber = 1,
                    elapsedSeconds = 240,
                    teamSide = "FIME",
                    eventType = "ACE",
                    description = "Saque directo en línea de FIME para tomar ventaja temprana",
                    scoreSnapshot = "8 - 5"
                ),
                MatchEventEntity(
                    matchId = id,
                    setNumber = 1,
                    elapsedSeconds = 780,
                    teamSide = "OPPONENT",
                    eventType = "KILL",
                    description = "Remate por zona 4 de ${match.opponentCode}",
                    scoreSnapshot = "16 - 14"
                ),
                MatchEventEntity(
                    matchId = id,
                    setNumber = 2,
                    elapsedSeconds = 1920,
                    teamSide = "FIME",
                    eventType = "BLOCK",
                    description = "Doble bloqueo de Osos FIME frenando ataque central",
                    scoreSnapshot = "20 - 18"
                ),
                MatchEventEntity(
                    matchId = id,
                    setNumber = (match.fimeSets + match.opponentSets).coerceAtLeast(1),
                    elapsedSeconds = (match.durationSeconds - 45).coerceAtLeast(300),
                    teamSide = if (match.isWin) "FIME" else "OPPONENT",
                    eventType = "KILL",
                    description = if (match.isWin) {
                        "Punto de partido para FIME — ${match.mvpName}"
                    } else {
                        "Punto final del partido para ${match.opponentCode}"
                    },
                    scoreSnapshot = match.setScores.split(",").lastOrNull()?.trim() ?: "25 - 20"
                )
            )
            matchDao.insertEvents(sampleEvents)
            if (index == 0) {
                // Extra highlight event for the main Thursday 17:30 match
                matchDao.insertEvents(
                    listOf(
                        MatchEventEntity(
                            matchId = id,
                            setNumber = 3,
                            elapsedSeconds = 3650,
                            teamSide = "FIME",
                            eventType = "ACE",
                            description = "Racha de 4 puntos consecutivos de Osos FIME frente a FACPYA",
                            scoreSnapshot = "19 - 13"
                        )
                    )
                )
            }
        }
    }

    private fun initialPlayers(): List<PlayerEntity> = listOf(
        PlayerEntity(fullName = "Jugador #7", jerseyNumber = 7, position = "Colocador", career = "IAS", matricula = "DEMO-07", heightCm = 183, verticalJumpCm = 74, isStarter = true, pointsTotal = 68, acesTotal = 19, blocksTotal = 18),
        PlayerEntity(fullName = "Jugador #10", jerseyNumber = 10, position = "Rematador Exterior", career = "ITS", matricula = "DEMO-10", heightCm = 191, verticalJumpCm = 86, isStarter = true, pointsTotal = 178, acesTotal = 22, blocksTotal = 24),
        PlayerEntity(fullName = "Jugador #4", jerseyNumber = 4, position = "Central", career = "IMA", matricula = "DEMO-04", heightCm = 196, verticalJumpCm = 82, isStarter = true, pointsTotal = 132, acesTotal = 11, blocksTotal = 47),
        PlayerEntity(fullName = "Jugador #12", jerseyNumber = 12, position = "Opuesto", career = "IMTC", matricula = "DEMO-12", heightCm = 193, verticalJumpCm = 85, isStarter = true, pointsTotal = 154, acesTotal = 16, blocksTotal = 29),
        PlayerEntity(fullName = "Jugador #15", jerseyNumber = 15, position = "Rematador Exterior", career = "IME", matricula = "DEMO-15", heightCm = 188, verticalJumpCm = 81, isStarter = true, pointsTotal = 121, acesTotal = 14, blocksTotal = 16),
        PlayerEntity(fullName = "Jugador #2", jerseyNumber = 2, position = "Líbero", career = "IAS", matricula = "DEMO-02", heightCm = 176, verticalJumpCm = 70, isStarter = true, pointsTotal = 12, acesTotal = 0, blocksTotal = 0),
        PlayerEntity(fullName = "Jugador #9", jerseyNumber = 9, position = "Central", career = "IEA", matricula = "DEMO-09", heightCm = 195, verticalJumpCm = 80, isStarter = false, pointsTotal = 96, acesTotal = 8, blocksTotal = 35),
        PlayerEntity(fullName = "Jugador #1", jerseyNumber = 1, position = "Colocador", career = "ITS", matricula = "DEMO-01", heightCm = 181, verticalJumpCm = 72, isStarter = false, pointsTotal = 31, acesTotal = 9, blocksTotal = 7),
        PlayerEntity(fullName = "Jugador #18", jerseyNumber = 18, position = "Opuesto", career = "IMA", matricula = "DEMO-18", heightCm = 190, verticalJumpCm = 83, isStarter = false, pointsTotal = 74, acesTotal = 10, blocksTotal = 14),
        PlayerEntity(fullName = "Jugador #21", jerseyNumber = 21, position = "Rematador Exterior", career = "IAS", matricula = "DEMO-21", heightCm = 186, verticalJumpCm = 79, isStarter = false, pointsTotal = 58, acesTotal = 7, blocksTotal = 9),
        PlayerEntity(fullName = "Jugador #14", jerseyNumber = 14, position = "Central", career = "IMTC", matricula = "DEMO-14", heightCm = 194, verticalJumpCm = 78, isStarter = false, pointsTotal = 63, acesTotal = 4, blocksTotal = 22),
        PlayerEntity(fullName = "Jugador #5", jerseyNumber = 5, position = "Líbero", career = "IME", matricula = "DEMO-05", heightCm = 175, verticalJumpCm = 69, isStarter = false, pointsTotal = 6, acesTotal = 0, blocksTotal = 0)
    )

    private suspend fun seedRoutines(workoutDao: WorkoutDao) {
        val r1 = workoutDao.insertRoutine(
            WorkoutRoutineEntity(
                title = "Activación Pre-Partido FIME",
                category = "Calentamiento",
                difficulty = "Básico",
                description = "Secuencia dinámica de movilidad articular, activación de hombros y desplazamientos cortos previa a entrar a la cancha.",
                defaultRestSeconds = 10,
                estimatedCalories = 115,
                accentColorHex = 0xFF00E676
            )
        )
        workoutDao.insertExercises(
            listOf(
                WorkoutExerciseEntity(routineId = r1, orderIndex = 0, name = "Trote suave + círculos de hombro", durationSeconds = 40, instruction = "Mantén cadencia constante y amplía el rango de movimiento en manguito rotador.", focusArea = "Hombros y Cardio"),
                WorkoutExerciseEntity(routineId = r1, orderIndex = 1, name = "Desplazamiento lateral en postura defensiva", durationSeconds = 35, instruction = "Cadera baja, pasos rápidos sin cruzar pies de línea a línea.", focusArea = "Agilidad"),
                WorkoutExerciseEntity(routineId = r1, orderIndex = 2, name = "Desplantes con rotación torácica", durationSeconds = 40, instruction = "Paso largo al frente y gira el torso hacia la pierna adelantada.", focusArea = "Cadera y Core"),
                WorkoutExerciseEntity(routineId = r1, orderIndex = 3, name = "Saltos de aproximación al remate", durationSeconds = 30, instruction = "3 pasos explosivos (izquierda-derecha-izquierda) y despegue vertical.", focusArea = "Activación Explosiva")
            )
        )

        val r2 = workoutDao.insertRoutine(
            WorkoutRoutineEntity(
                title = "Pliometría y Salto Vertical Pro",
                category = "Pliometría",
                difficulty = "Avanzado",
                description = "Entrenamiento explosivo para incrementar el alcance en bloqueo y potencia de despegue en remate.",
                defaultRestSeconds = 20,
                estimatedCalories = 240,
                accentColorHex = 0xFFFFB300
            )
        )
        workoutDao.insertExercises(
            listOf(
                WorkoutExerciseEntity(routineId = r2, orderIndex = 0, name = "Sentadilla con salto explosivo", durationSeconds = 35, instruction = "Desciende a 90° y despega con extensión completa de tobillos y brazos arriba.", focusArea = "Cuádriceps / Glúteos"),
                WorkoutExerciseEntity(routineId = r2, orderIndex = 1, name = "Saltos de bloqueo repetidos en red", durationSeconds = 30, instruction = "Salto vertical continuo simulando bloqueo con manos firmes sobre la red.", focusArea = "Potencia de Bloqueo"),
                WorkoutExerciseEntity(routineId = r2, orderIndex = 2, name = "Zancadas pliométricas alternas", durationSeconds = 35, instruction = "Cambia de pierna en el aire amortiguando suavemente la caída.", focusArea = "Estabilidad Unilateral"),
                WorkoutExerciseEntity(routineId = r2, orderIndex = 3, name = "Saltos laterales sobre línea (Skaters)", durationSeconds = 40, instruction = "Empuje lateral máximo aterrizando en un pie con control de rodilla.", focusArea = "Potencia Lateral"),
                WorkoutExerciseEntity(routineId = r2, orderIndex = 4, name = "Tuck Jumps (rodillas al pecho)", durationSeconds = 25, instruction = "Contacto mínimo con el piso y elevación rápida de rodillas.", focusArea = "Reactividad")
            )
        )

        val r3 = workoutDao.insertRoutine(
            WorkoutRoutineEntity(
                title = "Agilidad y Defensa en Red",
                category = "Defensa",
                difficulty = "Intermedio",
                description = "Mejora el tiempo de reacción del líbero y defensores de fondo ante remates rápidos y fintas.",
                defaultRestSeconds = 15,
                estimatedCalories = 195,
                accentColorHex = 0xFF00D4FF
            )
        )
        workoutDao.insertExercises(
            listOf(
                WorkoutExerciseEntity(routineId = r3, orderIndex = 0, name = "Shuffle rápido en triángulo", durationSeconds = 40, instruction = "Desplázate entre zona 5, zona 6 y línea de 3m sin levantar el centro de gravedad.", focusArea = "Velocidad de Pies"),
                WorkoutExerciseEntity(routineId = r3, orderIndex = 1, name = "Sprawls defensivos (caída controlada)", durationSeconds = 35, instruction = "Baja rápido simulando salvada a una mano y recupérate de inmediato.", focusArea = "Reacción y Core"),
                WorkoutExerciseEntity(routineId = r3, orderIndex = 2, name = "Postura de recepción isométrica", durationSeconds = 45, instruction = "Antebrazos unidos al frente, espalda neutra y peso en metatarsos.", focusArea = "Resistencia Muscular"),
                WorkoutExerciseEntity(routineId = r3, orderIndex = 3, name = "Sprints cortos 3m y retroceso", durationSeconds = 35, instruction = "Aceleración explosiva hacia la red y regreso de espaldas controlado.", focusArea = "Transición")
            )
        )

        val r4 = workoutDao.insertRoutine(
            WorkoutRoutineEntity(
                title = "Potencia de Remate y Core",
                category = "Potencia",
                difficulty = "Intermedio",
                description = "Fortalecimiento de cadena cinética superior, abdomen rotacional y estabilidad escapular para remates y saques.",
                defaultRestSeconds = 15,
                estimatedCalories = 210,
                accentColorHex = 0xFFFF3B5C
            )
        )
        workoutDao.insertExercises(
            listOf(
                WorkoutExerciseEntity(routineId = r4, orderIndex = 0, name = "Lagartijas explosivas", durationSeconds = 30, instruction = "Baja controlado y empuja con máxima velocidad despegando ligeramente las palmas.", focusArea = "Pectoral y Tríceps"),
                WorkoutExerciseEntity(routineId = r4, orderIndex = 1, name = "Plancha con toque de hombro", durationSeconds = 40, instruction = "Mantén cadera completamente estable sin balancear el tronco.", focusArea = "Core Anti-Rotación"),
                WorkoutExerciseEntity(routineId = r4, orderIndex = 2, name = "Superman con jalón escapular", durationSeconds = 35, instruction = "Eleva pecho y piernas apretando escápulas para proteger el hombro.", focusArea = "Espalda Alta"),
                WorkoutExerciseEntity(routineId = r4, orderIndex = 3, name = "Giros rusos rápidos", durationSeconds = 40, instruction = "Simula el torque abdominal necesario al impactar el balón en el aire.", focusArea = "Oblicuos")
            )
        )

        val r5 = workoutDao.insertRoutine(
            WorkoutRoutineEntity(
                title = "HIIT Resistencia 5to Set",
                category = "HIIT",
                difficulty = "Avanzado",
                description = "Intervalos de alta intensidad diseñados para mantener lucidez y potencia física en partidos de 5 sets.",
                defaultRestSeconds = 15,
                estimatedCalories = 275,
                accentColorHex = 0xFFAA00FF
            )
        )
        workoutDao.insertExercises(
            listOf(
                WorkoutExerciseEntity(routineId = r5, orderIndex = 0, name = "Burpees con salto de bloqueo", durationSeconds = 35, instruction = "Completa el burpee terminando en salto vertical con brazos extendidos.", focusArea = "Cardio Anaeróbico"),
                WorkoutExerciseEntity(routineId = r5, orderIndex = 1, name = "Escaladores (Mountain Climbers)", durationSeconds = 40, instruction = "Ritmo alto manteniendo hombros alineados sobre las muñecas.", focusArea = "Core y Cardio"),
                WorkoutExerciseEntity(routineId = r5, orderIndex = 2, name = "Skipping alto de máxima cadencia", durationSeconds = 30, instruction = "Eleva rodillas a la altura de la cadera con braceo veloz.", focusArea = "Potencia Aeróbica"),
                WorkoutExerciseEntity(routineId = r5, orderIndex = 3, name = "Jumping Jacks explosivos", durationSeconds = 35, instruction = "Ritmo sostenido controlando la respiración nasal.", focusArea = "Resistencia")
            )
        )

        val r6 = workoutDao.insertRoutine(
            WorkoutRoutineEntity(
                title = "Recuperación y Estiramiento Post-Juego",
                category = "Recuperación",
                difficulty = "Básico",
                description = "Enfriamiento guiado para prevenir lesiones de rodilla, tobillo y manguito rotador después del partido.",
                defaultRestSeconds = 10,
                estimatedCalories = 65,
                accentColorHex = 0xFF1DE9B6
            )
        )
        workoutDao.insertExercises(
            listOf(
                WorkoutExerciseEntity(routineId = r6, orderIndex = 0, name = "Estiramiento de hombro cruzado", durationSeconds = 40, instruction = "20 segundos por brazo respirando profundo y relajando trapecios.", focusArea = "Hombros"),
                WorkoutExerciseEntity(routineId = r6, orderIndex = 1, name = "Estiramiento de cuádriceps y flexores", durationSeconds = 45, instruction = "Mantén rodillas alineadas y pelvis neutra para liberar tensión del salto.", focusArea = "Piernas"),
                WorkoutExerciseEntity(routineId = r6, orderIndex = 2, name = "Movilidad de tobillos y pantorrillas", durationSeconds = 40, instruction = "Empuje suave contra pared o piso manteniendo el talón apoyado.", focusArea = "Tobillos"),
                WorkoutExerciseEntity(routineId = r6, orderIndex = 3, name = "Respiración diafragmática de recuperación", durationSeconds = 45, instruction = "Inhala 4 segundos, sostén 4 segundos y exhala 6 segundos.", focusArea = "Sistema Nervioso")
            )
        )

        // Seed 2 initial completed workout sessions so profile metrics look alive from day 1
        workoutDao.insertSession(
            WorkoutSessionEntity(
                routineId = r1,
                routineTitle = "Activación Pre-Partido FIME",
                completedDurationSeconds = 175,
                exercisesCompleted = 4,
                completedAtFormatted = "Jue 19 Nov · 16:45",
                completedAtMillis = 1795127100000L
            )
        )
        workoutDao.insertSession(
            WorkoutSessionEntity(
                routineId = r2,
                routineTitle = "Pliometría y Salto Vertical Pro",
                completedDurationSeconds = 245,
                exercisesCompleted = 5,
                completedAtFormatted = "Mié 18 Nov · 18:20",
                completedAtMillis = 1795046400000L
            )
        )
    }
}
