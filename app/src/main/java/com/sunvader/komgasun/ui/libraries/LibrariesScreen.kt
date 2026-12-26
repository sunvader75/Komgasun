package com.sunvader.komgasun.ui.libraries

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sunvader.komgasun.R
import com.sunvader.komgasun.data.model.BookDto
import com.sunvader.komgasun.data.model.LibraryDto
import com.sunvader.komgasun.data.model.ServerType
import com.sunvader.komgasun.data.model.matchesFilters
import com.sunvader.komgasun.ui.books.BookGridItem
import com.sunvader.komgasun.ui.common.EditorialBookmarkMark
import com.sunvader.komgasun.ui.common.EditorialLayoutMode
import com.sunvader.komgasun.ui.common.EditorialResumeCard
import com.sunvader.komgasun.ui.common.EditorialSectionHeader
import com.sunvader.komgasun.ui.common.EmptyView
import com.sunvader.komgasun.ui.common.ErrorView
import com.sunvader.komgasun.ui.common.FilterChipsRow
import com.sunvader.komgasun.ui.common.LoadingView
import com.sunvader.komgasun.ui.common.ServerSwitchDialog
import com.sunvader.komgasun.ui.common.editorialDeskColumns
import com.sunvader.komgasun.ui.series.SeriesGridItem
import com.sunvader.komgasun.ui.series.SeriesScreen
import kotlinx.coroutines.launch

private enum class CompactHomeTab(
    val label: String,
    val icon: ImageVector
) {
    HOME("Inicio", Icons.Default.Home),
    LIBRARIES("Bibliotecas", Icons.Default.CollectionsBookmark),
    SEARCH("Buscar", Icons.Default.Search)
}

