package dev.neverpaid.health.data.catalog

import dev.neverpaid.health.domain.model.Exercise
import dev.neverpaid.health.domain.model.ProgramDay
import dev.neverpaid.health.domain.model.ProgramDayExercise
import dev.neverpaid.health.domain.model.Routine
import dev.neverpaid.health.domain.model.RoutineExercise
import dev.neverpaid.health.domain.model.TrainingProgram

object StandardExerciseCatalog {

    val exercises: List<Exercise> get() = standardExercises

    val standardExercises: List<Exercise> = listOf(
        Exercise(
            id = "10000000-0000-0000-0000-000000000001",
            name = "Barbell Bench Press",
            primaryMuscleGroup = "chest",
            secondaryMuscleGroups = listOf("triceps", "shoulders"),
            equipment = "barbell",
            instructionsList = listOf(
                "Лягте на горизонтальную скамью, возьмите гриф чуть шире плеч.",
                "Опустите штангу к середине груди под контролем, затем мощно выжмите вверх."
            )
        ),
        Exercise(
            id = "10000000-0000-0000-0000-000000000002",
            name = "Incline Barbell Bench Press",
            primaryMuscleGroup = "chest",
            secondaryMuscleGroups = listOf("shoulders", "triceps"),
            equipment = "barbell",
            instructionsList = listOf(
                "Установите наклон скамьи 30 градусов.",
                "Опустите гриф к верхней части груди и выжмите вверх."
            )
        ),
        Exercise(
            id = "20000000-0000-0000-0000-000000000001",
            name = "Deadlift",
            primaryMuscleGroup = "back",
            secondaryMuscleGroups = listOf("hamstrings", "core", "quads"),
            equipment = "barbell",
            instructionsList = listOf(
                "Поставьте стопы на ширине таза, гриф над серединой стопы.",
                "Напрягите кор и широчайшие, вытяните штангу вдоль голеней до полного выпрямления."
            )
        ),
        Exercise(
            id = "20000000-0000-0000-0000-000000000002",
            name = "Barbell Bent Over Row",
            primaryMuscleGroup = "back",
            secondaryMuscleGroups = listOf("biceps"),
            equipment = "barbell",
            instructionsList = listOf(
                "Наклоните корпус под углом 45 градусов с прямой спиной.",
                "Тяните штангу к низу живота, сводя лопатки в верхней точке."
            )
        ),
        Exercise(
            id = "20000000-0000-0000-0000-000000000003",
            name = "Pull Up",
            primaryMuscleGroup = "back",
            secondaryMuscleGroups = listOf("biceps"),
            equipment = "bodyweight",
            measurementType = "bodyweight_reps",
            instructionsList = listOf(
                "Возьмитесь за перекладину хватом чуть шире плеч.",
                "Подтянитесь грудью к перекладине, опуская лопатки вниз."
            )
        ),
        Exercise(
            id = "30000000-0000-0000-0000-000000000001",
            name = "Barbell Squat",
            primaryMuscleGroup = "quads",
            secondaryMuscleGroups = listOf("hamstrings", "core", "glutes"),
            equipment = "barbell",
            instructionsList = listOf(
                "Расположите штангу на трапециях, напрягите пресс.",
                "Присядьте до параллели бедра с полом или ниже и мощно встаньте."
            )
        ),
        Exercise(
            id = "30000000-0000-0000-0000-000000000003",
            name = "Leg Press",
            primaryMuscleGroup = "quads",
            secondaryMuscleGroups = listOf("glutes"),
            equipment = "machine",
            instructionsList = listOf(
                "Поставьте стопы на ширине плеч на платформу.",
                "Опустите платформу до угла 90 градусов в коленях, не отрывая таз."
            )
        ),
        Exercise(
            id = "40000000-0000-0000-0000-000000000001",
            name = "Romanian Deadlift",
            primaryMuscleGroup = "hamstrings",
            secondaryMuscleGroups = listOf("back", "glutes"),
            equipment = "barbell",
            instructionsList = listOf(
                "Слегка согните колени и отводите таз назад, ведя гриф вдоль бёдер.",
                "Почувствуйте растяжение бицепса бедра и вернитесь в исходное положение."
            )
        ),
        Exercise(
            id = "50000000-0000-0000-0000-000000000001",
            name = "Overhead Press",
            primaryMuscleGroup = "shoulders",
            secondaryMuscleGroups = listOf("triceps", "core"),
            equipment = "barbell",
            instructionsList = listOf(
                "Стоя ровно, выжмите штангу с груди строго вертикально над головой.",
                "Полностью зафиксируйте локти в верхней точке."
            )
        ),
        Exercise(
            id = "50000000-0000-0000-0000-000000000003",
            name = "Dumbbell Lateral Raise",
            primaryMuscleGroup = "shoulders",
            secondaryMuscleGroups = emptyList(),
            equipment = "dumbbell",
            instructionsList = listOf(
                "Поднимайте гантели через стороны до уровня плеч, ведя движение локтями."
            )
        ),
        Exercise(
            id = "60000000-0000-0000-0000-000000000001",
            name = "Barbell Bicep Curl",
            primaryMuscleGroup = "biceps",
            secondaryMuscleGroups = emptyList(),
            equipment = "barbell",
            instructionsList = listOf(
                "Прижмите локти к корпусу и поднимите штангу на бицепс без раскачки."
            )
        ),
        Exercise(
            id = "70000000-0000-0000-0000-000000000001",
            name = "Tricep Rope Pushdown",
            primaryMuscleGroup = "triceps",
            secondaryMuscleGroups = emptyList(),
            equipment = "cable",
            instructionsList = listOf(
                "Разгибайте руки с канатной рукоятью вниз до полного сокращения трицепса."
            )
        ),
        Exercise(
            id = "80000000-0000-0000-0000-000000000001",
            name = "Plank",
            sourceId = "Plank",
            primaryMuscleGroup = "core",
            secondaryMuscleGroups = listOf("shoulders", "glutes"),
            equipment = "bodyweight",
            measurementType = "duration",
            category = "isolation",
            instructionsList = listOf(
                "Удерживайте прямую линию корпуса на предплечьях, напрягая пресс и ягодицы."
            )
        ),
        Exercise(
            id = "91000000-0000-0000-0000-000000000001",
            name = "Treadmill Running",
            primaryMuscleGroup = "cardio",
            secondaryMuscleGroups = listOf("legs", "core"),
            equipment = "cardio",
            measurementType = "distance_duration",
            category = "cardio",
            instructionsList = listOf(
                "Ровный темп бега или интервалы. Указывайте дистанцию в км и время в минутах."
            )
        ),
        Exercise(
            id = "91000000-0000-0000-0000-000000000002",
            name = "Stationary Cycling",
            primaryMuscleGroup = "cardio",
            secondaryMuscleGroups = listOf("quads", "calves"),
            equipment = "cardio",
            measurementType = "distance_duration",
            category = "cardio",
            instructionsList = listOf(
                "Велотренажёр в зоне жиросжигания или темповой интервал."
            )
        ),
        Exercise(
            id = "91000000-0000-0000-0000-000000000003",
            name = "Rowing Machine",
            primaryMuscleGroup = "cardio",
            secondaryMuscleGroups = listOf("back", "legs", "core"),
            equipment = "cardio",
            measurementType = "distance_duration",
            category = "cardio",
            instructionsList = listOf(
                "Гребной тренажёр: мощный толчок ногами, затем тяга к груди."
            )
        ),
        Exercise(
            id = "91000000-0000-0000-0000-000000000004",
            name = "Jump Rope",
            primaryMuscleGroup = "cardio",
            secondaryMuscleGroups = listOf("calves", "shoulders"),
            equipment = "cardio",
            measurementType = "duration",
            category = "cardio",
            instructionsList = listOf(
                "Прыжки на скакалке интервалами для выносливости и координации."
            )
        ),
        Exercise(
            id = "91000000-0000-0000-0000-000000000005",
            name = "Incline Walking",
            primaryMuscleGroup = "cardio",
            secondaryMuscleGroups = listOf("glutes", "calves"),
            equipment = "cardio",
            measurementType = "distance_duration",
            category = "cardio",
            instructionsList = listOf(
                "Ходьба в гору на дорожке (наклон 8–12%, скорость 5–6 км/ч)."
            )
        ),
        Exercise(
            id = "91000000-0000-0000-0000-000000000006",
            name = "Mobility & Stretching",
            primaryMuscleGroup = "core",
            secondaryMuscleGroups = listOf("back", "legs", "shoulders"),
            equipment = "bodyweight",
            measurementType = "duration",
            category = "other",
            instructionsList = listOf(
                "Растяжка и мобильность суставов после тренировки или в день восстановления."
            )
        ),
        Exercise(
            id = "fb0ce834-66b4-5daf-a898-27f4e87a18da",
            name = "Palms-Up Dumbbell Wrist Curl Over A Bench",
            sourceId = "Palms-Up_Dumbbell_Wrist_Curl_Over_A_Bench",
            primaryMuscleGroup = "forearms",
            secondaryMuscleGroups = emptyList(),
            equipment = "dumbbell",
            measurementType = "weight_reps",
            category = "strength",
            instructionsList = listOf(
                "Положите предплечья на скамью ладонями вверх так, чтобы кисти свисали за край.",
                "Сгибайте кисти вверх под контролем и плавно опускайте вниз."
            )
        ),
        Exercise(
            id = "d5bcf54f-aff9-51e0-acc4-7896e3241fe8",
            name = "Seated Palms-Down Barbell Wrist Curl",
            sourceId = "Seated_Palms-Down_Barbell_Wrist_Curl",
            primaryMuscleGroup = "forearms",
            secondaryMuscleGroups = emptyList(),
            equipment = "barbell",
            measurementType = "weight_reps",
            category = "strength",
            instructionsList = listOf(
                "Сядьте на скамью и положите предплечья на бёдра ладонями вниз.",
                "Разгибайте запястья вверх со штангой, фиксируя предплечья неподвижно."
            )
        ),
        Exercise(
            id = "e403e433-8896-5490-aed3-c0f460152d8d",
            name = "Cable Wrist Curl",
            sourceId = "Cable_Wrist_Curl",
            primaryMuscleGroup = "forearms",
            secondaryMuscleGroups = emptyList(),
            equipment = "cable",
            measurementType = "weight_reps",
            category = "strength",
            instructionsList = listOf(
                "Сядьте перед нижним блоком, положив предплечья на бёдра ладонями вверх.",
                "Сгибайте кисти вверх, сохраняя постоянное натяжение троса."
            )
        ),
        Exercise(
            id = "468d251b-7ca7-5431-944b-15e5022bae04",
            name = "Farmer's Walk",
            sourceId = "Farmers_Walk",
            primaryMuscleGroup = "forearms",
            secondaryMuscleGroups = listOf("core", "glutes", "hamstrings", "back", "quads", "traps"),
            equipment = "other",
            measurementType = "weight_reps",
            category = "strength",
            instructionsList = listOf(
                "Возьмите тяжёлые гантели или ручки фермера, выпрямите спину и опустите плечи.",
                "Пройдите заданную дистанцию или время, удерживая жёсткий хват."
            )
        ),
        Exercise(
            id = "db8b7a27-aba8-5cfd-b69d-f1ea844ccda0",
            name = "Wrist Roller",
            sourceId = "Wrist_Roller",
            primaryMuscleGroup = "forearms",
            secondaryMuscleGroups = listOf("shoulders"),
            equipment = "other",
            measurementType = "weight_reps",
            category = "strength",
            instructionsList = listOf(
                "Держите роллер на вытянутых вперёд руках параллельно полу.",
                "Поочерёдно вращайте кистями, наматывая и плавно разматывая верёвку с весом."
            )
        ),
        Exercise(
            id = "8f91a4f1-7bbd-575f-9729-f89f5685d2ad",
            name = "Plate Pinch",
            sourceId = "Plate_Pinch",
            primaryMuscleGroup = "forearms",
            secondaryMuscleGroups = emptyList(),
            equipment = "other",
            measurementType = "weight_reps",
            category = "strength",
            instructionsList = listOf(
                "Сожмите два блина гладкими сторонами наружу щипковым хватом.",
                "Удерживайте вес у бедра, развивая силу пальцев и предплечий."
            )
        )
    )

