package com.example.cherryadvicesui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.UUID

/**
 * Data model for an Advice.
 * Each advice has a unique ID and text content.
 */
data class Advice(val id: String = UUID.randomUUID().toString(), val content: String)

/**
 * Data model for a Category Folder.
 * Holds a list of [Advice] objects.
 */
data class Folder(val id: String = UUID.randomUUID().toString(), val name: String, val advices: List<Advice> = emptyList())

/**
 * Main Composable for the Advice section.
 * Manages the state of folders and navigation between list and detail views.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdviceScreen() {
    // Initial state with some default categories
    var folders by remember { mutableStateOf(listOf(
        Folder(name = "DSA"),
        Folder(name = "Internship"),
        Folder(name = "CGPA")
    )) }
    
    // Tracks which folder is currently open. null means we are on the home screen.
    var selectedFolderId by remember { mutableStateOf<String?>(null) }
    
    // Dialog state for creating new folders
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }

    // Derive the currently selected folder object from the ID
    val selectedFolder = folders.find { it.id == selectedFolderId }

    if (selectedFolderId == null) {
        // HOME SCREEN: Displays the list of folders (Categories)
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Advices", fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                // "Create New Folder" card at the top
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clickable { showCreateFolderDialog = true },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                        Spacer(Modifier.width(8.dp))
                        Text("Create New Category Folder", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

                Text(
                    text = "Saved Categories",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.primary
                )

                // LIST OF FOLDERS (READ and DELETE folder functionality)
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(folders) { _, folder ->
                        ListItem(
                            headlineContent = { Text(folder.name, fontWeight = FontWeight.SemiBold) },
                            supportingContent = { Text("${folder.advices.size} advices saved") },
                            leadingContent = { 
                                // Simple icon with the first letter of the category
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(folder.name.take(1).uppercase())
                                    }
                                }
                            },
                            trailingContent = {
                                // DELETE FOLDER functionality
                                IconButton(onClick = {
                                    folders = folders.filter { it.id != folder.id }
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Folder")
                                }
                            },
                            modifier = Modifier.clickable { selectedFolderId = folder.id }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    }
                }
            }
        }
    } else if (selectedFolder != null) {
        // FOLDER DETAIL SCREEN: Manage advices inside a specific folder
        FolderDetailScreen(
            folder = selectedFolder,
            onBack = { selectedFolderId = null },
            onUpdateFolder = { updatedFolder ->
                // Updates the main list when an advice is added, edited, or deleted
                folders = folders.map { 
                    if (it.id == updatedFolder.id) updatedFolder else it
                }
            }
        )
    }

    // DIALOG: Create Folder (CREATE functionality)
    if (showCreateFolderDialog) {
        AlertDialog(
            onDismissRequest = { showCreateFolderDialog = false },
            title = { Text("Create New Category") },
            text = {
                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    label = { Text("Folder Name (e.g. DSA, Internship)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (newFolderName.isNotBlank()) {
                        folders = folders + Folder(name = newFolderName)
                        newFolderName = ""
                        showCreateFolderDialog = false
                    }
                }) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFolderDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Screen displaying the advices inside a selected folder.
 * Provides CREATE, READ, UPDATE, and DELETE for advices.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderDetailScreen(
    folder: Folder,
    onBack: () -> Unit,
    onUpdateFolder: (Folder) -> Unit
) {
    var adviceText by remember { mutableStateOf("") }
    
    // Tracks if we are currently editing an existing advice.
    // If null, we are in "Add New" mode.
    var editingAdviceId by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(folder.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Text(
                text = if (editingAdviceId == null) "Add new advice for ${folder.name}:" else "Update advice:",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            // Input for both ADD and UPDATE
            OutlinedTextField(
                value = adviceText,
                onValueChange = { adviceText = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Type your advice here...") },
                minLines = 4
            )
            
            Row(modifier = Modifier.align(Alignment.End).padding(top = 8.dp)) {
                if (editingAdviceId != null) {
                    TextButton(onClick = {
                        editingAdviceId = null
                        adviceText = ""
                    }) {
                        Text("Cancel")
                    }
                    Spacer(Modifier.width(8.dp))
                }
                
                Button(
                    onClick = {
                        if (adviceText.isNotBlank()) {
                            if (editingAdviceId == null) {
                                // CREATE: Add a new advice to the list
                                val newAdvice = Advice(content = adviceText)
                                onUpdateFolder(folder.copy(advices = folder.advices + newAdvice))
                            } else {
                                // UPDATE: Modify an existing advice content
                                val updatedAdvices = folder.advices.map {
                                    if (it.id == editingAdviceId) it.copy(content = adviceText) else it
                                }
                                onUpdateFolder(folder.copy(advices = updatedAdvices))
                                editingAdviceId = null
                            }
                            adviceText = ""
                        }
                    }
                ) {
                    Text(if (editingAdviceId == null) "Save Advice" else "Update Advice")
                }
            }

            Spacer(Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(Modifier.height(16.dp))
            
            Text(
                text = "Saved Advices", 
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(Modifier.height(8.dp))

            if (folder.advices.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No advices saved yet.", color = MaterialTheme.colorScheme.outline)
                }
            } else {
                // READ: Displaying the list of saved advices
                LazyColumn {
                    itemsIndexed(folder.advices) { _, advice ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = advice.content,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    // UPDATE functionality - loads data into the top TextField
                                    IconButton(onClick = {
                                        editingAdviceId = advice.id
                                        adviceText = advice.content
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(20.dp))
                                    }
                                    // DELETE functionality for specific advice
                                    IconButton(onClick = {
                                        val updatedAdvices = folder.advices.filter { it.id != advice.id }
                                        onUpdateFolder(folder.copy(advices = updatedAdvices))
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
