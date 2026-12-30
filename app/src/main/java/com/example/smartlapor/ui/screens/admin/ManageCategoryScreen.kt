package com.example.smartlapor.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartlapor.R
import com.example.smartlapor.data.model.Category
import com.example.smartlapor.ui.theme.*
import com.example.smartlapor.ui.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageCategoryScreen(
    adminViewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by adminViewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var deletingCategory by remember { mutableStateOf<Category?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        adminViewModel.loadCategories()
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
                        text = stringResource(R.string.admin_cat_title),
                        color = ForestGreenDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.admin_cat_back),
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
                    editingCategory = null
                    showFormDialog = true
                },
                containerColor = ForestGreenDark,
                contentColor = PureWhite
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.admin_cat_add))
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    adminViewModel.loadCategories(it)
                },
                placeholder = { Text(stringResource(R.string.admin_cat_search_hint)) },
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

            if (!uiState.isLoading && uiState.categories.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.admin_cat_count, uiState.categories.size),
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
            } else if (uiState.categories.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (searchQuery.isNotBlank()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .background(SageSurface, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = ForestGreenDark,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = stringResource(R.string.admin_cat_not_found_title),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.admin_cat_not_found_desc, searchQuery),
                                fontSize = 13.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(90.dp)
                                    .background(SageSurface, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.FolderOpen,
                                    contentDescription = null,
                                    tint = ForestGreenDark,
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = stringResource(R.string.admin_cat_empty_title),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreenDark,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.admin_cat_empty_desc),
                                fontSize = 13.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = {
                                    editingCategory = null
                                    showFormDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreenDark),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.admin_cat_add),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 88.dp)
                ) {
                    items(uiState.categories, key = { it.id }) { category ->
                        CategoryItemCard(
                            category = category,
                            onEditClick = {
                                editingCategory = category
                                showFormDialog = true
                            },
                            onDeleteClick = {
                                deletingCategory = category
                            }
                        )
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        CategoryFormDialog(
            initialCategory = editingCategory,
            existingCategories = uiState.categories,
            isSubmitting = uiState.isSubmitting,
            externalError = uiState.errorMessage,
            onClearError = { adminViewModel.clearMessages() },
            onDismiss = {
                adminViewModel.clearMessages()
                showFormDialog = false
            },
            onSubmit = { name, description ->
                val target = editingCategory
                if (target == null) {
                    adminViewModel.createCategory(name, description) {
                        showFormDialog = false
                    }
                } else {
                    adminViewModel.updateCategory(target.id, name, description) {
                        showFormDialog = false
                    }
                }
            }
        )
    }

    deletingCategory?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingCategory = null },
            title = { Text(stringResource(R.string.admin_cat_delete), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.admin_cat_delete_confirm, target.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        adminViewModel.deleteCategory(target.id) {
                            deletingCategory = null
                        }
                    }
                ) {
                    Text(
                        text = stringResource(R.string.admin_cat_btn_confirm_delete),
                        color = StatusRejectedText,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingCategory = null }) {
                    Text(stringResource(R.string.admin_cat_btn_cancel), color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun CategoryItemCard(
    category: Category,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Surface(
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(SageSurface, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Category,
                    contentDescription = null,
                    tint = ForestGreenDark,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                if (!category.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = category.description,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 2
                    )
                }
            }
            Row {
                IconButton(onClick = onEditClick, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.admin_cat_edit),
                        tint = ForestGreenPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDeleteClick, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.admin_cat_delete),
                        tint = StatusRejectedText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryFormDialog(
    initialCategory: Category?,
    existingCategories: List<Category>,
    isSubmitting: Boolean,
    externalError: String? = null,
    onClearError: () -> Unit = {},
    onDismiss: () -> Unit,
    onSubmit: (name: String, description: String?) -> Unit
) {
    val errNameEmpty = stringResource(R.string.admin_cat_err_name_empty)
    val errNameChars = stringResource(R.string.admin_cat_err_name_chars)
    val errNameMin = stringResource(R.string.admin_cat_err_name_min)
    val errNameDup = stringResource(R.string.admin_cat_err_name_dup)
    val errDescMin = stringResource(R.string.admin_cat_err_desc_min)
    val errUnchanged = stringResource(R.string.admin_cat_err_unchanged)

    var name by remember { mutableStateOf(initialCategory?.name ?: "") }
    var description by remember { mutableStateOf(initialCategory?.description ?: "") }
    var localError by remember { mutableStateOf<String?>(null) }

    val lettersOnlyRegex = remember { Regex("^[a-zA-Z\\s]+$") }
    val multiSpaceRegex = remember { Regex("\\s+") }

    val isNameValid = remember(name) {
        val cleaned = name.trim().replace(multiSpaceRegex, " ")
        cleaned.length in 3..50 && cleaned.matches(lettersOnlyRegex)
    }
    val isDuplicateName = remember(name, existingCategories, initialCategory) {
        val cleaned = name.trim().replace(multiSpaceRegex, " ")
        existingCategories.any { cat ->
            cat.id != initialCategory?.id &&
                    cat.name.trim().replace(multiSpaceRegex, " ").equals(cleaned, ignoreCase = true)
        }
    }
    val isDescValid = remember(description) {
        val cleanedDesc = description.trim().replace(multiSpaceRegex, " ")
        cleanedDesc.isEmpty() || cleanedDesc.length in 5..250
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialCategory == null) {
                    stringResource(R.string.admin_cat_add)
                } else {
                    stringResource(R.string.admin_cat_edit)
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { input ->
                        val filtered = input.filter { ch -> ch.isLetter() || ch == ' ' }.take(50)
                        name = filtered
                        localError = if (filtered.length != input.length && input.any { !it.isLetter() && it != ' ' }) {
                            errNameChars
                        } else {
                            null
                        }
                        onClearError()
                    },
                    label = { Text(stringResource(R.string.admin_cat_label_name)) },
                    supportingText = { Text(stringResource(R.string.admin_cat_name_support, name.length)) },
                    singleLine = true,
                    isError = localError != null && (!isNameValid || isDuplicateName),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { input ->
                        if (input.length <= 250) {
                            description = input
                            localError = null
                            onClearError()
                        }
                    },
                    label = { Text(stringResource(R.string.admin_cat_label_desc)) },
                    supportingText = { Text(stringResource(R.string.admin_cat_desc_support, description.length)) },
                    minLines = 2,
                    maxLines = 4,
                    isError = localError != null && !isDescValid,
                    modifier = Modifier.fillMaxWidth()
                )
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
                    val cleanedDesc = description.trim().replace(multiSpaceRegex, " ")
                    val unchanged = initialCategory != null &&
                            cleanedName == initialCategory.name.trim().replace(multiSpaceRegex, " ") &&
                            cleanedDesc == (initialCategory.description ?: "").trim().replace(multiSpaceRegex, " ")

                    when {
                        cleanedName.isBlank() -> {
                            localError = errNameEmpty
                        }
                        cleanedName.length < 3 -> {
                            localError = errNameMin
                        }
                        !cleanedName.matches(lettersOnlyRegex) -> {
                            localError = errNameChars
                        }
                        isDuplicateName -> {
                            localError = errNameDup
                        }
                        cleanedDesc.isNotEmpty() && cleanedDesc.length < 5 -> {
                            localError = errDescMin
                        }
                        unchanged -> {
                            localError = errUnchanged
                        }
                        else -> {
                            onSubmit(cleanedName, cleanedDesc.takeIf { it.isNotBlank() })
                        }
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreenDark)
            ) {
                Text(
                    if (isSubmitting) {
                        stringResource(R.string.admin_cat_btn_saving)
                    } else {
                        stringResource(R.string.admin_cat_btn_save)
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.admin_cat_btn_cancel), color = TextSecondary)
            }
        }
    )
}