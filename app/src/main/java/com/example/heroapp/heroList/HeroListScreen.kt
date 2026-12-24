package com.example.heroapp.heroList

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.heroapp.data.remote.responses.models.HeroListEntry
import com.example.heroapp.ui.components.HeroAvatar
import com.example.heroapp.util.capitalizeFirst

private val HeroGradientColors = listOf(Color(0xFF243B55), Color(0xFF141E30))

@Composable
fun HeroListScreen(
    navController: NavController,
    viewModel: HeroListViewModel = hiltViewModel()
) {
    Scaffold(
        containerColor = HeroGradientColors.first(),
        topBar = {
            SearchBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 8.dp),
                onSearch = { query ->
                    viewModel.loadHeroList(query)
                }
            )
        }
    ) { innerPadding ->
        HeroGrid(
            heroList = viewModel.heroList,
            isLoading = viewModel.isLoading,
            errorMessage = viewModel.errorMessage,
            dominantColors = viewModel.dominantColors,
            onHeroClick = { entry, color ->
                navController.navigate("hero_detail_screen/${color.toArgb()}/${entry.id}")
            },
            onBitmapLoaded = { heroId, bitmap ->
                viewModel.extractDominantColor(heroId, bitmap)
            },
            onRetry = viewModel::retry,
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(HeroGradientColors))
                .padding(innerPadding)
        )
    }
}

@Composable
fun SearchBar(
    modifier: Modifier = Modifier,
    onSearch: (String) -> Unit = {}
) {
    var text by rememberSaveable { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    TextField(
        value = text,
        onValueChange = { text = it },
        singleLine = true,
        shape = RoundedCornerShape(30.dp),
        placeholder = { Text("Search a superhero...") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
        trailingIcon = {
            if (text.isNotEmpty()) {
                IconButton(onClick = { text = "" }) {
                    Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = {
                keyboardController?.hide()
                onSearch(text)
            }
        ),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color(0xFFE5E7EB),
            unfocusedContainerColor = Color(0xFFD1D5DB),
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedLeadingIconColor = Color(0xFF141E30),
            unfocusedLeadingIconColor = Color(0xFF374151),
            focusedTrailingIconColor = Color(0xFF141E30),
            unfocusedTrailingIconColor = Color(0xFF374151)
        ),
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(30.dp))
    )
}

@Composable
fun HeroEntry(
    entry: HeroListEntry,
    dominantColor: Color,
    onClick: (HeroListEntry, Color) -> Unit,
    onBitmapLoaded: (String, android.graphics.Bitmap) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .aspectRatio(0.9f)
            .background(
                Brush.verticalGradient(
                    listOf(
                        dominantColor.copy(alpha = 0.7f),
                        Color(0xFF2B3544)
                    )
                )
            )
            .clickable { onClick(entry, dominantColor) }
            .padding(10.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            HeroAvatar(
                heroId = entry.id,
                heroName = entry.heroName,
                imageUrl = entry.imageUrl,
                allowHardware = false,
                onBitmapLoaded = { bitmap -> onBitmapLoaded(entry.id, bitmap) },
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(0.85f)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = entry.heroName.capitalizeFirst(),
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun HeroGrid(
    heroList: List<HeroListEntry>,
    isLoading: Boolean,
    errorMessage: String?,
    dominantColors: Map<String, Color>,
    onHeroClick: (HeroListEntry, Color) -> Unit,
    onBitmapLoaded: (String, android.graphics.Bitmap) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val defaultCardColor = Color(0xFF475569)

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        when {
            isLoading && heroList.isEmpty() -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(64.dp),
                    color = Color(0xFFFFC400),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            errorMessage != null && heroList.isEmpty() -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = errorMessage,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onRetry) {
                        Text("Retry")
                    }
                }
            }

            !isLoading && heroList.isEmpty() -> {
                Text(
                    text = "No superheroes found. Try another name.",
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(24.dp)
                )
            }

            else -> {
                LazyVerticalGrid(
                    modifier = Modifier.fillMaxSize(),
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(
                        items = heroList,
                        key = { it.id },
                        contentType = { "hero_card" }
                    ) { heroEntry ->
                        HeroEntry(
                            entry = heroEntry,
                            dominantColor = dominantColors[heroEntry.id] ?: defaultCardColor,
                            onClick = onHeroClick,
                            onBitmapLoaded = onBitmapLoaded
                        )
                    }
                }

                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(56.dp),
                        color = Color(0xFFFFC400),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }
    }
}
