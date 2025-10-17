package com.example.likenotion.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

// Modelo de datos para las tareas
data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val status: TaskStatus = TaskStatus.TODO,
    val dueDate: Date? = null,
    val createdAt: Date = Date(),
    val tags: List<String> = emptyList()
)

enum class TaskPriority(val label: String, val color: Color) {
    HIGH("Alta", Color(0xFFFF6B6B)),
    MEDIUM("Media", Color(0xFF4ECDC4)),
    LOW("Baja", Color(0xFF45B7D1))
}

enum class TaskStatus(val label: String, val icon: ImageVector) {
    TODO("Por hacer", Icons.Default.RadioButtonUnchecked),
    IN_PROGRESS("En progreso", Icons.Default.Schedule),
    COMPLETED("Completada", Icons.Default.CheckCircle)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToCreateTask: () -> Unit = {},
    onTaskClick: (Task) -> Unit = {}
) {
    var tasks by remember { mutableStateOf(getSampleTasks()) }
    var selectedFilter by remember { mutableStateOf(TaskStatus.TODO) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = "Mis Tareas",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "¡Mantente productivo hoy!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            actions = {
                IconButton(onClick = { /* Search */ }) {
                    Icon(Icons.Default.Search, contentDescription = "Buscar")
                }
                IconButton(onClick = { /* Settings */ }) {
                    Icon(Icons.Default.Settings, contentDescription = "Configuración")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Stats Cards
            item {
                StatsSection(tasks = tasks)
            }

            // Filter Tabs
            item {
                FilterSection(
                    selectedFilter = selectedFilter,
                    onFilterChange = { selectedFilter = it },
                    taskCounts = tasks.groupingBy { it.status }.eachCount()
                )
            }

            // Tasks List
            val filteredTasks = tasks.filter { it.status == selectedFilter }
            if (filteredTasks.isEmpty()) {
                item {
                    EmptyState(selectedFilter = selectedFilter)
                }
            } else {
                items(filteredTasks) { task ->
                    TaskCard(
                        task = task,
                        onClick = { onTaskClick(task) },
                        onStatusChange = { newStatus ->
                            tasks = tasks.map {
                                if (it.id == task.id) it.copy(status = newStatus) else it
                            }
                        }
                    )
                }
            }
        }

        // FAB
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomEnd
        ) {
            FloatingActionButton(
                onClick = onNavigateToCreateTask,
                modifier = Modifier.padding(16.dp),
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar tarea")
            }
        }
    }
}

