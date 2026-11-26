package com.devdesk.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.room.withTransaction
import com.devdesk.data.*
import com.devdesk.widget.DevDeskWidget
import kotlinx.coroutines.launch
import androidx.glance.appwidget.updateAll

private val commandCategories = listOf(
    "Flutter", "React Native", "Swift", "Kotlin", "Git",
    "Python", "C++", "C", "Java", "JavaScript"
)

private enum class AppTab(val label: String) {
    Commands("Commands"), Projects("Projects"), Snippets("Snippets"), Settings("Settings")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevDeskApp(
    database: AppDatabase,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit
) {
    DevDeskTheme(darkMode) {
        var selectedTab by remember { mutableStateOf(AppTab.Commands) }
        val dao = database.dao()
        val appContext = LocalContext.current
        val scope = rememberCoroutineScope()
        val commands by dao.observeCommands().collectAsState(initial = emptyList())
        val projects by dao.observeProjects().collectAsState(initial = emptyList())
        val snippets by dao.observeSnippets().collectAsState(initial = emptyList())

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("DevDesk", fontWeight = FontWeight.Bold)
                            Text("Developer Command Center", style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    actions = {
                        Icon(Icons.Default.Code, contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 16.dp))
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    AppTab.values().forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = {
                                Icon(
                                    when (tab) {
                                        AppTab.Commands -> Icons.Default.Terminal
                                        AppTab.Projects -> Icons.Default.Folder
                                        AppTab.Snippets -> Icons.Default.DataObject
                                        AppTab.Settings -> Icons.Default.Settings
                                    }, contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        ) { padding ->
            when (selectedTab) {
                AppTab.Commands -> CommandsScreen(
                    Modifier.padding(padding), commands,
                    onSave = { item ->
                        scope.launch {
                            if (item.id == 0L) dao.insertCommand(item) else dao.updateCommand(item)
                            DevDeskWidget().updateAll(appContext)
                        }
                    },
                    onDelete = { item ->
                        scope.launch { dao.deleteCommand(item); DevDeskWidget().updateAll(appContext) }
                    },
                    onFavorite = { item ->
                        scope.launch { dao.updateCommand(item.copy(favorite = !item.favorite)); DevDeskWidget().updateAll(appContext) }
                    }
                )
                AppTab.Projects -> SimpleRecordsScreen(
                    Modifier.padding(padding), "Projects", projects.map {
                        Triple(it.id, it.name, "${it.technology}\n${it.notes}")
                    },
                    onSave = { title, detail, id ->
                        scope.launch {
                            val parts = detail.split("\n", limit = 2)
                            val item = ProjectEntity(id, title, parts.firstOrNull().orEmpty(), parts.getOrNull(1).orEmpty())
                            if (id == 0L) dao.insertProject(item) else dao.updateProject(item)
                        }
                    },
                    onDelete = { id -> scope.launch { projects.firstOrNull { it.id == id }?.let { dao.deleteProject(it) } } },
                    firstHint = "Project name", secondHint = "Technology (first line), then notes"
                )
                AppTab.Snippets -> SimpleRecordsScreen(
                    Modifier.padding(padding), "Snippets", snippets.map {
                        Triple(it.id, it.title, "${it.language}\n${it.code}")
                    },
                    onSave = { title, detail, id ->
                        scope.launch {
                            val parts = detail.split("\n", limit = 2)
                            val item = SnippetEntity(id, title, parts.firstOrNull().orEmpty(), parts.getOrNull(1).orEmpty())
                            if (id == 0L) dao.insertSnippet(item) else dao.updateSnippet(item)
                        }
                    },
                    onDelete = { id -> scope.launch { snippets.firstOrNull { it.id == id }?.let { dao.deleteSnippet(it) } } },
                    firstHint = "Snippet title", secondHint = "Language (first line), then code"
                )
                AppTab.Settings -> SettingsScreen(
                    Modifier.padding(padding), darkMode, onDarkModeChange
                )
            }
        }
    }
}

@Composable
private fun CommandsScreen(
    modifier: Modifier,
    commands: List<CommandEntity>,
    onSave: (CommandEntity) -> Unit,
    onDelete: (CommandEntity) -> Unit,
    onFavorite: (CommandEntity) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var editing by remember { mutableStateOf<CommandEntity?>(null) }
    val filtered = commands.filter {
        (selectedCategory == "All" || it.category == selectedCategory) &&
            (it.title.contains(search, true) || it.command.contains(search, true) ||
                it.category.contains(search, true) || it.description.contains(search, true))
    }

    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("${commands.size} saved commands", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold)
                Text("Keep your frequently used commands close.", color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
            }
            FilledTonalButton(onClick = { editing = CommandEntity(title = "", command = "", category = "Kotlin") }) {
                Icon(Icons.Default.Add, null)
                Spacer(Modifier.width(4.dp))
                Text("Add")
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = search, onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, null) },
            placeholder = { Text("Search commands") }
        )
        Spacer(Modifier.height(8.dp))
        ScrollableTabRow(selectedTabIndex = (listOf("All") + commandCategories).indexOf(selectedCategory),
            edgePadding = 0.dp) {
            (listOf("All") + commandCategories).forEach { category ->
                Tab(selected = selectedCategory == category, onClick = { selectedCategory = category },
                    text = { Text(category) })
            }
        }
        Spacer(Modifier.height(8.dp))
        if (filtered.isEmpty()) {
            EmptyState("No commands yet", "Add a command to start building your personal developer toolbox.")
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { item ->
                    CommandCard(item, onEdit = { editing = item },
                        onDelete = { onDelete(item) }, onFavorite = { onFavorite(item) })
                }
            }
        }
    }
    editing?.let { item ->
        CommandDialog(item, onDismiss = { editing = null }, onSave = {
            onSave(it); editing = null
        })
    }
}

