package com.sunvader.komgasun.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.sunvader.komgasun.R
import com.sunvader.komgasun.data.model.BookDto
import com.sunvader.komgasun.data.model.ItemFilter
import com.sunvader.komgasun.data.model.formatBadge
import com.sunvader.komgasun.data.remote.KomgaApiClient
import com.sunvader.komgasun.ui.books.readingStatus

/** Marca editorial de marcapáginas en bermellón que acompaña el nombre de Komgasun. */
@Composable
fun EditorialBookmarkMark(
  modifier: Modifier = Modifier.size(width = 11.dp, height = 19.dp),
  color: Color = MaterialTheme.colorScheme.primary,
) {
  Canvas(modifier = modifier) {
    val path =
      Path().apply {
        moveTo(0f, 0f)
        lineTo(size.width, 0f)
        lineTo(size.width, size.height)
        lineTo(size.width / 2f, size.height * 0.76f)
        lineTo(0f, size.height)
        close()
      }
    drawPath(path = path, color = color)
  }
}

/** Encabezado de sección editorial con título en Serif y contador o metadato discreto. */
@Composable
fun EditorialSectionHeader(
  title: String,
  modifier: Modifier = Modifier,
  meta: String? = null,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Bottom,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
    if (!meta.isNullOrBlank()) {
      Spacer(modifier = Modifier.width(12.dp))
      Text(
        text = meta,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

/**
 * Tarjeta horizontal editorial para «Continuar leyendo» con miniatura de portada,
 * barra de progreso bermellón y menú contextual de lectura/borrado.
 */
@Composable
fun EditorialResumeCard(
  book: BookDto,
  serverUrl: String,
  onClick: () -> Unit,
  onDeleteClick: () -> Unit,
  readStatusUpdating: Boolean,
  onReadStatusClick: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val title = book.metadata.title.ifBlank { book.name }
  val seriesLabel = book.seriesTitle.ifBlank { book.formatBadge() }
  val thumbnailUrl =
    if (serverUrl.isNotBlank()) KomgaApiClient.getBookThumbnailUrl(serverUrl, book.id) else ""
  val readingStatus = book.readingStatus()
  val fraction = readingStatus.fraction ?: 0f

  Surface(
    modifier = modifier.heightIn(min = 114.dp).clickable(onClick = onClick),
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shadowElevation = 1.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(10.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(width = 58.dp, height = 84.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
      ) {
        if (thumbnailUrl.isNotBlank()) {
          AsyncImage(
            model =
              ImageRequest.Builder(LocalContext.current)
                .data(thumbnailUrl)
                .crossfade(true)
                .build(),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "$seriesLabel · ${book.formatBadge()}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          minLines = 1,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          minLines = 2,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        LinearProgressIndicator(
          progress = { fraction },
          modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(999.dp)),
          color = MaterialTheme.colorScheme.primary,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
          gapSize = 0.dp,
          drawStopIndicator = {},
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = readingStatus.detail ?: "En lectura",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            minLines = 1,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          var showMenu by remember { mutableStateOf(false) }
          Box {
            IconButton(onClick = { showMenu = true }, modifier = Modifier.size(32.dp)) {
              Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "Opciones",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
            }
            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
              DropdownMenuItem(
                text = { Text("Marcar como leído") },
                enabled = !readStatusUpdating,
                onClick = {
                  showMenu = false
                  onReadStatusClick(true)
                },
              )
              DropdownMenuItem(
                text = { Text("Marcar como no leído") },
                enabled = !readStatusUpdating,
                onClick = {
                  showMenu = false
                  onReadStatusClick(false)
                },
              )
              DropdownMenuItem(
                text = {
                  Text(
                    stringResource(R.string.delete_file),
                    color = MaterialTheme.colorScheme.error,
                  )
                },
                leadingIcon = {
                  Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                  )
                },
                onClick = {
                  showMenu = false
                  onDeleteClick()
                },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun LoadingView(
  modifier: Modifier = Modifier,
  message: String = stringResource(R.string.loading),
) {
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.padding(16.dp),
    ) {
      CircularProgressIndicator(
        modifier = Modifier.size(40.dp),
        color = MaterialTheme.colorScheme.primary,
        strokeWidth = 3.dp,
      )
      Spacer(modifier = Modifier.height(14.dp))
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

/** Muestra el error y ofrece reintentar solo si [onRetry] no es nulo; no inicia reintentos por sí sola. */
@Composable
fun ErrorView(
  message: String,
  modifier: Modifier = Modifier,
  onRetry: (() -> Unit)? = null,
) {
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.surfaceContainerLowest,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.padding(24.dp),
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(24.dp),
      ) {
        Icon(
          imageVector = Icons.Default.ErrorOutline,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
          modifier = Modifier.size(44.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = stringResource(R.string.error),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.error,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = message,
          style = MaterialTheme.typography.bodyMedium,
          textAlign = TextAlign.Center,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (onRetry != null) {
          Spacer(modifier = Modifier.height(16.dp))
          Button(onClick = onRetry, shape = RoundedCornerShape(999.dp)) {
            Text(stringResource(R.string.retry))
          }
        }
      }
    }
  }
}

@Composable
fun EmptyView(message: String, modifier: Modifier = Modifier) {
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.surfaceContainerLowest,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.padding(24.dp),
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(horizontal = 28.dp, vertical = 24.dp),
      ) {
        Icon(
          imageVector = Icons.Default.Inbox,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
          modifier = Modifier.size(44.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = message,
          style = MaterialTheme.typography.bodyLarge,
          textAlign = TextAlign.Center,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

/** Barra con título truncado y acciones del llamante; solo muestra regreso si se aporta [onBack]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StandardTopBar(
  title: String,
  modifier: Modifier = Modifier,
  onBack: (() -> Unit)? = null,
  actions: @Composable RowScope.() -> Unit = {},
) {
  Column(modifier = modifier) {
    TopAppBar(
      title = {
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      },
      navigationIcon = {
        if (onBack != null) {
          IconButton(onClick = onBack) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.close),
            )
          }
        }
      },
      actions = actions,
      colors =
        TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
          titleContentColor = MaterialTheme.colorScheme.onSurface,
        ),
    )
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
  }
}

/**
 * Representa una selección múltiple controlada por el llamante, sin modificarla ni persistirla.
 * Vacío o [ItemFilter.ALL] selecciona «Todos», que emite [onClearFilters]; las demás opciones
 * emiten [onToggleFilter] con el filtro pulsado y se limitan a [availableFilters].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterChipsRow(
  selectedFilters: Set<ItemFilter>,
  onToggleFilter: (ItemFilter) -> Unit,
  onClearFilters: () -> Unit,
  modifier: Modifier = Modifier,
  availableFilters: List<ItemFilter> =
    listOf(ItemFilter.UNREAD, ItemFilter.IN_PROGRESS, ItemFilter.READ, ItemFilter.UNAVAILABLE),
) {
  val isAllSelected = selectedFilters.isEmpty() || selectedFilters.contains(ItemFilter.ALL)
  val chipShape = RoundedCornerShape(999.dp)
  val chipColors =
    FilterChipDefaults.filterChipColors(
      containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
      labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
      selectedContainerColor = MaterialTheme.colorScheme.primary,
      selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
      selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
    )
  val chipBorder =
    FilterChipDefaults.filterChipBorder(
      enabled = true,
      selected = false,
      borderColor = MaterialTheme.colorScheme.outlineVariant,
      selectedBorderColor = MaterialTheme.colorScheme.primary,
      borderWidth = 1.dp,
    )

  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    FilterChip(
      selected = isAllSelected,
      onClick = onClearFilters,
      shape = chipShape,
      colors = chipColors,
      border = chipBorder,
      label = { Text(ItemFilter.ALL.label, fontWeight = FontWeight.SemiBold) },
      leadingIcon =
        if (isAllSelected) {
          {
            Icon(
              imageVector = Icons.Default.Check,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          }
        } else null,
    )

    availableFilters.forEach { filter ->
      val isSelected = selectedFilters.contains(filter)
      FilterChip(
        selected = isSelected,
        onClick = { onToggleFilter(filter) },
        shape = chipShape,
        colors = chipColors,
        border = chipBorder,
        label = { Text(filter.label, fontWeight = FontWeight.SemiBold) },
        leadingIcon =
          if (isSelected) {
            {
              Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            }
          } else null,
      )
    }
  }
}
