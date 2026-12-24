package com.example.heroapp.favoriteHeroes

import android.graphics.Bitmap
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.heroapp.data.room.FavoriteHero
import com.example.heroapp.ui.components.HeroAvatar
import com.example.heroapp.util.capitalizeFirst

private val FavoriteGradientColors = listOf(Color(0xFF243B55), Color(0xFF141E30))
private val GoldAccent = Color(0xFFFFC400)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteHeroListScreen(
    navController: NavController,
    viewModel: FavoriteHeroViewModel = hiltViewModel()
) {
    val gradientColors = listOf(Color(0xFF243B55), Color(0xFF141E30))

    val favHeroList by viewModel.allFavoriteHeroes.collectAsState(initial = emptyList())

    Scaffold(
        containerColor = FavoriteGradientColors.first(),
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = FavoriteGradientColors.first()
                ),
                title = {
                    Text(
                        text = "FAVORITES",
                        color = GoldAccent,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            )
        }
    ) { innerPadding ->
        FavoriteHeroGrid(
            heroList = favHeroList,
            dominantColors = viewModel.dominantColors,
            onHeroClick = { entry, color ->
                navController.navigate("hero_detail_screen/${color.toArgb()}/${entry.id}")
            },
            onBitmapLoaded = viewModel::extractDominantColor,
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(FavoriteGradientColors))
                .padding(innerPadding)
        )
    }
}

@Composable
private fun FavoriteHeroEntry(
    entry: FavoriteHero,
    dominantColor: Color,
    onClick: (FavoriteHero, Color) -> Unit,
    onBitmapLoaded: (String, Bitmap) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = GoldAccent,
                spotColor = GoldAccent
            )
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
                heroName = entry.name,
                imageUrl = entry.image,
                allowHardware = false,
                onBitmapLoaded = { bitmap -> onBitmapLoaded(entry.id, bitmap) },
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(0.85f)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = entry.name.capitalizeFirst(),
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
private fun FavoriteHeroGrid(
    heroList: List<FavoriteHero>,
    dominantColors: Map<String, Color>,
    onHeroClick: (FavoriteHero, Color) -> Unit,
    onBitmapLoaded: (String, Bitmap) -> Unit,
    modifier: Modifier = Modifier
) {
    val defaultCardColor = Color(0xFF475569)

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        if (heroList.isEmpty()) {
            Text(
                text = "No favorites yet.\nTap the star on a hero's detail screen to add one.",
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(24.dp)
            )
        } else {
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
                    contentType = { "favorite_hero_card" }
                ) { heroEntry ->
                    FavoriteHeroEntry(
                        entry = heroEntry,
                        dominantColor = dominantColors[heroEntry.id] ?: defaultCardColor,
                        onClick = onHeroClick,
                        onBitmapLoaded = onBitmapLoaded
                    )
                }
            }
        }
    }
}
