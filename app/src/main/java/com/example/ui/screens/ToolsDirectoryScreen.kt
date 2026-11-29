package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.RegistryTool
import com.example.data.ToolCatalog
import com.example.data.ToolCategory
import com.example.ui.components.KNOWMYAGE_WEB_URL
import com.example.ui.components.SectionHeader
import com.example.ui.components.WebsiteBannerCard
import com.example.ui.components.openWebsiteUrl
import com.example.ui.theme.LocalSemanticColors

@Composable
fun ToolsDirectoryScreen(
    searchQuery: String,
    selectedCategory: ToolCategory?,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (ToolCategory?) -> Unit,
    onToolSelected: (RegistryTool) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val semantic = LocalSemanticColors.current

    val filteredTools = remember(searchQuery, selectedCategory) {
        ToolCatalog.allTools.filter { tool ->
            val matchesCat = selectedCategory == null || tool.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                tool.title.lowercase().contains(q) ||
                tool.subtitle.lowercase().contains(q) ||
                tool.category.title.lowercase().contains(q) ||
                tool.badge.lowercase().contains(q)
            matchesCat && matchesQuery
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "tools_header") {
                SectionHeader(
                    title = "KnowMyAge Tool Registry",
                    subtitle = "All ${ToolCatalog.allTools.size} calculators, serial decoders & expiration checkers",
                    badge = "OPEN REGISTRY"
                )
            }

            item(key = "tools_search") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tools_search_input"),
                    placeholder = { Text("Search tire DOT, Rheem, dog age, Zippo, moon...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search tools"
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.testTag("clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Clear,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium
                )
            }

            item(key = "tools_categories") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item(key = "cat_all") {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { onCategorySelected(null) },
                            label = { Text("All (${ToolCatalog.allTools.size})") },
                            modifier = Modifier.testTag("filter_chip_all")
                        )
                    }
                    items(ToolCategory.entries, key = { it.name }) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                onCategorySelected(if (selectedCategory == cat) null else cat)
                            },
                            label = { Text(cat.title) },
                            modifier = Modifier.testTag("filter_chip_${cat.name.lowercase()}")
                        )
                    }
                }
            }

            if (filteredTools.isEmpty()) {
                item(key = "tools_empty") {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, semantic.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SearchOff,
                                contentDescription = "No matching tools",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No matching tools found",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Try searching for \"DOT\", \"water heater\", \"cat\", \"planets\", or \"Zippo\".",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredTools, key = { it.id }) { tool ->
                    ToolRegistryCard(
                        tool = tool,
                        onClick = { onToolSelected(tool) }
                    )
                }
            }

            item(key = "tools_web_banner") {
                WebsiteBannerCard(
                    title = "Explore All 75+ Tools on the Web",
                    subtitle = "Open the full KnowMyAge.com online registry in your browser",
                    onClick = { openWebsiteUrl(context, KNOWMYAGE_WEB_URL) },
                    testTagName = "tools_screen_website_card"
                )
            }
        }
    }
}

@Composable
private fun ToolRegistryCard(
    tool: RegistryTool,
    onClick: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    val categoryAccent = when (tool.category) {
        ToolCategory.PEOPLE -> MaterialTheme.colorScheme.primary
        ToolCategory.PETS -> MaterialTheme.colorScheme.secondary
        ToolCategory.APPLIANCES -> MaterialTheme.colorScheme.tertiary
        ToolCategory.SAFETY -> semantic.caution
        ToolCategory.SCIENCE -> MaterialTheme.colorScheme.primary
        ToolCategory.VINTAGE -> semantic.safe
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("tool_card_${tool.id}"),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (semantic.isDark) 0.dp else 1.5.dp,
        border = BorderStroke(1.dp, semantic.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(categoryAccent.copy(alpha = 0.13f))
                    .border(1.dp, categoryAccent.copy(alpha = 0.24f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tool.icon,
                    contentDescription = tool.title,
                    tint = categoryAccent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = tool.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = categoryAccent.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = tool.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = categoryAccent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = tool.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Open ${tool.title}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
