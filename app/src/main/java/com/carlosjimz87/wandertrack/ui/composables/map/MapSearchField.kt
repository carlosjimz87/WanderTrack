package com.carlosjimz87.wandertrack.ui.composables.map

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.foundation.clickable
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme

/**
 * The text field exists only after the user activates the capsule. A permanently composed
 * field receives initial focus on devices outside touch mode, opening the IME over the map.
 */
@Composable
fun MapSearchField(
    modifier: Modifier = Modifier,
    query: String = "",
    onQueryChange: (String) -> Unit = {},
    onSearch: () -> Unit = {},
) {
    val colors = LocalAtlasColors.current
    val label = stringResource(R.string.map_search_countries)
    var active by rememberSaveable { mutableStateOf(false) }
    val editing = active || query.isNotEmpty()
    val focusRequester = remember { FocusRequester() }
    var wasFocused by remember { mutableStateOf(false) }
    LaunchedEffect(active) { if (active) focusRequester.requestFocus() }
    Surface(modifier.heightIn(min = 48.dp), shape = CircleShape, color = colors.surfaceRaised, shadowElevation = 4.dp) {
        Row(Modifier.padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Search, null, Modifier.size(22.dp), tint = colors.textPrimary)
            Spacer(Modifier.width(12.dp))
            if (!editing) Text(
                label, style = MapTypography.search, color = colors.textSecondary, maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).clickable(role = Role.Button) { active = true }
                    .padding(vertical = 12.dp).testTag("map-search"),
            ) else BasicTextField(
                value = query, onValueChange = onQueryChange,
                modifier = Modifier.weight(1f).padding(vertical = 12.dp).testTag("map-search")
                    .focusRequester(focusRequester)
                    .onFocusChanged {
                        if (it.isFocused) wasFocused = true
                        else if (wasFocused) { wasFocused = false; active = false }
                    }
                    .semantics { contentDescription = label },
                singleLine = true,
                textStyle = MapTypography.search.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.textPrimary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                decorationBox = { input ->
                    Box {
                        if (query.isEmpty()) Text(label, style = MapTypography.search, color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        input()
                    }
                },
            )
            if (query.isNotEmpty()) IconButton(onClick = { onQueryChange(""); active = true }) {
                Icon(Icons.Default.Close, stringResource(R.string.map_clear_search), tint = colors.textPrimary)
            } else Spacer(Modifier.width(12.dp))
        }
    }
}

@Preview(name = "MapSearchField", showBackground = true, widthDp = 280)
@Preview(name = "MapSearchField dark", showBackground = true, widthDp = 280, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MapSearchFieldPreview() = WanderTrackTheme { MapSearchField(Modifier.padding(16.dp)) }
