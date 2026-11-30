package mx.uanl.fime.voley.domain

data class UanlFaculty(
    val code: String,
    val fullName: String,
    val mascot: String,
    val colorHex: Long,
    val defaultVenue: String
)

object UanlFaculties {
    val FIME = UanlFaculty(
        code = "FIME",
        fullName = "Facultad de Ingeniería Mecánica y Eléctrica",
        mascot = "Osos",
        colorHex = 0xFF00E676,
        defaultVenue = "Gimnasio FIME"
    )

    val RIVALS: List<UanlFaculty> = listOf(
        UanlFaculty(
            code = "FACPYA",
            fullName = "Fac. de Contaduría Pública y Administración",
            mascot = "Elefantes",
            colorHex = 0xFFE53935,
            defaultVenue = "Gimnasio FIME (Cita 1 · 17:30)"
        ),
        UanlFaculty(
            code = "FOD",
            fullName = "Fac. de Organización Deportiva",
            mascot = "Guerreros",
            colorHex = 0xFF00B0FF,
            defaultVenue = "Gimnasio FIME (Cita 2 · 19:30)"
        ),
        UanlFaculty(
            code = "FIC",
            fullName = "Fac. de Ingeniería Civil",
            mascot = "Castores",
            colorHex = 0xFFFF9100,
            defaultVenue = "Polideportivo Tigres"
        ),
        UanlFaculty(
            code = "FCQ",
            fullName = "Fac. de Ciencias Químicas",
            mascot = "Alquimistas",
            colorHex = 0xFFAA00FF,
            defaultVenue = "Gimnasio Luis E. Todd"
        ),
        UanlFaculty(
            code = "FARQ",
            fullName = "Fac. de Arquitectura",
            mascot = "Alacranes",
            colorHex = 0xFFFFD600,
            defaultVenue = "Gimnasio FIME"
        ),
        UanlFaculty(
            code = "FACDYC",
            fullName = "Fac. de Derecho y Criminología",
            mascot = "Lechuzas",
            colorHex = 0xFF3D5AFE,
            defaultVenue = "Polideportivo Tigres"
        ),
        UanlFaculty(
            code = "MEDICINA",
            fullName = "Fac. de Medicina",
            mascot = "Víboras",
            colorHex = 0xFF00E5FF,
            defaultVenue = "Gimnasio Campus Salud"
        ),
        UanlFaculty(
            code = "FCC",
            fullName = "Fac. de Ciencias de la Comunicación",
            mascot = "Pericos",
            colorHex = 0xFF76FF03,
            defaultVenue = "Gimnasio Mederos"
        ),
        UanlFaculty(
            code = "FCB",
            fullName = "Fac. de Ciencias Biológicas",
            mascot = "Delfines",
            colorHex = 0xFF1DE9B6,
            defaultVenue = "Gimnasio Luis E. Todd"
        ),
        UanlFaculty(
            code = "FAPSI",
            fullName = "Fac. de Psicología",
            mascot = "Lobos",
            colorHex = 0xFFFF4081,
            defaultVenue = "Gimnasio FIME"
        )
    )

    fun findByCode(code: String): UanlFaculty =
        RIVALS.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: RIVALS.first()
}
