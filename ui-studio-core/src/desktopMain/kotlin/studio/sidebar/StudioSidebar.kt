package studio.sidebar


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import studio.registry.StudioRegistry

@Composable
fun StudioSidebar(
    registry: StudioRegistry,
    selectedScreenId: String,
    searchRequestKey: Int,
    onScreenSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    val searchFocusRequester = remember { FocusRequester() }
    LaunchedEffect(searchRequestKey) {
        if (searchRequestKey > 0) searchFocusRequester.requestFocus()
    }
    val groups = registry.grouped(query)

    Column(
        modifier = modifier
            .fillMaxHeight()
            .padding(12.dp),
    ) {
        Text(
            text = "Previews",
            modifier = Modifier.padding(12.dp),
            style = MaterialTheme.typography.titleMedium,
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).focusRequester(searchFocusRequester),
        )
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            if (groups.isEmpty()) {
                Text(
                    text = "No screens found",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            groups.forEach { (kind, categories) ->
                Text(
                    text = kind.name + "s",
                    modifier = Modifier.padding(start = 12.dp, top = 16.dp, bottom = 4.dp),
                    style = MaterialTheme.typography.titleSmall,
                )
                categories.forEach { (category, previews) ->
                    Text(
                        text = category,
                        modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 2.dp),
                        style = MaterialTheme.typography.labelMedium,
                    )
                    previews.forEach { preview ->
                        NavigationDrawerItem(
                            label = { Text(preview.name) },
                            selected = selectedScreenId == preview.id,
                            onClick = { onScreenSelected(preview.id) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}