@Composable
private fun CommandCard(
    item: CommandEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onFavorite: () -> Unit
) {
    val context = LocalContext.current
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface
    )) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(item.category, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                }
                IconButton(onClick = onFavorite) {
                    Icon(if (item.favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit") }
                IconButton(onClick = onDelete) { Icon(Icons.Default.DeleteOutline, contentDescription = "Delete") }
            }
            if (item.description.isNotBlank()) {
                Text(item.description, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
            }
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp)) {
                SelectionContainer {
                    Text(item.command, Modifier.fillMaxWidth().padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("DevDesk command", item.command))
                    Toast.makeText(context, "Command copied", Toast.LENGTH_SHORT).show()
                }) {
                    Icon(Icons.Default.ContentCopy, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Copy command")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommandDialog(
    item: CommandEntity,
    onDismiss: () -> Unit,
    onSave: (CommandEntity) -> Unit
) {
    var title by remember(item.id) { mutableStateOf(item.title) }
    var command by remember(item.id) { mutableStateOf(item.command) }
    var category by remember(item.id) { mutableStateOf(item.category) }
    var description by remember(item.id) { mutableStateOf(item.description) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (item.id == 0L) "New command" else "Edit command") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true)
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(category, {}, readOnly = true, label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth())
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        commandCategories.forEach { option ->
                            DropdownMenuItem(text = { Text(option) }, onClick = {
                                category = option; expanded = false
                            })
                        }
                    }
                }
                OutlinedTextField(description, { description = it }, label = { Text("Description (optional)") })
                OutlinedTextField(command, { command = it }, label = { Text("Command") },
                    minLines = 3, maxLines = 6)
            }
        },
        confirmButton = {
            Button(enabled = title.isNotBlank() && command.isNotBlank(), onClick = {
                onSave(item.copy(title = title.trim(), command = command.trim(),
                    category = category, description = description.trim()))
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun SimpleRecordsScreen(
    modifier: Modifier,
    heading: String,
    records: List<Triple<Long, String, String>>,
    onSave: (String, String, Long) -> Unit,
    onDelete: (Long) -> Unit,
    firstHint: String,
    secondHint: String
) {
    var dialog by remember { mutableStateOf<Triple<Long, String, String>?>(null) }
    Column(modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(heading, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f))
            Button(onClick = { dialog = Triple(0L, "", "") }) {
                Icon(Icons.Default.Add, null); Spacer(Modifier.width(4.dp)); Text("Add")
            }
        }
        Spacer(Modifier.height(12.dp))
        if (records.isEmpty()) EmptyState("Nothing saved yet", "Tap Add to create your first entry.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(records, key = { it.first }) { record ->
                Card {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(record.second, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                            IconButton(onClick = { dialog = record }) { Icon(Icons.Default.Edit, null) }
                            IconButton(onClick = { onDelete(record.first) }) { Icon(Icons.Default.DeleteOutline, null) }
                        }
                        Text(record.third, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
    dialog?.let { record ->
        var title by remember(record) { mutableStateOf(record.second) }
        var detail by remember(record) { mutableStateOf(record.third) }
        AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(if (record.first == 0L) "Add $heading" else "Edit $heading") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text(firstHint) })
                    OutlinedTextField(detail, { detail = it }, label = { Text(secondHint) },
                        minLines = 4, maxLines = 8)
                }
            },
            confirmButton = {
                Button(enabled = title.isNotBlank() && detail.isNotBlank(), onClick = {
                    onSave(title.trim(), detail, record.first); dialog = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { dialog = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SettingsScreen(
    modifier: Modifier,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit
) {
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Card {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Dark mode", fontWeight = FontWeight.SemiBold)
                    Text("Use the dark appearance throughout DevDesk.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = darkMode, onCheckedChange = onDarkModeChange)
            }
        }
        Card {
            Column(Modifier.padding(16.dp)) {
                Text("About DevDesk", fontWeight = FontWeight.SemiBold)
                Text("A local-first developer command center. Your commands, projects, and snippets stay on this device.",
                    style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Text("Version 1.0.0", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun EmptyState(title: String, message: String) {
    Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Terminal, null, tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(42.dp))
            Spacer(Modifier.height(10.dp))
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(message, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
