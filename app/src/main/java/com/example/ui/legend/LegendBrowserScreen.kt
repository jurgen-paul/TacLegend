package com.example.ui.legend

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AviationCatalog
import com.example.model.TacCategory
import com.example.model.TacSymbol
import com.example.ui.components.TacSymbolCanvas
import com.example.ui.theme.CockpitBorder
import com.example.ui.theme.CockpitSurface
import com.example.ui.theme.CockpitSurfaceVariant
import com.example.ui.theme.DeepAeroNavy
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalCyan
import com.example.ui.theme.TacticalRadarGreen
import com.example.ui.theme.TacticalSkyBlue

@Composable
fun LegendBrowserScreen(
  onSaveSymbolAsWaypoint: (TacSymbol) -> Unit,
  modifier: Modifier = Modifier
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf<TacCategory?>(null) }
  var inspectingSymbol by remember { mutableStateOf<TacSymbol?>(null) }
  var savedConfirmation by remember { mutableStateOf<String?>(null) }

  val filteredSymbols = remember(searchQuery, selectedCategory) {
    AviationCatalog.SYMBOLS.filter { symbol ->
      val matchesCategory = selectedCategory == null || symbol.category == selectedCategory
      val matchesQuery = searchQuery.isBlank() ||
        symbol.codeName.contains(searchQuery, ignoreCase = true) ||
        symbol.shortDescription.contains(searchQuery, ignoreCase = true) ||
        symbol.fullExplanation.contains(searchQuery, ignoreCase = true) ||
        symbol.faaReference.contains(searchQuery, ignoreCase = true)
      matchesCategory && matchesQuery
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(DeepAeroNavy)
  ) {
    // Header & Search
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(CockpitSurface)
        .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "TAC SYMBOLOGY DECODER",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
          )
          Text(
            text = "Official FAA 1:250,000 Terminal Area Chart Standard",
            style = MaterialTheme.typography.labelSmall,
            color = TacticalAmber
          )
        }

        Surface(
          shape = RoundedCornerShape(6.dp),
          color = CockpitSurfaceVariant,
          border = androidx.compose.foundation.BorderStroke(1.dp, CockpitBorder)
        ) {
          Text(
            text = "${filteredSymbols.size} Symbols",
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = TacticalCyan
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Search Bar
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Search by symbol, class, frequency, obstacle...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = TacticalCyan) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.White)
            }
          }
        },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = TacticalAmber,
          unfocusedBorderColor = CockpitBorder,
          focusedTextColor = Color.White,
          unfocusedTextColor = Color.White,
          focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
          unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("legend_search_input")
      )

      Spacer(modifier = Modifier.height(8.dp))

      // Category Horizontal Filter Chips
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        item {
          FilterChip(
            selected = selectedCategory == null,
            onClick = { selectedCategory = null },
            label = { Text("All Categories") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = TacticalAmber.copy(alpha = 0.25f),
              selectedLabelColor = TacticalAmber
            ),
            modifier = Modifier.testTag("filter_chip_all")
          )
        }

        items(TacCategory.values()) { cat ->
          FilterChip(
            selected = selectedCategory == cat,
            onClick = {
              selectedCategory = if (selectedCategory == cat) null else cat
            },
            label = { Text(cat.displayName.substringBefore("&").trim()) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = Color(cat.badgeColorHex).copy(alpha = 0.3f),
              selectedLabelColor = Color.White
            ),
            modifier = Modifier.testTag("filter_chip_${cat.name.lowercase()}")
          )
        }
      }
    }

    // Confirmation Toast
    AnimatedVisibility(visible = savedConfirmation != null) {
      savedConfirmation?.let { msg ->
        Surface(
          color = TacticalRadarGreen.copy(alpha = 0.2f),
          border = androidx.compose.foundation.BorderStroke(1.dp, TacticalRadarGreen),
          modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
        ) {
          Text(
            text = msg,
            color = TacticalRadarGreen,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(8.dp)
          )
        }
      }
    }

    // List of Symbols
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .testTag("symbols_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      items(filteredSymbols, key = { it.id }) { symbol ->
        SymbolCardItem(
          symbol = symbol,
          onInspect = { inspectingSymbol = symbol },
          onSave = {
            onSaveSymbolAsWaypoint(symbol)
            savedConfirmation = "Saved '${symbol.codeName.take(24)}...' to Bookmarks"
          }
        )
      }
    }
  }

  // Full Details Modal Dialog
  inspectingSymbol?.let { symbol ->
    SymbolDetailDialog(
      symbol = symbol,
      onDismiss = { inspectingSymbol = null },
      onSave = {
        onSaveSymbolAsWaypoint(symbol)
        savedConfirmation = "Saved '${symbol.codeName}' to Bookmarks"
        inspectingSymbol = null
      }
    )
  }
}

