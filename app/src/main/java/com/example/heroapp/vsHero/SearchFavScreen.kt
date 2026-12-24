package com.example.heroapp.vsHero

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.heroapp.data.room.FavoriteHero
import com.example.heroapp.domain.VSStates
import com.example.heroapp.ui.components.HeroAvatar
import com.example.heroapp.util.capitalizeFirst

private val SearchFavGradientColors = listOf(Color(0xFF243B55), Color(0xFF141E30))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchFavScreen(
    vsViewModel: VsViewModel = hiltViewModel()
) {
    val favHeroList by vsViewModel.allFavoriteHeroes.collectAsState()
    val currentState by vsViewModel.state.collectAsState()
    val slotId = (currentState as? VSStates.SettingUpSearch)?.slotId ?: 1

    BackHandler {
        vsViewModel.cancelSearch()
    }

    Scaffold(
        containerColor = SearchFavGradientColors.first(),
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = SearchFavGradientColors.first()
                ),
                navigationIcon = {
                    IconButton(onClick = vsViewModel::cancelSearch) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go back",
                            tint = Color.White
                        )
                    }
                },
                title = {
                    Text(
                        text = "CHOOSE FIGHTER $slotId",
                        color = Color(0xFFFFC400),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(SearchFavGradientColors))
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            if (favHeroList.isEmpty()) {
                Text(
                    text = "You don't have any favorite heroes yet.\nStar heroes from Home to battle with them!",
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
                        items = favHeroList,
                        key = { it.id },
                        contentType = { "fighter_card" }
                    ) { heroEntry ->
                        FighterEntry(
                            entry = heroEntry,
                            onClick = { vsViewModel.selectParticipant(heroEntry, slotId = slotId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FighterEntry(
    entry: FavoriteHero,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .aspectRatio(0.9f)
            .background(Color(0xFF334155))
            .clickable(onClick = onClick)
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
