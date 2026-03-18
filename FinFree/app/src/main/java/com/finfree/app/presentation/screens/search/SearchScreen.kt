package com.finfree.app.presentation.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finfree.app.data.local.entity.ExpenseEntity
import com.finfree.app.presentation.components.FinFreeTopBar
import com.finfree.app.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onNavigateToRoute: (String) -> Unit = {},
    viewModel: SearchViewModel = hiltViewModel()
) {
    val query   by viewModel.query.collectAsState()
    val results by viewModel.results.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        FinFreeTopBar(
            title = "Search",
            subtitle = "Find transactions, categories & more"
        )

        // Search bar
        OutlinedTextField(
            value = query,
            onValueChange = { viewModel.setQuery(it) },
            placeholder = { Text("Search transactions, notes, categories...") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            leadingIcon = { Icon(Icons.Default.Search, "Search", tint = TextSecondary) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EmeraldPrimary,
                unfocusedBorderColor = DarkSurfaceVariant,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = EmeraldPrimary,
                focusedLeadingIconColor = EmeraldPrimary
            )
        )

        // Quick filter chips  
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Food", "Transport", "Shopping", "Bills", "Salary").forEach { filter ->
                SuggestionChip(
                    onClick = { viewModel.setQuery(filter) },
                    label = { Text(filter, fontSize = 12.sp) },
                    shape = RoundedCornerShape(20.dp),
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = if (query == filter) EmeraldPrimary.copy(alpha = 0.15f) else DarkSurface,
                        labelColor = if (query == filter) EmeraldPrimary else Color.White
                    ),
                    border = SuggestionChipDefaults.suggestionChipBorder(
                        borderColor = if (query == filter) EmeraldPrimary else DarkSurfaceVariant,
                        enabled = true
                    )
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Results
        if (results.isEmpty() && query.isNotBlank()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Search, null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("No results for \"$query\"", color = TextSecondary, fontSize = 16.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Try a different keyword", color = TextSecondary.copy(alpha = 0.6f), fontSize = 13.sp)
                }
            }
        } else {
            if (query.isBlank()) {
                Text(
                    "Recent Transactions",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            } else {
                Text(
                    "${results.size} result${if (results.size != 1) "s" else ""} for \"$query\"",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(results) { tx ->
                    SearchResultRow(tx)
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(tx: ExpenseEntity) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DarkSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    tx.category,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (!tx.note.isNullOrBlank()) {
                    Text(tx.note!!, color = TextSecondary, fontSize = 12.sp)
                }
                Text(tx.date, color = TextSecondary, fontSize = 11.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (tx.type == "income") "+₹${tx.amount}" else "-₹${tx.amount}",
                    color = if (tx.type == "income") EmeraldPrimary else Color(0xFFEF5350),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    tx.paymentMethod ?: "",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}
