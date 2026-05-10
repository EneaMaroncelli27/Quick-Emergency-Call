package com.quickcall.ui

import android.app.Activity
import android.content.Intent
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quickcall.data.Contact
import com.quickcall.data.ContactsRepository
import kotlinx.coroutines.launch

private data class Strings(
    val subtitle: String,
    val contactLabel: String,
    val nameLabel: String,
    val phoneLabel: String,
    val importCd: String,
    val removeCd: String,
    val addContact: String,
    val errorEmpty: String,
    val saveButton: String,
) {
    companion object {
        val EN = Strings(
            subtitle    = "These numbers will appear as call buttons on your lock screen.",
            contactLabel = "Contact",
            nameLabel   = "Name",
            phoneLabel  = "Phone number",
            importCd    = "Import from contacts",
            removeCd    = "Remove contact",
            addContact  = "Add another contact",
            errorEmpty  = "All number fields must be filled in.",
            saveButton  = "Save & Activate",
        )
        val IT = Strings(
            subtitle    = "Questi numeri appariranno come pulsanti di chiamata nella schermata di blocco.",
            contactLabel = "Contatto",
            nameLabel   = "Nome",
            phoneLabel  = "Numero di telefono",
            importCd    = "Importa dai contatti",
            removeCd    = "Rimuovi contatto",
            addContact  = "Aggiungi un altro contatto",
            errorEmpty  = "Tutti i campi numero devono essere compilati.",
            saveButton  = "Salva e Attiva",
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(repository: ContactsRepository, onSaved: () -> Unit) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val storedContacts by repository.contacts.collectAsStateWithLifecycle(initialValue = emptyList())

    var language by remember { mutableStateOf("en") }
    val strings = if (language == "en") Strings.EN else Strings.IT

    var contacts by remember(storedContacts) {
        mutableStateOf(storedContacts.ifEmpty { listOf(Contact("", "")) })
    }
    var error by remember { mutableStateOf("") }
    var pickerTargetIndex by remember { mutableStateOf(-1) }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && pickerTargetIndex >= 0) {
            result.data?.data?.let { uri ->
                context.contentResolver.query(
                    uri,
                    arrayOf(
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        ContactsContract.CommonDataKinds.Phone.NUMBER
                    ),
                    null, null, null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val name   = cursor.getString(0).orEmpty()
                        val number = cursor.getString(1).orEmpty()
                        contacts = contacts.toMutableList().also {
                            it[pickerTargetIndex] = Contact(name, number)
                        }
                        error = ""
                    }
                }
            }
            pickerTargetIndex = -1
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Quick Call",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                actions = {
                    TextButton(onClick = { language = if (language == "en") "it" else "en" }) {
                        Text(
                            text = if (language == "en") "🇮🇹" else "🇬🇧",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            Text(
                strings.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Spacer(Modifier.height(16.dp))

            LazyColumn(modifier = Modifier.weight(1f)) {
                itemsIndexed(contacts) { index, contact ->
                    ContactCard(
                        contact = contact,
                        index = index + 1,
                        strings = strings,
                        onContactChange = { updated ->
                            contacts = contacts.toMutableList().also { it[index] = updated }
                            error = ""
                        },
                        onPickFromContacts = {
                            pickerTargetIndex = index
                            contactPickerLauncher.launch(
                                Intent(
                                    Intent.ACTION_PICK,
                                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI
                                )
                            )
                        },
                        onDelete = if (contacts.size > 1) {
                            { contacts = contacts.toMutableList().also { it.removeAt(index) } }
                        } else null
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }

            if (contacts.size < 3) {
                OutlinedButton(
                    onClick = { contacts = contacts + Contact("", "") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.addContact, style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.height(8.dp))
            }

            if (error.isNotEmpty()) {
                Text(
                    error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            Button(
                onClick = {
                    if (contacts.any { it.number.isBlank() }) {
                        error = strings.errorEmpty
                        return@Button
                    }
                    error = ""
                    scope.launch {
                        repository.save(contacts)
                        onSaved()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(strings.saveButton, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ContactCard(
    contact: Contact,
    index: Int,
    strings: Strings,
    onContactChange: (Contact) -> Unit,
    onPickFromContacts: () -> Unit,
    onDelete: (() -> Unit)?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${strings.contactLabel} $index",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = contact.name,
                    onValueChange = { onContactChange(contact.copy(name = it)) },
                    label = { Text(strings.nameLabel) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = contact.number,
                    onValueChange = { onContactChange(contact.copy(number = it)) },
                    label = { Text(strings.phoneLabel) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    textStyle = MaterialTheme.typography.bodyLarge
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onPickFromContacts,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = strings.importCd,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                if (onDelete != null) {
                    Spacer(Modifier.height(4.dp))
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "${strings.removeCd} $index",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}