/**
 * Presenta las bibliotecas filtradas y las lecturas en curso con estados de carga/error separados.
 * En tablets (>= 840dp) muestra una distribución maestro-detalle con carril lateral permanente;
 * en móviles (< 840dp) muestra una distribución editorial de una mano con barra inferior.
 * Recoge el estado con el ciclo de vida y actualiza las lecturas al reanudarse.
 * Confirma las operaciones destructivas y muestra sus resultados; delega la sesión y las URL
 * en el ViewModel. [onLogout] se ejecuta tras cerrar sesión, [onLibraryClick] entrega ID y nombre
 * y [onBookClick] entrega el libro seleccionado para que el contenedor elija el lector.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibrariesScreen(
    onLibraryClick: (libraryId: String, libraryName: String) -> Unit,
    onLogout: () -> Unit,
    onBookClick: (BookDto) -> Unit,
    onSeriesClick: (seriesId: String, seriesTitle: String, libraryId: String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier,
    viewModel: LibrariesViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val filteredLibraries = state.libraries.filter { it.matchesFilters(state.selectedFilters) }
    val filteredSearchSeries = state.searchSeriesResults.filter { it.matchesFilters(state.selectedFilters) }
    val filteredSearchBooks = state.searchBookResults.filter { it.matchesFilters(state.selectedFilters) }
    val isSearchActive = state.searchQuery.isNotBlank()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LifecycleResumeEffect(Unit) {
        viewModel.loadInProgressBooks()
        onPauseOrDispose { }
    }

    var bookToDelete by remember { mutableStateOf<BookDto?>(null) }
    var libraryToEmptyTrash by remember { mutableStateOf<LibraryDto?>(null) }
    var showEmptyAllDialog by remember { mutableStateOf(false) }
    var showServerDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var selectedLibraryId by rememberSaveable { mutableStateOf<String?>(null) }
    var compactTab by rememberSaveable { mutableStateOf(CompactHomeTab.HOME) }

    val selectedLibrary = remember(state.libraries, selectedLibraryId) {
        state.libraries.firstOrNull { it.id == selectedLibraryId }
    }

    val handleReadStatusClick: (BookDto, Boolean) -> Unit = { book, completed ->
        viewModel.setBookReadStatus(book, completed) { result ->
            scope.launch {
                snackbarHostState.showSnackbar(
                    if (result.isSuccess) "Estado sincronizado con Komga"
                    else "No se pudo sincronizar: ${result.exceptionOrNull()?.localizedMessage}"
                )
            }
        }
    }

    if (bookToDelete != null) {
        val target = bookToDelete!!
        val title = target.metadata.title.ifBlank { target.name }
        AlertDialog(
            onDismissRequest = { bookToDelete = null },
            title = { Text(stringResource(R.string.delete_file)) },
            text = {
                Text("¿Eliminar archivo de '$title'? Esta acción eliminará físicamente el archivo del cómic del servidor. Quedará como no disponible hasta vaciar la papelera.")
            },
            confirmButton = {
                TextButton(
                    enabled = target.id !in state.updatingBooks,
                    onClick = {
                        bookToDelete = null
                        viewModel.deleteBook(target.id) { res ->
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (res.isSuccess) "Archivo de '$title' eliminado"
                                    else "Error al eliminar: ${res.exceptionOrNull()?.localizedMessage}"
                                )
                            }
                        }
                    }
                ) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { bookToDelete = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showServerDialog) {
        ServerSwitchDialog(
            activeServerType = state.activeServerType,
            localUrl = state.localUrl,
            remoteUrl = state.remoteUrl,
            onDismiss = { showServerDialog = false },
            onSwitchServer = { targetType ->
                showServerDialog = false
                viewModel.switchServer(targetType) { res ->
                    scope.launch {
                        if (res.isSuccess) {
                            val url = res.getOrNull().orEmpty()
                            snackbarHostState.showSnackbar("Cambiado a ${targetType.label}: $url")
                        } else {
                            snackbarHostState.showSnackbar("Error al cambiar: ${res.exceptionOrNull()?.localizedMessage}")
                        }
                    }
                }
            },
            onSaveUrls = { local, remote, active ->
                viewModel.saveServerUrls(local, remote, active) {
                    scope.launch {
                        snackbarHostState.showSnackbar("Direcciones de servidor guardadas")
                    }
                }
            }
        )
    }

    if (libraryToEmptyTrash != null) {
        val target = libraryToEmptyTrash!!
        AlertDialog(
            onDismissRequest = { libraryToEmptyTrash = null },
            title = { Text(stringResource(R.string.empty_trash)) },
            text = {
                Text("¿Vaciar papelera de la biblioteca '${target.name}'? Se eliminarán definitivamente de la base de datos de Komga todos los elementos marcados como no disponibles.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        libraryToEmptyTrash = null
                        viewModel.emptyTrash(target.id) { res ->
                            scope.launch {
                                if (res.isSuccess) {
                                    snackbarHostState.showSnackbar("Papelera de '${target.name}' vaciada")
                                } else {
                                    snackbarHostState.showSnackbar("Error al vaciar: ${res.exceptionOrNull()?.localizedMessage}")
                                }
                            }
                        }
                    }
                ) {
                    Text(stringResource(R.string.empty_trash), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { libraryToEmptyTrash = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showEmptyAllDialog) {
        AlertDialog(
            onDismissRequest = { showEmptyAllDialog = false },
            title = { Text(stringResource(R.string.empty_trash_all)) },
            text = {
                Text("¿Vaciar la papelera de todas las bibliotecas? Se purgarán permanentemente de la base de datos todos los elementos eliminados o no disponibles.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showEmptyAllDialog = false
                        viewModel.emptyTrashAll { res ->
                            scope.launch {
                                if (res.isSuccess) {
                                    snackbarHostState.showSnackbar("Todas las papeleras fueron vaciadas")
                                } else {
                                    snackbarHostState.showSnackbar("Error al vaciar: ${res.exceptionOrNull()?.localizedMessage}")
                                }
                            }
                        }
                    }
                ) {
                    Text(stringResource(R.string.empty_trash), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmptyAllDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(stringResource(R.string.logout)) },
            text = {
                Text("¿Cerrar la sesión actual en Komgasun?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout(onLogout)
                    }
                ) {
                    Text(stringResource(R.string.logout), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val totalWidthDp = maxWidth.value.toInt()
        val layoutMode = EditorialLayoutMode.fromWidthDp(totalWidthDp)

        if (layoutMode == EditorialLayoutMode.EXPANDED) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    // Permanent left editorial rail
                    EditorialTabletRail(
                        libraries = state.libraries,
                        selectedLibraryId = selectedLibrary?.id,
                        activeServerType = state.activeServerType,
                        activeUrl = state.activeUrl,
                        onSelectAllLibraries = { selectedLibraryId = null },
                        onSelectLibrary = { selectedLibraryId = it.id },
                        onOpenServerDialog = { showServerDialog = true },
                        onSync = {
                            viewModel.loadLibraries()
                            viewModel.loadInProgressBooks()
                        },
                        onEmptyAllTrash = { showEmptyAllDialog = true },
                        onLogoutClick = { showLogoutDialog = true }
                    )

                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Right detail pane
                    val detailWidthDp = (totalWidthDp - 257).coerceAtLeast(320)
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        if (selectedLibrary != null) {
                            SeriesScreen(
                                libraryId = selectedLibrary.id,
                                libraryName = selectedLibrary.name,
                                onSeriesClick = { id, title ->
                                    onSeriesClick(id, title, selectedLibrary.id)
                                },
                                onBack = { selectedLibraryId = null },
                                showTopBar = false
                            )
                        } else {
                            Column(modifier = Modifier.fillMaxSize()) {
                                EditorialSearchField(
                                    query = state.searchQuery,
                                    onQueryChange = viewModel::updateSearchQuery,
                                    onClear = viewModel::clearSearch,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 12.dp)
                                )

                                FilterChipsRow(
                                    selectedFilters = state.selectedFilters,
                                    onToggleFilter = viewModel::toggleFilter,
                                    onClearFilters = viewModel::clearFilters,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )

                                when {
                                    isSearchActive && state.isSearching -> {
                                        LoadingView(modifier = Modifier.weight(1f))
                                    }
                                    isSearchActive && state.searchError != null -> {
                                        ErrorView(
                                            message = state.searchError.orEmpty(),
                                            onRetry = { viewModel.updateSearchQuery(state.searchQuery) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    isSearchActive -> {
                                        SearchResultsContent(
                                            query = state.searchQuery,
                                            seriesResults = filteredSearchSeries,
                                            bookResults = filteredSearchBooks,
                                            activeUrl = state.activeUrl,
                                            updatingBooks = state.updatingBooks,
                                            onSeriesClick = onSeriesClick,
                                            onBookClick = onBookClick,
                                            onReadStatusClick = handleReadStatusClick,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    state.isLoading -> {
                                        LoadingView(modifier = Modifier.weight(1f))
                                    }
                                    state.errorMessage != null -> {
                                        ErrorView(
                                            message = state.errorMessage.orEmpty(),
                                            onRetry = viewModel::loadLibraries,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    else -> {
                                        val deskCols = editorialDeskColumns(detailWidthDp)
                                        LazyColumn(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxWidth(),
                                            contentPadding = PaddingValues(20.dp),
                                            verticalArrangement = Arrangement.spacedBy(20.dp)
                                        ) {
                                            item {
                                                EditorialSectionHeader(
                                                    title = "Continuar leyendo",
                                                    meta = if (state.inProgressBooks.isNotEmpty()) "${state.inProgressBooks.size} en curso" else null
                                                )
                                            }
                                            item {
                                                when {
                                                    state.progressLoading -> LoadingView(
                                                        modifier = Modifier.fillMaxWidth().height(100.dp)
                                                    )
                                                    state.progressError != null -> ErrorView(
                                                        message = state.progressError.orEmpty(),
                                                        onRetry = viewModel::loadInProgressBooks,
                                                        modifier = Modifier.fillMaxWidth().height(160.dp)
                                                    )
                                                    state.inProgressBooks.isEmpty() -> Text(
                                                        text = "No hay libros ni cómics en progreso",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    else -> {
                                                        val rows = state.inProgressBooks.chunked(deskCols)
                                                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                                            rows.forEach { rowBooks ->
                                                                Row(
                                                                    modifier = Modifier.fillMaxWidth(),
                                                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                                ) {
                                                                    rowBooks.forEach { book ->
                                                                        EditorialResumeCard(
                                                                            book = book,
                                                                            serverUrl = state.activeUrl,
                                                                            onClick = { onBookClick(book) },
                                                                            onDeleteClick = {
                                                                                if (book.id !in state.updatingBooks) bookToDelete = book
                                                                            },
                                                                            readStatusUpdating = book.id in state.updatingBooks,
                                                                            onReadStatusClick = { completed ->
                                                                                handleReadStatusClick(book, completed)
                                                                            },
                                                                            modifier = Modifier.weight(1f)
                                                                        )
                                                                    }
                                                                    repeat(deskCols - rowBooks.size) {
                                                                        Spacer(modifier = Modifier.weight(1f))
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            item {
                                                EditorialSectionHeader(
                                                    title = stringResource(R.string.libraries),
                                                    meta = "${filteredLibraries.size}"
                                                )
                                            }

                                            if (filteredLibraries.isEmpty()) {
                                                item {
                                                    Text(
                                                        text = if (state.libraries.isEmpty()) stringResource(R.string.empty_libraries)
                                                        else "No hay bibliotecas que coincidan con el filtro seleccionado",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            } else {
                                                val libraryRows = filteredLibraries.chunked(2)
                                                items(libraryRows) { rowLibraries ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                    ) {
                                                        rowLibraries.forEach { library ->
                                                            LibraryItem(
                                                                library = library,
                                                                onClick = { selectedLibraryId = library.id },
                                                                onEmptyTrash = { libraryToEmptyTrash = library },
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                        if (rowLibraries.size == 1) {
                                                            Spacer(modifier = Modifier.weight(1f))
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
                }
            }
        } else {
            // COMPACT (Mobile < 840dp)
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    CompactEditorialHeader(
                        activeServerType = state.activeServerType,
                        libraries = state.libraries,
                        onOpenServerDialog = { showServerDialog = true },
                        onRefresh = {
                            viewModel.loadLibraries()
                            viewModel.loadInProgressBooks()
                        },
                        onEmptyAllTrash = { showEmptyAllDialog = true },
                        onLogoutClick = { showLogoutDialog = true },
                        onLibraryPillClick = { library ->
                            onLibraryClick(library.id, library.name)
                        },
                        onAllPillClick = {
                            compactTab = CompactHomeTab.HOME
                        },
                        isAllSelected = compactTab == CompactHomeTab.HOME
                    )
                },
                bottomBar = {
                    Column {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            tonalElevation = 0.dp
                        ) {
                            CompactHomeTab.entries.forEach { tab ->
                                NavigationBarItem(
                                    selected = compactTab == tab,
                                    onClick = { compactTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (compactTab) {
                        CompactHomeTab.HOME -> {
                            when {
                                state.isLoading -> LoadingView(modifier = Modifier.weight(1f))
                                state.errorMessage != null -> ErrorView(
                                    message = state.errorMessage.orEmpty(),
                                    onRetry = viewModel::loadLibraries,
                                    modifier = Modifier.weight(1f)
                                )
                                else -> {
                                    LazyColumn(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                        contentPadding = PaddingValues(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        item {
                                            EditorialSectionHeader(
                                                title = "Continuar leyendo",
                                                meta = if (state.inProgressBooks.isNotEmpty()) "${state.inProgressBooks.size} en curso" else null
                                            )
                                        }
                                        item {
                                            when {
                                                state.progressLoading -> LoadingView(
                                                    modifier = Modifier.fillMaxWidth().height(100.dp)
                                                )
                                                state.progressError != null -> ErrorView(
                                                    message = state.progressError.orEmpty(),
                                                    onRetry = viewModel::loadInProgressBooks,
                                                    modifier = Modifier.fillMaxWidth().height(160.dp)
                                                )
                                                state.inProgressBooks.isEmpty() -> Text(
                                                    text = "No hay libros ni cómics en progreso",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                else -> LazyRow(
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    items(state.inProgressBooks, key = { it.id }) { book ->
                                                        EditorialResumeCard(
                                                            book = book,
                                                            serverUrl = state.activeUrl,
                                                            onClick = { onBookClick(book) },
                                                            onDeleteClick = {
                                                                if (book.id !in state.updatingBooks) bookToDelete = book
                                                            },
                                                            readStatusUpdating = book.id in state.updatingBooks,
                                                            onReadStatusClick = { completed ->
                                                                handleReadStatusClick(book, completed)
                                                            },
                                                            modifier = Modifier.width(280.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        item {
                                            EditorialSectionHeader(
                                                title = stringResource(R.string.libraries),
                                                meta = "${filteredLibraries.size}"
                                            )
                                        }
                                        if (filteredLibraries.isEmpty()) {
                                            item {
                                                Text(
                                                    text = if (state.libraries.isEmpty()) stringResource(R.string.empty_libraries)
                                                    else "No hay bibliotecas que coincidan con el filtro seleccionado",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        items(filteredLibraries, key = { it.id }) { library ->
                                            LibraryItem(
                                                library = library,
                                                onClick = { onLibraryClick(library.id, library.name) },
                                                onEmptyTrash = { libraryToEmptyTrash = library }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        CompactHomeTab.LIBRARIES -> {
                            FilterChipsRow(
                                selectedFilters = state.selectedFilters,
                                onToggleFilter = viewModel::toggleFilter,
                                onClearFilters = viewModel::clearFilters
                            )
                            when {
                                state.isLoading -> LoadingView(modifier = Modifier.weight(1f))
                                state.errorMessage != null -> ErrorView(
                                    message = state.errorMessage.orEmpty(),
                                    onRetry = viewModel::loadLibraries,
                                    modifier = Modifier.weight(1f)
                                )
                                else -> {
                                    LazyColumn(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                        contentPadding = PaddingValues(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        if (filteredLibraries.isEmpty()) {
                                            item {
                                                EmptyView(
                                                    message = if (state.libraries.isEmpty()) stringResource(R.string.empty_libraries)
                                                    else "No hay bibliotecas que coincidan con el filtro seleccionado",
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }
                                        items(filteredLibraries, key = { it.id }) { library ->
                                            LibraryItem(
                                                library = library,
                                                onClick = { onLibraryClick(library.id, library.name) },
                                                onEmptyTrash = { libraryToEmptyTrash = library }
                                            )
                                        }
                                        item {
                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 4.dp)
                                                    .clickable { showEmptyAllDialog = true },
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .heightIn(min = 48.dp)
                                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.DeleteSweep,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Text(
                                                        text = stringResource(R.string.empty_trash_all),
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        CompactHomeTab.SEARCH -> {
                            EditorialSearchField(
                                query = state.searchQuery,
                                onQueryChange = viewModel::updateSearchQuery,
                                onClear = viewModel::clearSearch,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                            FilterChipsRow(
                                selectedFilters = state.selectedFilters,
                                onToggleFilter = viewModel::toggleFilter,
                                onClearFilters = viewModel::clearFilters
                            )
                            when {
                                isSearchActive && state.isSearching -> {
                                    LoadingView(modifier = Modifier.weight(1f))
                                }
                                isSearchActive && state.searchError != null -> {
                                    ErrorView(
                                        message = state.searchError.orEmpty(),
                                        onRetry = { viewModel.updateSearchQuery(state.searchQuery) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                isSearchActive -> {
                                    SearchResultsContent(
                                        query = state.searchQuery,
                                        seriesResults = filteredSearchSeries,
                                        bookResults = filteredSearchBooks,
                                        activeUrl = state.activeUrl,
                                        updatingBooks = state.updatingBooks,
                                        onSeriesClick = onSeriesClick,
                                        onBookClick = onBookClick,
                                        onReadStatusClick = handleReadStatusClick,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                else -> {
                                    EmptyView(
                                        message = "Busca libros, cómics, autores o colecciones en tu servidor Komga.",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialTabletRail(
    libraries: List<LibraryDto>,
    selectedLibraryId: String?,
    activeServerType: ServerType,
    activeUrl: String,
    onSelectAllLibraries: () -> Unit,
    onSelectLibrary: (LibraryDto) -> Unit,
    onOpenServerDialog: () -> Unit,
    onSync: () -> Unit,
    onEmptyAllTrash: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(256.dp)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .padding(vertical = 18.dp)
    ) {
        // Brand lockup
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            EditorialBookmarkMark()
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Interactive Server Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clickable(onClick = onOpenServerDialog),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary)
                    )
                    Text(
                        text = activeServerType.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = if (activeServerType == ServerType.LOCAL) Icons.Default.Wifi else Icons.Default.VpnKey,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                if (activeUrl.isNotBlank()) {
                    Text(
                        text = activeUrl,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = stringResource(R.string.switch_server),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "BIBLIOTECAS",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            RailNavItem(
                label = "Todas las bibliotecas",
                selected = selectedLibraryId == null,
                onClick = onSelectAllLibraries
            )
            libraries.forEach { library ->
                RailNavItem(
                    label = library.name,
                    selected = selectedLibraryId == library.id,
                    onClick = { onSelectLibrary(library) }
                )
            }
        }

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        RailFooterAction(
            icon = Icons.Default.Refresh,
            label = "Sincronizar con Komga",
            onClick = onSync
        )
        RailFooterAction(
            icon = Icons.Default.DeleteSweep,
            label = stringResource(R.string.empty_trash),
            onClick = onEmptyAllTrash
        )
        RailFooterAction(
            icon = Icons.AutoMirrored.Filled.ExitToApp,
            label = stringResource(R.string.logout),
            tint = MaterialTheme.colorScheme.error,
            onClick = onLogoutClick
        )
    }
}

@Composable
private fun RailNavItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else Color.Transparent
    val textColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(28.dp)
                .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
        )
        Spacer(modifier = Modifier.width(17.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(vertical = 10.dp)
        )
    }
}

@Composable
private fun RailFooterAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CompactEditorialHeader(
    activeServerType: ServerType,
    libraries: List<LibraryDto>,
    onOpenServerDialog: () -> Unit,
    onRefresh: () -> Unit,
    onEmptyAllTrash: () -> Unit,
    onLogoutClick: () -> Unit,
    onLibraryPillClick: (LibraryDto) -> Unit,
    onAllPillClick: () -> Unit,
    isAllSelected: Boolean
) {
    var showMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            EditorialBookmarkMark()
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Compact connection pill
            Surface(
                modifier = Modifier.clickable(onClick = onOpenServerDialog),
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary)
                    )
                    Text(
                        text = if (activeServerType == ServerType.LOCAL) "WiFi" else "Tailscale",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            IconButton(onClick = onRefresh) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = stringResource(R.string.retry),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Opciones",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.switch_server)) },
                        leadingIcon = {
                            Icon(
                                imageVector = if (activeServerType == ServerType.LOCAL) Icons.Default.Wifi else Icons.Default.VpnKey,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            showMenu = false
                            onOpenServerDialog()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.empty_trash_all)) },
                        leadingIcon = {
                            Icon(Icons.Default.DeleteSweep, contentDescription = null)
                        },
                        onClick = {
                            showMenu = false
                            onEmptyAllTrash()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.logout), color = MaterialTheme.colorScheme.error) },
                        leadingIcon = {
                            Icon(
                                Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            showMenu = false
                            onLogoutClick()
                        }
                    )
                }
            }
        }

        // Horizontal library pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LibraryPill(
                label = "Todas",
                selected = isAllSelected,
                onClick = onAllPillClick
            )
            libraries.forEach { library ->
                LibraryPill(
                    label = library.name,
                    selected = false,
                    onClick = { onLibraryPillClick(library) }
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun LibraryPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .heightIn(min = 36.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EditorialSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = { Text("Buscar libros, cómics, autores, colecciones...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda")
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedBorderColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
private fun SearchResultsContent(
    query: String,
    seriesResults: List<com.sunvader.komgasun.data.model.SeriesDto>,
    bookResults: List<BookDto>,
    activeUrl: String,
    updatingBooks: Set<String>,
    onSeriesClick: (seriesId: String, seriesTitle: String, libraryId: String) -> Unit,
    onBookClick: (BookDto) -> Unit,
    onReadStatusClick: (BookDto, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (seriesResults.isEmpty() && bookResults.isEmpty()) {
            item {
                Text(
                    text = "No se encontraron resultados para '${query.trim()}'",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (seriesResults.isNotEmpty()) {
            item {
                Text(
                    text = "Series y colecciones (${seriesResults.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(seriesResults, key = { it.id }) { series ->
                        val title = series.metadata.title.ifBlank { series.name }
                        SeriesGridItem(
                            series = series,
                            serverUrl = activeUrl,
                            onClick = { onSeriesClick(series.id, title, series.libraryId) },
                            onDeleteClick = { },
                            modifier = Modifier.width(150.dp)
                        )
                    }
                }
            }
        }
        if (bookResults.isNotEmpty()) {
            item {
                Text(
                    text = "Libros y cómics (${bookResults.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(bookResults, key = { it.id }) { book ->
                        BookGridItem(
                            book = book,
                            serverUrl = activeUrl,
                            onClick = { onBookClick(book) },
                            onDeleteClick = { },
                            readStatusUpdating = book.id in updatingBooks,
                            onReadStatusClick = { completed -> onReadStatusClick(book, completed) },
                            modifier = Modifier.width(150.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Separa la apertura de la biblioteca de la solicitud de vaciar su papelera.
 * [onEmptyTrash] no ejecuta el borrado: el contenedor debe confirmar la operación.
 */
@Composable
fun LibraryItem(
    library: LibraryDto,
    onClick: () -> Unit,
    onEmptyTrash: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Folder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = library.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (library.root.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = library.root,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onEmptyTrash,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = stringResource(R.string.empty_trash),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