    // Matches PREBUILT_ROUTINES from frontend/src/pages/workouts/ui/WorkoutsPage.tsx
    val prebuiltRoutines: List<Routine> = listOf(
        Routine(
            id = "prebuilt-push",
            name = "Жим (Грудь, Плечи, Трицепс)",
            notes = "Классическая жимовая тренировка для развития грудных, дельт и трицепса.",
            isPrebuilt = true,
            category = "Push/Pull/Legs",
            exercises = listOf(
                RoutineExercise("10000000-0000-0000-0000-000000000001", "Barbell Bench Press", 0, 4, 6, 8),
                RoutineExercise("10000000-0000-0000-0000-000000000002", "Incline Barbell Bench Press", 1, 3, 8, 10),
                RoutineExercise("50000000-0000-0000-0000-000000000001", "Overhead Press", 2, 3, 8, 10),
                RoutineExercise("50000000-0000-0000-0000-000000000003", "Dumbbell Lateral Raise", 3, 4, 12, 15),
                RoutineExercise("70000000-0000-0000-0000-000000000001", "Tricep Rope Pushdown", 4, 3, 12, 15)
            )
        ),
        Routine(
            id = "prebuilt-pull",
            name = "Тяга (Спина, Бицепс, Задняя дельта)",
            notes = "Тяговая тренировка на ширину и толщину спины + прокачка бицепса.",
            isPrebuilt = true,
            category = "Push/Pull/Legs",
            exercises = listOf(
                RoutineExercise("20000000-0000-0000-0000-000000000001", "Deadlift", 0, 3, 5, 5),
                RoutineExercise("20000000-0000-0000-0000-000000000003", "Pull Up", 1, 4, 8, 12),
                RoutineExercise("20000000-0000-0000-0000-000000000002", "Barbell Bent Over Row", 2, 3, 8, 10),
                RoutineExercise("60000000-0000-0000-0000-000000000001", "Barbell Bicep Curl", 3, 3, 10, 12)
            )
        ),
        Routine(
            id = "prebuilt-legs",
            name = "Ноги (Квадрицепс, Бицепс бедра, Икры)",
            notes = "Полноценный день ног с акцентом на базовый присед и румынскую тягу.",
            isPrebuilt = true,
            category = "Push/Pull/Legs",
            exercises = listOf(
                RoutineExercise("30000000-0000-0000-0000-000000000001", "Barbell Squat", 0, 4, 6, 8),
                RoutineExercise("40000000-0000-0000-0000-000000000001", "Romanian Deadlift", 1, 3, 8, 10),
                RoutineExercise("30000000-0000-0000-0000-000000000003", "Leg Press", 2, 3, 10, 12)
            )
        ),
        Routine(
            id = "prebuilt-upper",
            name = "Верх тела (Сила и Масса)",
            notes = "Интенсивная проработка всего плечевого пояса, груди и спины за одну сессию.",
            isPrebuilt = true,
            category = "Upper/Lower",
            exercises = listOf(
                RoutineExercise("10000000-0000-0000-0000-000000000001", "Barbell Bench Press", 0, 4, 6, 8),
                RoutineExercise("20000000-0000-0000-0000-000000000002", "Barbell Bent Over Row", 1, 4, 8, 10),
                RoutineExercise("50000000-0000-0000-0000-000000000001", "Overhead Press", 2, 3, 8, 10),
                RoutineExercise("20000000-0000-0000-0000-000000000003", "Pull Up", 3, 3, 8, 12),
                RoutineExercise("60000000-0000-0000-0000-000000000001", "Barbell Bicep Curl", 4, 3, 10, 12)
            )
        ),
        Routine(
            id = "prebuilt-fullbody",
            name = "Фулбоди (Базовая тренировка)",
            notes = "Тяжёлые базовые многосуставные движения на всё тело в одной тренировке.",
            isPrebuilt = true,
            category = "Full Body",
            exercises = listOf(
                RoutineExercise("30000000-0000-0000-0000-000000000001", "Barbell Squat", 0, 3, 5, 5),
                RoutineExercise("10000000-0000-0000-0000-000000000001", "Barbell Bench Press", 1, 3, 5, 5),
                RoutineExercise("20000000-0000-0000-0000-000000000002", "Barbell Bent Over Row", 2, 3, 8, 8),
                RoutineExercise("50000000-0000-0000-0000-000000000001", "Overhead Press", 3, 3, 8, 8)
            )
        ),
        Routine(
            id = "prebuilt-cardio-burn",
            name = "Кардио: Бег и Вело (30–40 мин)",
            notes = "Кардио-сессия для выносливости и жиросжигания. Вводите минуты в повторения и км в вес.",
            isPrebuilt = true,
            category = "Cardio",
            exercises = listOf(
                RoutineExercise("91000000-0000-0000-0000-000000000001", "Treadmill Running", 0, 1, 20, 25),
                RoutineExercise("91000000-0000-0000-0000-000000000002", "Stationary Cycling", 1, 1, 15, 20)
            )
        ),
        Routine(
            id = "prebuilt-cardio-hiit",
            name = "Кардио HIIT + Скакалка",
            notes = "Интервальная кардио-работа на гребном тренажёре, скакалке и ходьбе в гору.",
            isPrebuilt = true,
            category = "Cardio",
            exercises = listOf(
                RoutineExercise("91000000-0000-0000-0000-000000000004", "Jump Rope", 0, 4, 3, 5),
                RoutineExercise("91000000-0000-0000-0000-000000000003", "Rowing Machine", 1, 3, 5, 8),
                RoutineExercise("91000000-0000-0000-0000-000000000005", "Incline Walking", 2, 1, 15, 20)
            )
        ),
        Routine(
            id = "prebuilt-mobility",
            name = "Восстановление и Растяжка",
            notes = "Лёгкая сессия мобильности суставов, растяжки и заминки.",
            isPrebuilt = true,
            category = "Other",
            exercises = listOf(
                RoutineExercise("91000000-0000-0000-0000-000000000006", "Mobility & Stretching", 0, 3, 60, 90),
                RoutineExercise("91000000-0000-0000-0000-000000000005", "Incline Walking", 1, 1, 15, 20)
            )
        )
    )