@Composable
private fun SymbolCardItem(
  symbol: TacSymbol,
  onInspect: () -> Unit,
  onSave: () -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onInspect() }
      .testTag("symbol_card_${symbol.id}"),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = CockpitSurface),
    border = androidx.compose.foundation.BorderStroke(1.dp, CockpitBorder)
  ) {
    Row(
      modifier = Modifier
        .padding(14.dp)
        .fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Symbol Graphic Canvas
      Box(
        modifier = Modifier
          .size(64.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(CockpitSurfaceVariant)
          .border(1.dp, CockpitBorder, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
      ) {
        TacSymbolCanvas(
          renderType = symbol.renderType,
          modifier = Modifier.size(52.dp)
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Surface(
          shape = RoundedCornerShape(4.dp),
          color = Color(symbol.category.badgeColorHex).copy(alpha = 0.2f),
          border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(symbol.category.badgeColorHex))
        ) {
          Text(
            text = symbol.category.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = Color(symbol.category.badgeColorHex),
            fontSize = 10.sp,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
          )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = symbol.codeName,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = Color.White,
          fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
          text = symbol.shortDescription,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontSize = 12.sp,
          maxLines = 2
        )
      }

      IconButton(
        onClick = onSave,
        modifier = Modifier.testTag("bookmark_button_${symbol.id}")
      ) {
        Icon(
          imageVector = Icons.Default.BookmarkBorder,
          contentDescription = "Save Waypoint",
          tint = TacticalAmber
        )
      }
    }
  }
}

@Composable
fun SymbolDetailDialog(
  symbol: TacSymbol,
  onDismiss: () -> Unit,
  onSave: () -> Unit
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = CockpitSurface,
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = symbol.codeName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
          )
          Text(
            text = "Ref: ${symbol.faaReference}",
            style = MaterialTheme.typography.labelSmall,
            color = TacticalCyan
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
        }
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(androidx.compose.foundation.rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        // Center Large Symbol Render
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(CockpitSurfaceVariant),
          contentAlignment = Alignment.Center
        ) {
          TacSymbolCanvas(
            renderType = symbol.renderType,
            modifier = Modifier.size(80.dp)
          )
        }

        DetailSection(title = "FULL EXPLANATION", content = symbol.fullExplanation, color = Color.White)
        DetailSection(title = "VFR MINIMUMS / ALTITUDES", content = symbol.vfrMinimumsOrAltitudes, color = TacticalAmber)
        DetailSection(title = "ATC COMMUNICATIONS", content = symbol.communicationRequirement, color = TacticalSkyBlue)
        DetailSection(title = "EQUIPMENT MANDATE", content = symbol.equipmentRequirement, color = TacticalCyan)

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = CockpitSurfaceVariant,
          border = androidx.compose.foundation.BorderStroke(1.dp, TacticalAmber.copy(alpha = 0.5f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text(
              text = "PILOT KEY TIP",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = TacticalAmber
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = symbol.keyPilotTip,
              style = MaterialTheme.typography.bodySmall,
              color = Color.White
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onSave,
        colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber, contentColor = DeepAeroNavy),
        shape = RoundedCornerShape(8.dp)
      ) {
        Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("SAVE TO FLIGHT BOOKMARKS", fontWeight = FontWeight.Bold, fontSize = 12.sp)
      }
    }
  )
}

@Composable
private fun DetailSection(
  title: String,
  content: String,
  color: Color
) {
  Column {
    Text(
      text = title,
      style = MaterialTheme.typography.labelSmall,
      color = TacticalAmber,
      letterSpacing = 0.8.sp
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = content,
      style = MaterialTheme.typography.bodySmall,
      color = color,
      lineHeight = 18.sp
    )
  }
}
