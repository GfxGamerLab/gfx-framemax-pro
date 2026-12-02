package com.gfxgamerlab.framemaxpro.ui.screens.performance.sections

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gfxgamerlab.framemaxpro.gaming.AppInfo
import com.gfxgamerlab.framemaxpro.ui.components.WovenNetBackground
import com.gfxgamerlab.framemaxpro.ui.screens.performance.components.AppWhitelistRow
import com.gfxgamerlab.framemaxpro.ui.theme.FrameXBorders
import com.gfxgamerlab.framemaxpro.ui.theme.FrameXShapes
import com.gfxgamerlab.framemaxpro.ui.theme.FrameXSpacing

fun LazyListScope.AppWhitelistSection(
    userApps: List<AppInfo>,
    whitelist: Set<String>,
    onToggleWhitelist: (String) -> Unit,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit
) {
    item(key = "app_whitelist_section") {
        AppWhitelistContent(
            userApps = userApps,
            whitelist = whitelist,
            onToggleWhitelist = onToggleWhitelist,
            searchQuery = searchQuery,
            onSearchQueryChanged = onSearchQueryChanged
        )
    }
}

@Composable
private fun AppWhitelistContent(
    userApps: List<AppInfo>,
    whitelist: Set<String>,
    onToggleWhitelist: (String) -> Unit,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }

    // Filter by search query, pin whitelisted apps to the top, then sort alphabetically.
    val filteredApps = remember(userApps, whitelist, searchQuery) {
        val query = searchQuery.trim()
        val base = if (query.isEmpty()) {
            userApps
        } else {
            userApps.filter {
                it.label.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true)
            }
        }
        base.sortedWith(
            compareByDescending<AppInfo> { whitelist.contains(it.packageName) }
                .thenBy { it.label.lowercase() }
        )
    }

    val visibleApps = if (isExpanded || searchQuery.isNotBlank()) filteredApps else filteredApps.take(4)

    Column(modifier = modifier.padding(horizontal = FrameXSpacing.XLarge)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "App Whitelist",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.padding(start = 4.dp)
            )
            Text(
                text = "${whitelist.size} protected",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Apps switched ON will not be killed or restricted when Gaming Mode activates.",
            color = Color.Gray,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
        )

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChanged,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            placeholder = { Text("Search apps or package name...", color = Color.Gray, fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp)) },
            trailingIcon = if (searchQuery.isNotBlank()) {
                {
                    IconButton(onClick = { onSearchQueryChanged("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = Color.Gray, modifier = Modifier.size(18.dp))
                    }
                }
            } else null,
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color(0xFF1E2028),
                focusedContainerColor = Color(0xFF161822),
                unfocusedContainerColor = Color(0xFF161822),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )

        if (userApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            }
        } else if (filteredApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No matching apps found",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                visibleApps.forEach { app ->
                    key(app.packageName) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = FrameXShapes.Medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(FrameXBorders.ActiveBorderWidth, FrameXBorders.CardStroke)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                WovenNetBackground(modifier = Modifier.matchParentSize())
                                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                                    AppWhitelistRow(
                                        app = app,
                                        isWhitelisted = whitelist.contains(app.packageName),
                                        onToggle = { onToggleWhitelist(app.packageName) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Expand / Collapse action button.
            if (filteredApps.size > 4 && searchQuery.isBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button) { isExpanded = !isExpanded }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isExpanded) "Show Less" else "Show All (${filteredApps.size} apps)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