    val prebuiltPrograms: List<TrainingProgram> = listOf(
        TrainingProgram(
            id = "prebuilt-prog-ul-4d",
            authorName = "duda Science",
            name = "Upper / Lower Hypertrophy (4 дня)",
            description = "Сбалансированный 4-дневный сплит Верх/Низ с оптимальной частотой стимуляции мышц 2 раза в неделю.",
            splitType = "upper_lower",
            daysPerWeek = 4,
            level = "intermediate",
            durationWeeks = 8,
            isPublic = true,
            isPrebuilt = true,
            likesCount = 128,
            installsCount = 340,
            days = listOf(
                ProgramDay(
                    id = "ul-d1",
                    dayNumber = 1,
                    name = "Upper A — Силовой верх",
                    exercises = listOf(
                        ProgramDayExercise("ul-1-1", "10000000-0000-0000-0000-000000000001", "Barbell Bench Press", 0, 4, 6, 8),
                        ProgramDayExercise("ul-1-2", "20000000-0000-0000-0000-000000000002", "Barbell Bent Over Row", 1, 4, 6, 8),
                        ProgramDayExercise("ul-1-3", "50000000-0000-0000-0000-000000000001", "Overhead Press", 2, 3, 8, 10),
                        ProgramDayExercise("ul-1-4", "20000000-0000-0000-0000-000000000003", "Pull Up", 3, 3, 8, 12),
                        ProgramDayExercise("ul-1-5", "60000000-0000-0000-0000-000000000001", "Barbell Bicep Curl", 4, 3, 10, 12)
                    )
                ),
                ProgramDay(
                    id = "ul-d2",
                    dayNumber = 2,
                    name = "Lower A — Присед и Квадрицепс",
                    exercises = listOf(
                        ProgramDayExercise("ul-2-1", "30000000-0000-0000-0000-000000000001", "Barbell Squat", 0, 4, 5, 8),
                        ProgramDayExercise("ul-2-2", "40000000-0000-0000-0000-000000000001", "Romanian Deadlift", 1, 3, 8, 10),
                        ProgramDayExercise("ul-2-3", "30000000-0000-0000-0000-000000000003", "Leg Press", 2, 3, 10, 12),
                        ProgramDayExercise("ul-2-4", "80000000-0000-0000-0000-000000000001", "Plank", 3, 3, 45, 60)
                    )
                ),
                ProgramDay(
                    id = "ul-d3",
                    dayNumber = 3,
                    name = "День активного восстановления",
                    isRestDay = true
                ),
                ProgramDay(
                    id = "ul-d4",
                    dayNumber = 4,
                    name = "Upper B — Гипертрофия верха",
                    exercises = listOf(
                        ProgramDayExercise("ul-4-1", "10000000-0000-0000-0000-000000000002", "Incline Barbell Bench Press", 0, 4, 8, 10),
                        ProgramDayExercise("ul-4-2", "20000000-0000-0000-0000-000000000003", "Pull Up", 1, 4, 8, 12),
                        ProgramDayExercise("ul-4-3", "50000000-0000-0000-0000-000000000003", "Dumbbell Lateral Raise", 2, 4, 12, 15),
                        ProgramDayExercise("ul-4-4", "70000000-0000-0000-0000-000000000001", "Tricep Rope Pushdown", 3, 3, 12, 15)
                    )
                ),
                ProgramDay(
                    id = "ul-d5",
                    dayNumber = 5,
                    name = "Lower B — Тяга и Задняя цепь",
                    exercises = listOf(
                        ProgramDayExercise("ul-5-1", "20000000-0000-0000-0000-000000000001", "Deadlift", 0, 3, 5, 5),
                        ProgramDayExercise("ul-5-2", "30000000-0000-0000-0000-000000000003", "Leg Press", 1, 4, 10, 12),
                        ProgramDayExercise("ul-5-3", "40000000-0000-0000-0000-000000000001", "Romanian Deadlift", 2, 3, 8, 12)
                    )
                )
            )
        ),
        TrainingProgram(
            id = "prebuilt-prog-ppl-6d",
            authorName = "duda Science",
            name = "Push / Pull / Legs Classic",
            description = "Классический сплит Жим / Тяга / Ноги для набора мышечной массы и прогрессии рабочих весов.",
            splitType = "ppl",
            daysPerWeek = 3,
            level = "intermediate",
            durationWeeks = 10,
            isPublic = true,
            isPrebuilt = true,
            likesCount = 214,
            installsCount = 520,
            days = listOf(
                ProgramDay(
                    id = "ppl-d1",
                    dayNumber = 1,
                    name = "Push — Грудь, Плечи, Трицепс",
                    exercises = listOf(
                        ProgramDayExercise("ppl-1-1", "10000000-0000-0000-0000-000000000001", "Barbell Bench Press", 0, 4, 6, 8),
                        ProgramDayExercise("ppl-1-2", "10000000-0000-0000-0000-000000000002", "Incline Barbell Bench Press", 1, 3, 8, 10),
                        ProgramDayExercise("ppl-1-3", "50000000-0000-0000-0000-000000000001", "Overhead Press", 2, 3, 8, 10),
                        ProgramDayExercise("ppl-1-4", "50000000-0000-0000-0000-000000000003", "Dumbbell Lateral Raise", 3, 4, 12, 15),
                        ProgramDayExercise("ppl-1-5", "70000000-0000-0000-0000-000000000001", "Tricep Rope Pushdown", 4, 3, 12, 15)
                    )
                ),
                ProgramDay(
                    id = "ppl-d2",
                    dayNumber = 2,
                    name = "Pull — Спина и Бицепс",
                    exercises = listOf(
                        ProgramDayExercise("ppl-2-1", "20000000-0000-0000-0000-000000000001", "Deadlift", 0, 3, 5, 5),
                        ProgramDayExercise("ppl-2-2", "20000000-0000-0000-0000-000000000003", "Pull Up", 1, 4, 8, 12),
                        ProgramDayExercise("ppl-2-3", "20000000-0000-0000-0000-000000000002", "Barbell Bent Over Row", 2, 3, 8, 10),
                        ProgramDayExercise("ppl-2-4", "60000000-0000-0000-0000-000000000001", "Barbell Bicep Curl", 3, 3, 10, 12)
                    )
                ),
                ProgramDay(
                    id = "ppl-d3",
                    dayNumber = 3,
                    name = "Legs — Квадрицепс и Задняя поверхность",
                    exercises = listOf(
                        ProgramDayExercise("ppl-3-1", "30000000-0000-0000-0000-000000000001", "Barbell Squat", 0, 4, 6, 8),
                        ProgramDayExercise("ppl-3-2", "40000000-0000-0000-0000-000000000001", "Romanian Deadlift", 1, 3, 8, 10),
                        ProgramDayExercise("ppl-3-3", "30000000-0000-0000-0000-000000000003", "Leg Press", 2, 3, 10, 12)
                    )
                )
            )
        ),
        TrainingProgram(
            id = "prebuilt-prog-fb-3d",
            authorName = "duda Science",
            name = "Full Body Foundation (3 дня)",
            description = "Три базовые тренировки на всё тело в неделю: идеальный старт и устойчивая силовая прогрессия.",
            splitType = "full_body",
            daysPerWeek = 3,
            level = "beginner",
            durationWeeks = 8,
            isPublic = true,
            isPrebuilt = true,
            likesCount = 96,
            installsCount = 285,
            days = listOf(
                ProgramDay(
                    id = "fb-d1",
                    dayNumber = 1,
                    name = "Full Body A",
                    exercises = listOf(
                        ProgramDayExercise("fb-1-1", "30000000-0000-0000-0000-000000000001", "Barbell Squat", 0, 3, 5, 8),
                        ProgramDayExercise("fb-1-2", "10000000-0000-0000-0000-000000000001", "Barbell Bench Press", 1, 3, 6, 8),
                        ProgramDayExercise("fb-1-3", "20000000-0000-0000-0000-000000000002", "Barbell Bent Over Row", 2, 3, 8, 10)
                    )
                ),
                ProgramDay(
                    id = "fb-d2",
                    dayNumber = 2,
                    name = "Full Body B",
                    exercises = listOf(
                        ProgramDayExercise("fb-2-1", "20000000-0000-0000-0000-000000000001", "Deadlift", 0, 3, 5, 5),
                        ProgramDayExercise("fb-2-2", "50000000-0000-0000-0000-000000000001", "Overhead Press", 1, 3, 6, 8),
                        ProgramDayExercise("fb-2-3", "20000000-0000-0000-0000-000000000003", "Pull Up", 2, 3, 8, 10)
                    )
                ),
                ProgramDay(
                    id = "fb-d3",
                    dayNumber = 3,
                    name = "Full Body C",
                    exercises = listOf(
                        ProgramDayExercise("fb-3-1", "30000000-0000-0000-0000-000000000003", "Leg Press", 0, 3, 10, 12),
                        ProgramDayExercise("fb-3-2", "10000000-0000-0000-0000-000000000002", "Incline Barbell Bench Press", 1, 3, 8, 10),
                        ProgramDayExercise("fb-3-3", "40000000-0000-0000-0000-000000000001", "Romanian Deadlift", 2, 3, 8, 10)
                    )
                )
            )
        )
    )
}
