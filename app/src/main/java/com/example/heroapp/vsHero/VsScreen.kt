package com.example.heroapp.vsHero

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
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

private val VsGradientColors = listOf(Color(0xFF243B55), Color(0xFF141E30))
private val GoldAccent = Color(0xFFFFC400)

@Composable
fun VsScreen(
    viewModel: VsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(VsGradientColors))
    ) {
        when (val current = state) {
            is VSStates.NoActiveMatch -> NoActiveMatchScreen(onStartMatch = viewModel::startMatch)
            is VSStates.SettingUpMatch -> SettingUpMatchScreen(
                state = current,
                onSelectSlot = viewModel::onCellSelect
            )
            is VSStates.SettingUpSearch -> SearchFavScreen(vsViewModel = viewModel)
            is VSStates.SetupComplete -> SetUpCompleteScreen(
                state = current,
                onSelectSlot = viewModel::onCellSelect,
                onFightClick = viewModel::startFight
            )
            is VSStates.RollingDice -> RollingDiceScreen(viewModel = viewModel)
            is VSStates.Battling -> BattleScreen(
                state = current,
                onFightClick = viewModel::startFight
            )
            is VSStates.Winner -> WinnerScreen(
                state = current,
                onReturnClick = viewModel::returnToStart
            )
        }
    }
}

@Composable
private fun NoActiveMatchScreen(onStartMatch: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "HERO VS HERO",
            color = GoldAccent,
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Pick two favorites and roll the dice to battle across random stats. First to 3 wins!",
            color = Color.White.copy(alpha = 0.85f),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))
        Button(
            onClick = onStartMatch,
            contentPadding = PaddingValues(horizontal = 36.dp, vertical = 14.dp)
        ) {
            Text(text = "BEGIN", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
private fun SettingUpMatchScreen(
    state: VSStates.SettingUpMatch,
    onSelectSlot: (Int) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "SELECT YOUR\nHEROES",
            color = GoldAccent,
            textAlign = TextAlign.Center,
            fontSize = 38.sp,
            lineHeight = 42.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(bottom = 36.dp)
        )
        VSHeroSection(
            firstHero = state.firstContestant,
            secondHero = state.secondContestant,
            onSlotClick = onSelectSlot
        )
    }
}

@Composable
private fun SetUpCompleteScreen(
    state: VSStates.SetupComplete,
    onSelectSlot: (Int) -> Unit,
    onFightClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 32.dp)
    ) {
        Text(
            text = "READY TO FIGHT",
            color = GoldAccent,
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        VSHeroSection(
            firstHero = state.firstContestant,
            secondHero = state.secondContestant,
            onSlotClick = onSelectSlot
        )
        FightButton(onClick = onFightClick)
    }
}

@Composable
private fun RollingDiceScreen(viewModel: VsViewModel) {
    val diceValue by viewModel.diceResult.collectAsState()
    val isEnabled by viewModel.isRollEnabled.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val statName = viewModel.getPowerStat(diceValue)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "CATEGORY",
                color = GoldAccent,
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = statName,
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }

        Box(contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(viewModel.imageResource(diceValue)),
                contentDescription = "Roll dice for $statName",
                modifier = Modifier
                    .size(180.dp)
                    .alpha(if (isEnabled) 1f else 0.6f)
                    .clickable(enabled = isEnabled) { viewModel.rollDice() }
            )
            if (!isEnabled) {
                CircularProgressIndicator(color = GoldAccent)
            }
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage.orEmpty(),
                color = Color(0xFFFF8A80),
                textAlign = TextAlign.Center
            )
        } else {
            Text(
                text = if (isEnabled) "Tap the dice to roll!" else "Comparing stats...",
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BattleScreen(
    state: VSStates.Battling,
    onFightClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        VSHeroSection(
            firstHero = state.firstContestant,
            secondHero = state.secondContestant,
            onSlotClick = null
        )
        ScoreSection(state = state)
        HeroVsStats(
            state = state,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 12.dp)
        )
        FightButton(onClick = onFightClick)
    }
}

@Composable
private fun WinnerScreen(
    state: VSStates.Winner,
    onReturnClick: () -> Unit
) {
    val hero = state.hero
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.padding(top = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = hero?.name?.capitalizeFirst() ?: "DRAW!",
                color = GoldAccent,
                fontSize = 38.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.ExtraBold
            )
            if (hero != null) {
                Text(
                    text = "WINS!",
                    color = Color.White,
                    fontSize = 32.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        if (hero != null) {
            HeroAvatar(
                heroId = hero.id,
                heroName = hero.name,
                imageUrl = hero.image,
                modifier = Modifier
                    .size(220.dp)
                    .clip(RoundedCornerShape(24.dp))
            )
        }

        Button(
            onClick = onReturnClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            contentPadding = PaddingValues(vertical = 14.dp)
        ) {
            Text("RETURN", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun VSHeroSection(
    firstHero: FavoriteHero?,
    secondHero: FavoriteHero?,
    onSlotClick: ((Int) -> Unit)?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HeroCard(
            entry = firstHero,
            onClick = onSlotClick?.let { callback -> { callback(1) } },
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "VS",
            color = GoldAccent,
            textAlign = TextAlign.Center,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold
        )
        HeroCard(
            entry = secondHero,
            onClick = onSlotClick?.let { callback -> { callback(2) } },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun HeroCard(
    entry: FavoriteHero?,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .height(220.dp)
            .clip(RoundedCornerShape(16.dp))
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF334155))
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (entry != null) {
                HeroAvatar(
                    heroId = entry.id,
                    heroName = entry.name,
                    imageUrl = entry.image,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = entry.name.capitalizeFirst(),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Select hero",
                    tint = GoldAccent,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Select Hero",
                    color = Color.White.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ScoreSection(state: VSStates.Battling) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        ScoreCard(score = state.winsFirstContestant, accent = Color(0xFF3B82F6))
        Text(
            text = "-",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        ScoreCard(score = state.winsSecondContestant, accent = Color(0xFFEF4444))
    }
}

@Composable
private fun ScoreCard(
    score: Int,
    accent: Color
) {
    ElevatedCard(
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.size(76.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(accent.copy(alpha = 0.85f))
        ) {
            Text(
                text = score.toString(),
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun FightButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 40.dp, vertical = 14.dp)
    ) {
        Text("FIGHT", fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
private fun RoundRow(
    statIcon: Int,
    firstHeroStatValue: Int,
    secondHeroStatValue: Int,
    animDelay: Int
) {
    val barColor = when {
        firstHeroStatValue > secondHeroStatValue -> Color(0xFF3B82F6)
        firstHeroStatValue < secondHeroStatValue -> Color(0xFFEF4444)
        else -> Color(0xFFF59E0B)
    }
    var played by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = tween(durationMillis = 400, delayMillis = animDelay),
        label = "round_row_alpha"
    )
    LaunchedEffect(Unit) { played = true }

    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(alpha)
            .clip(RoundedCornerShape(12.dp))
            .background(barColor.copy(alpha = 0.85f))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = firstHeroStatValue.toString(),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        Image(
            painter = painterResource(statIcon),
            contentDescription = null,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = secondHeroStatValue.toString(),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

@Composable
private fun HeroVsStats(
    state: VSStates.Battling,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFF1E293B),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    text = "Rounds",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                )
            }
            itemsIndexed(state.rounds) { index, round ->
                RoundRow(
                    statIcon = round.category,
                    firstHeroStatValue = round.statValue1,
                    secondHeroStatValue = round.statValue2,
                    animDelay = index * 60
                )
            }
        }
    }
}