@Composable
fun StatsSection(tasks: List<Task>) {
    val completedToday = tasks.count {
        it.status == TaskStatus.COMPLETED &&
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(it.createdAt) ==
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
    val totalTasks = tasks.size
    val progressPercentage = if (totalTasks > 0) (completedToday * 100) / totalTasks else 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Progreso de Hoy",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "$completedToday de $totalTasks tareas completadas",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }
                Text(
                    text = "$progressPercentage%",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = progressPercentage / 100f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun FilterSection(
    selectedFilter: TaskStatus,
    onFilterChange: (TaskStatus) -> Unit,
    taskCounts: Map<TaskStatus, Int>
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TaskStatus.values().forEach { status ->
            val isSelected = selectedFilter == status
            val count = taskCounts[status] ?: 0

            FilterChip(
                onClick = { onFilterChange(status) },
                label = {
                    Text("${status.label} ($count)")
                },
                selected = isSelected,
                leadingIcon = {
                    Icon(
                        imageVector = status.icon,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun TaskCard(
    task: Task,
    onClick: () -> Unit,
    onStatusChange: (TaskStatus) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (task.description.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = task.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    color = task.priority.color.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = task.priority.label,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = task.priority.color,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (task.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    task.tags.take(3).forEach { tag ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = tag,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                task.dueDate?.let { dueDate ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = SimpleDateFormat("MMM dd", Locale.getDefault()).format(dueDate),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } ?: Spacer(modifier = Modifier.width(1.dp))

                IconButton(
                    onClick = {
                        val nextStatus = when (task.status) {
                            TaskStatus.TODO -> TaskStatus.IN_PROGRESS
                            TaskStatus.IN_PROGRESS -> TaskStatus.COMPLETED
                            TaskStatus.COMPLETED -> TaskStatus.TODO
                        }
                        onStatusChange(nextStatus)
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        task.status.icon,
                        contentDescription = "Cambiar estado",
                        modifier = Modifier.size(20.dp),
                        tint = when (task.status) {
                            TaskStatus.COMPLETED -> Color(0xFF4CAF50)
                            TaskStatus.IN_PROGRESS -> Color(0xFFFF9800)
                            TaskStatus.TODO -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyState(selectedFilter: TaskStatus) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            when (selectedFilter) {
                TaskStatus.TODO -> Icons.Default.Assignment
                TaskStatus.IN_PROGRESS -> Icons.Default.Schedule
                TaskStatus.COMPLETED -> Icons.Default.CheckCircle
            },
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = when (selectedFilter) {
                TaskStatus.TODO -> "No hay tareas pendientes"
                TaskStatus.IN_PROGRESS -> "No hay tareas en progreso"
                TaskStatus.COMPLETED -> "No has completado ninguna tarea"
            },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = when (selectedFilter) {
                TaskStatus.TODO -> "¡Crea tu primera tarea para comenzar!"
                TaskStatus.IN_PROGRESS -> "Mueve algunas tareas a progreso"
                TaskStatus.COMPLETED -> "¡Completa algunas tareas para verlas aquí!"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTaskScreen(
    onNavigateBack: () -> Unit = {},
    onSaveTask: (Task) -> Unit = {}
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var selectedStatus by remember { mutableStateOf(TaskStatus.TODO) }
    var dueDate by remember { mutableStateOf<Date?>(null) }
    var tags by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva Tarea") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            if (title.isNotBlank()) {
                                val newTask = Task(
                                    title = title.trim(),
                                    description = description.trim(),
                                    priority = selectedPriority,
                                    status = selectedStatus,
                                    dueDate = dueDate,
                                    tags = if (tags.isBlank()) emptyList()
                                    else tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                                )
                                onSaveTask(newTask)
                                onNavigateBack()
                            }
                        },
                        enabled = title.isNotBlank()
                    ) {
                        Text("Guardar", fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Título
            item {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título *") },
                    placeholder = { Text("Ej: Completar el informe mensual") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = {
                        Icon(Icons.Default.Title, contentDescription = null)
                    }
                )
            }

            // Descripción
            item {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción") },
                    placeholder = { Text("Añade más detalles sobre esta tarea...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                    leadingIcon = {
                        Icon(
                            Icons.Default.Description,
                            contentDescription = null,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                )
            }

            // Prioridad
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.PriorityHigh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Prioridad",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TaskPriority.values().forEach { priority ->
                                FilterChip(
                                    onClick = { selectedPriority = priority },
                                    label = { Text(priority.label) },
                                    selected = selectedPriority == priority,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = priority.color.copy(alpha = 0.2f),
                                        selectedLabelColor = priority.color
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Estado
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.TaskAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Estado",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TaskStatus.values().forEach { status ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { selectedStatus = status }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedStatus == status,
                                        onClick = { selectedStatus = status }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        status.icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(status.label)
                                }
                            }
                        }
                    }
                }
            }

            // Fecha de vencimiento
            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.DateRange, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Fecha de vencimiento",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            if (dueDate != null) {
                                IconButton(
                                    onClick = { dueDate = null }
                                ) {
                                    Icon(Icons.Default.Clear, contentDescription = "Limpiar fecha")
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                dueDate?.let {
                                    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(it)
                                } ?: "Seleccionar fecha"
                            )
                        }
                    }
                }
            }

            // Tags
            item {
                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Etiquetas") },
                    placeholder = { Text("trabajo, personal, urgente (separadas por comas)") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(Icons.Default.Label, contentDescription = null)
                    },
                    supportingText = {
                        Text("Separa las etiquetas con comas")
                    }
                )
            }
        }
    }

    // Date Picker (simplificado para el ejemplo)
    if (showDatePicker) {
        // Aquí normalmente usarías DatePickerDialog
        // Para este ejemplo, establecemos una fecha por defecto
        LaunchedEffect(Unit) {
            dueDate = Date(System.currentTimeMillis() + (24 * 60 * 60 * 1000)) // Mañana
            showDatePicker = false
        }
    }
}

// Datos de ejemplo
fun getSampleTasks(): List<Task> {
    return listOf(
        Task(
            title = "Completar el informe mensual",
            description = "Revisar todas las métricas del mes y preparar el informe para la junta directiva",
            priority = TaskPriority.HIGH,
            status = TaskStatus.IN_PROGRESS,
            dueDate = Date(System.currentTimeMillis() + (2 * 24 * 60 * 60 * 1000)),
            tags = listOf("trabajo", "informe", "urgente")
        ),
        Task(
            title = "Llamar al médico",
            description = "Agendar cita para el chequeo anual",
            priority = TaskPriority.MEDIUM,
            status = TaskStatus.TODO,
            tags = listOf("personal", "salud")
        ),
        Task(
            title = "Comprar víveres",
            description = "",
            priority = TaskPriority.LOW,
            status = TaskStatus.COMPLETED,
            tags = listOf("casa", "compras")
        ),
        Task(
            title = "Revisar código del proyecto",
            description = "Hacer code review del nuevo feature desarrollado por el equipo",
            priority = TaskPriority.HIGH,
            status = TaskStatus.TODO,
            dueDate = Date(System.currentTimeMillis() + (24 * 60 * 60 * 1000)),
            tags = listOf("trabajo", "desarrollo")
        )
    )
}