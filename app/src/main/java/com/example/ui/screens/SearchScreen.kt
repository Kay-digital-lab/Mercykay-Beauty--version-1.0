package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ProductCategory
import com.example.data.ProductEntity
import com.example.data.SortOption
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductCard
import com.example.ui.theme.SwiftTheme
import com.example.viewmodel.StoreUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    uiState: StoreUiState,
    onQueryChange: (String) -> Unit,
    onSubmitQuery: (String) -> Unit,
    onCategorySelected: (ProductCategory) -> Unit,
    onSortSelected: (SortOption) -> Unit,
    onInStockToggle: (Boolean) -> Unit,
    onMaxPriceSelected: (Float?) -> Unit,
    onResetFilters: () -> Unit,
    onProductClick: (ProductEntity) -> Unit,
    onQuickAdd: (ProductEntity) -> Unit,
    onQuickDecrement: (ProductEntity) -> Unit,
    onMessageSellerMissingItem: (String) -> Unit,
    modifier: Modifier = Modifier,
    gridState: LazyGridState = rememberLazyGridState(),
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val filters = uiState.filters
    val currency = uiState.settings.currencySymbol
    val hasActiveFilter = filters.searchQuery.isNotBlank() ||
        filters.searchCategory != ProductCategory.ALL ||
        filters.inStockOnly ||
        filters.maxPrice != null

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 960.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }

        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("search_results_grid"),
        ) {
            item(
                span = { GridItemSpan(maxLineSpan) },
                key = "search_header",
                contentType = "search_header",
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        TextField(
                            value = filters.searchQuery,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.search_placeholder),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp),
                                )
                            },
                            trailingIcon = {
                                if (filters.searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onQueryChange("") },
                                        modifier = Modifier.testTag("clear_search_screen"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = stringResource(R.string.cd_clear_search),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    onSubmitQuery(filters.searchQuery)
                                    keyboard?.hide()
                                }
                            ),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_screen_input"),
                        )
                    }

                    // Recent / Popular Searches
                    if (filters.searchQuery.isBlank() && uiState.settings.recentSearches.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Popular searches",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(0.dp),
                            ) {
                                uiState.settings.recentSearches.forEach { term ->
                                    SuggestionChip(
                                        onClick = {
                                            onQueryChange(term)
                                            onSubmitQuery(term)
                                        },
                                        label = { Text(term, style = MaterialTheme.typography.labelMedium) },
                                        modifier = Modifier.testTag("recent_chip_$term"),
                                    )
                                }
                            }
                        }
                    }

                    // Category filter row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ProductCategory.entries.forEach { cat ->
                            val selected = filters.searchCategory == cat
                            FilterChip(
                                selected = selected,
                                onClick = { onCategorySelected(cat) },
                                label = { Text(cat.label, style = MaterialTheme.typography.labelMedium) },
                                leadingIcon = if (selected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                                modifier = Modifier.testTag("search_cat_${cat.name}"),
                            )
                        }
                    }

                    // Quick Price & Stock Filters
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = filters.inStockOnly,
                            onClick = { onInStockToggle(!filters.inStockOnly) },
                            label = { Text("In stock only", style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.testTag("filter_in_stock"),
                        )
                        listOf(3000f, 5000f, 10000f).forEach { cap ->
                            val selected = filters.maxPrice == cap
                            FilterChip(
                                selected = selected,
                                onClick = { onMaxPriceSelected(if (selected) null else cap) },
                                label = {
                                    Text(
                                        text = "Under ${com.example.data.OrderFormatter.formatMoney(cap.toDouble(), currency)}",
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                },
                                modifier = Modifier.testTag("filter_under_${cap.toInt()}"),
                            )
                        }
                        SortOption.entries.forEach { sort ->
                            val selected = filters.searchSort == sort
                            if (sort != SortOption.FEATURED) {
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onSortSelected(if (selected) SortOption.FEATURED else sort)
                                    },
                                    label = { Text(sort.label, style = MaterialTheme.typography.labelMedium) },
                                    modifier = Modifier.testTag("search_sort_${sort.name}"),
                                )
                            }
                        }
                    }

                    // Result count + reset
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${uiState.searchResults.size} results found",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (hasActiveFilter) {
                            TextButton(
                                onClick = onResetFilters,
                                modifier = Modifier.testTag("reset_search_filters"),
                            ) {
                                Text(
                                    text = stringResource(R.string.action_reset_filters),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.searchResults.isEmpty()) {
                item(
                    span = { GridItemSpan(maxLineSpan) },
                    key = "empty",
                    contentType = "empty",
                ) {
                    SearchNoResultsWhatsAppState(
                        onMessageSeller = { onMessageSellerMissingItem(filters.searchQuery) },
                        onResetFilters = onResetFilters,
                    )
                }
            } else {
                items(
                    items = uiState.searchResults,
                    key = { it.id },
                    contentType = { "product" },
                ) { product ->
                    ProductCard(
                        product = product,
                        quantityInCart = uiState.unitQuantitiesByProduct[product.id] ?: 0,
                        currencySymbol = currency,
                        onCardClick = { onProductClick(product) },
                        onQuickAdd = { onQuickAdd(product) },
                        onQuickDecrement = { onQuickDecrement(product) },
                    )
                }
            }
        }
    }
}
