package com.example.smartlapor.ui.screens.admin

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartlapor.R
import com.example.smartlapor.data.model.AdminUserRequest
import com.example.smartlapor.data.model.User
import com.example.smartlapor.ui.theme.*
import com.example.smartlapor.ui.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageUserScreen(
    adminViewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by adminViewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<User?>(null) }
    var deletingUser by remember { mutableStateOf<User?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        adminViewModel.loadUsers()
    }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            adminViewModel.clearMessages()
        }
        if (!showFormDialog) {
            uiState.errorMessage?.let {
                snackbarHostState.showSnackbar(it)
                adminViewModel.clearMessages()
            }
        }
    }

    Scaffold(
        containerColor = CreamBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.admin_usr_title),
                        color = ForestGreenDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.admin_usr_back),
                            tint = ForestGreenDark
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CreamBackground)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingUser = null
                    showFormDialog = true
                },
                containerColor = ForestGreenDark,
                contentColor = PureWhite
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.admin_usr_add))
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
        ) {
            // Search Bar (REQ-USR-05)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    adminViewModel.loadUsers(it)
                },
                placeholder = { Text(stringResource(R.string.admin_usr_search_hint)) },
                leadingIcon = {
                    Icon(Icons.Outlined.Search, contentDescription = null, tint = TextSecondary)
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = PureWhite,
                    focusedBorderColor = ForestGreenPrimary,
                    unfocusedBorderColor = SageSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            if (!uiState.isLoading && uiState.users.isNotEmpty()) {
                Text(
                    text = "${uiState.users.size} Pengguna terdaftar",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ForestGreenDark)
                }
            } else if (uiState.users.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isBlank()) {
                            stringResource(R.string.admin_usr_empty)
                        } else {
                            stringResource(R.string.admin_usr_not_found)
                        },
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 88.dp)
                ) {
                    items(uiState.users, key = { it.id }) { user ->
                        UserItemCard(
                            user = user,
                            onEditClick = {
                                editingUser = user
                                showFormDialog = true
                            },
                            onDeleteClick = {
                                deletingUser = user
                            }
                        )
                    }
                }
            }
        }
    }

    // Dialog Tambah / Ubah Pengguna (REQ-USR-01 & REQ-USR-03)
    if (showFormDialog) {
        UserFormDialog(
            initialUser = editingUser,
            existingUsers = uiState.users,
            isSubmitting = uiState.isSubmitting,
            externalError = uiState.errorMessage,
            onClearError = { adminViewModel.clearMessages() },
            onDismiss = {
                adminViewModel.clearMessages()
                showFormDialog = false
            },
            onSubmit = { request ->
                val target = editingUser
                if (target == null) {
                    adminViewModel.createUser(request) {
                        showFormDialog = false
                    }
                } else {
                    adminViewModel.updateUser(target.id, request) {
                        showFormDialog = false
                    }
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus (REQ-USR-04)
    deletingUser?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingUser = null },
            title = { Text(stringResource(R.string.admin_usr_delete), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.admin_usr_delete_confirm, target.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        adminViewModel.deleteUser(target.id) {
                            deletingUser = null
                        }
                    }
                ) {
                    Text(
                        text = stringResource(R.string.admin_usr_btn_confirm_delete),
                        color = StatusRejectedText,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingUser = null }) {
                    Text(stringResource(R.string.admin_usr_btn_cancel), color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun UserItemCard(
    user: User,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isAdmin = user.role.equals("admin", ignoreCase = true)

    Surface(
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = SageSurface,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = ForestGreenDark,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = user.name,
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = if (isAdmin) StatusProgressBg else SageSurface,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (isAdmin) {
                                    stringResource(R.string.admin_usr_role_admin)
                                } else {
                                    stringResource(R.string.admin_usr_role_user)
                                },
                                color = if (isAdmin) StatusProgressText else ForestGreenDark,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = user.email,
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
            Row {
                IconButton(onClick = onEditClick, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.admin_usr_edit),
                        tint = ForestGreenPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDeleteClick, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.admin_usr_delete),
                        tint = StatusRejectedText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun UserFormDialog(
    initialUser: User?,
    existingUsers: List<User>,
    isSubmitting: Boolean,
    externalError: String? = null,
    onClearError: () -> Unit = {},
    onDismiss: () -> Unit,
    onSubmit: (AdminUserRequest) -> Unit
) {
    val errEmpty = stringResource(R.string.admin_usr_err_empty)
    val errEmailInvalid = stringResource(R.string.admin_usr_err_email_invalid)
    val errPasswordEmpty = stringResource(R.string.admin_usr_err_password_empty)
    val errPasswordRule = stringResource(R.string.admin_usr_err_password_rule)

    var name by remember { mutableStateOf(initialUser?.name ?: "") }
    var email by remember { mutableStateOf(initialUser?.email ?: "") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(initialUser?.role?.lowercase() ?: "user") }
    var localError by remember { mutableStateOf<String?>(null) }

    val lettersOnlyRegex = remember { Regex("^[a-zA-Z\\s]+$") }
    val multiSpaceRegex = remember { Regex("\\s+") }
    val passwordRuleRegex = remember { Regex("^(?=.*[A-Za-z])(?=.*\\d).{8,}$") }

    val isDuplicateEmail = remember(email, existingUsers, initialUser) {
        val cleaned = email.trim()
        existingUsers.any { usr ->
            usr.id != initialUser?.id && usr.email.trim().equals(cleaned, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialUser == null) {
                    stringResource(R.string.admin_usr_add)
                } else {
                    stringResource(R.string.admin_usr_edit)
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { input ->
                        val filtered = input.filter { ch -> ch.isLetter() || ch == ' ' }.take(50)
                        name = filtered
                        localError = if (filtered.length != input.length && input.any { !it.isLetter() && it != ' ' }) {
                            "Nama pengguna hanya boleh berisi huruf dan spasi."
                        } else {
                            null
                        }
                        onClearError()
                    },
                    label = { Text(stringResource(R.string.admin_usr_label_name)) },
                    supportingText = { Text("${name.length}/50 huruf (min. 3)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        localError = null
                        onClearError()
                    },
                    label = { Text(stringResource(R.string.admin_usr_label_email)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        localError = null
                        onClearError()
                    },
                    label = {
                        Text(
                            if (initialUser == null) {
                                stringResource(R.string.admin_usr_label_password)
                            } else {
                                stringResource(R.string.admin_usr_label_password_optional)
                            }
                        )
                    },
                    supportingText = {
                        Text(
                            if (initialUser == null) {
                                stringResource(R.string.admin_usr_password_support_new)
                            } else {
                                stringResource(R.string.admin_usr_password_support_edit)
                            }
                        )
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = stringResource(R.string.admin_usr_label_role),
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedRole == "user",
                        onClick = { selectedRole = "user" },
                        label = { Text(stringResource(R.string.admin_usr_role_user)) }
                    )
                    FilterChip(
                        selected = selectedRole == "admin",
                        onClick = { selectedRole = "admin" },
                        label = { Text(stringResource(R.string.admin_usr_role_admin)) }
                    )
                }
                val errMsg = localError ?: externalError
                if (!errMsg.isNullOrBlank()) {
                    Text(
                        text = errMsg,
                        color = StatusRejectedText,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanedName = name.trim().replace(multiSpaceRegex, " ")
                    val trimmedEmail = email.trim()
                    val unchanged = initialUser != null &&
                            cleanedName == initialUser.name.trim().replace(multiSpaceRegex, " ") &&
                            trimmedEmail.equals(initialUser.email.trim(), ignoreCase = true) &&
                            selectedRole == initialUser.role.lowercase() &&
                            password.isBlank()

                    when {
                        cleanedName.isBlank() || trimmedEmail.isBlank() -> {
                            localError = errEmpty
                        }
                        cleanedName.length < 3 -> {
                            localError = "Nama pengguna minimal 3 huruf."
                        }
                        !cleanedName.matches(lettersOnlyRegex) -> {
                            localError = "Nama pengguna hanya boleh berisi huruf dan spasi."
                        }
                        !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> {
                            localError = errEmailInvalid
                        }
                        isDuplicateEmail -> {
                            localError = "Email sudah terdaftar, gunakan email lain."
                        }
                        initialUser == null && password.isBlank() -> {
                            localError = errPasswordEmpty
                        }
                        password.isNotBlank() && !password.matches(passwordRuleRegex) -> {
                            localError = errPasswordRule
                        }
                        unchanged -> {
                            localError = "Belum ada perubahan data pengguna."
                        }
                        else -> {
                            onSubmit(
                                AdminUserRequest(
                                    name = cleanedName,
                                    email = trimmedEmail,
                                    password = password.takeIf { it.isNotBlank() },
                                    role = selectedRole
                                )
                            )
                        }
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreenDark)
            ) {
                Text(
                    if (isSubmitting) {
                        stringResource(R.string.admin_usr_btn_saving)
                    } else {
                        stringResource(R.string.admin_usr_btn_save)
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.admin_usr_btn_cancel), color = TextSecondary)
            }
        }
    )
}