package com.example.heroapp.heroDetail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.heroapp.R
import com.example.heroapp.data.remote.responses.Appearance
import com.example.heroapp.data.remote.responses.Biography
import com.example.heroapp.domain.model.Hero
import com.example.heroapp.domain.model.PowerStats
import com.example.heroapp.ui.components.HeroAvatar
import com.example.heroapp.util.HeroParse
import com.example.heroapp.util.capitalizeFirst
import com.example.heroapp.util.displayOrUnknown

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeroDetailScreen(
    dominantColor: Color,
    navController: NavController,
    heroImageSize: Dp = 180.dp,
    viewModel: HeroDetailViewModel = hiltViewModel()
) {
    val isFavorite by viewModel.isFavorite.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val topBarIconTint = if (dominantColor.luminance() > 0.5f) Color.Black else Color.White

    Scaffold(
        containerColor = dominantColor,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go back",
                            tint = topBarIconTint,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                },
                actions = {
                    val hero = (uiState as? HeroDetailUiState.Success)?.hero
                    if (hero != null) {
                        IconButton(onClick = { viewModel.toggleFavorite(hero) }) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                                tint = if (isFavorite) Color(0xFFFFC400) else topBarIconTint,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = dominantColor
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(dominantColor)
                .padding(innerPadding)
        ) {
            when (val state = uiState) {
                is HeroDetailUiState.Loading -> {
                    CircularProgressIndicator(
                        color = Color(0xFFFFC400),
                        modifier = Modifier
                            .size(64.dp)
                            .align(Alignment.Center)
                    )
                }

                is HeroDetailUiState.Error -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                    ) {
                        Text(
                            text = state.message,
                            color = topBarIconTint,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = viewModel::loadHero) {
                            Text("Retry")
                        }
                    }
                }

                is HeroDetailUiState.Success -> {
                    HeroDetailContent(
                        hero = state.hero,
                        heroImageSize = heroImageSize
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroDetailContent(
    hero: Hero,
    heroImageSize: Dp
) {
    val scrollState = rememberScrollState()
    val cardTopMargin = heroImageSize / 2f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = cardTopMargin, bottom = 24.dp)
            ) {
                HeroDetailSection(
                    heroInfo = hero,
                    modifier = Modifier.padding(
                        top = heroImageSize / 2f + 16.dp,
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 20.dp
                    )
                )
            }

            HeroAvatar(
                heroId = hero.id,
                heroName = hero.name,
                imageUrl = hero.image,
                modifier = Modifier
                    .size(heroImageSize)
                    .shadow(12.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
            )
        }
    }
}

@Composable
fun HeroDetailSection(
    heroInfo: Hero,
    modifier: Modifier = Modifier
) {
    val weight = (heroInfo.appearance.weight.getOrNull(1)
        ?: heroInfo.appearance.weight.firstOrNull())
        .displayOrUnknown()
    val height = (heroInfo.appearance.height.getOrNull(1)
        ?: heroInfo.appearance.height.firstOrNull())
        .displayOrUnknown()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = heroInfo.name.capitalizeFirst(),
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface
        )
        HeroRaceSection(info = heroInfo.appearance)
        HeroDetailDataSection(
            heroWeight = weight,
            heroHeight = height
        )
        Spacer(modifier = Modifier.height(8.dp))
        HeroBaseStats(powerstat = heroInfo.powerstats)
        Spacer(modifier = Modifier.height(16.dp))
        HeroBiography(biography = heroInfo.biography)
    }
}

@Composable
fun HeroRaceSection(info: Appearance) {
    val race = info.race.displayOrUnknown()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .height(35.dp)
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = race.capitalizeFirst(),
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun HeroDetailDataSection(
    heroWeight: String,
    heroHeight: String,
    sectionHeight: Dp = 72.dp
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        HeroDetailDataItem(
            dataValue = heroWeight,
            dataUnit = "",
            dataIcon = painterResource(id = R.drawable.weighticon),
            modifier = Modifier.weight(1f)
        )
        Spacer(
            modifier = Modifier
                .size(1.dp, sectionHeight)
                .background(Color.LightGray)
        )
        HeroDetailDataItem(
            dataValue = heroHeight,
            dataUnit = "",
            dataIcon = painterResource(id = R.drawable.baseline_height),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun HeroDetailDataItem(
    dataValue: String,
    dataUnit: String,
    dataIcon: Painter,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.padding(12.dp)
    ) {
        Icon(
            painter = dataIcon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "$dataValue$dataUnit",
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun HeroStats(
    statName: String,
    statValue: String,
    statMaxValue: Int,
    statColor: Color,
    height: Dp = 28.dp,
    animDuration: Int = 900,
    animDelay: Int = 0
) {
    val parsedValue = remember(statValue, statMaxValue) {
        (statValue.toIntOrNull() ?: 0).coerceIn(0, statMaxValue)
    }
    var animationPlayed by remember { mutableStateOf(false) }
    val curPercent by animateFloatAsState(
        targetValue = if (animationPlayed) parsedValue / statMaxValue.toFloat() else 0f,
        animationSpec = tween(durationMillis = animDuration, delayMillis = animDelay),
        label = "stat_bar_$statName"
    )
    LaunchedEffect(Unit) {
        animationPlayed = true
    }

    val trackColor = if (isSystemInDarkTheme()) Color(0xFF404040) else Color(0xFFE0E0E0)
    val labelColor = if (isSystemInDarkTheme()) Color.White else Color.Black

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(16.dp))
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(curPercent)
                .clip(RoundedCornerShape(16.dp))
                .background(statColor)
        )
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp)
        ) {
            Text(
                text = statName,
                fontWeight = FontWeight.Bold,
                color = labelColor
            )
            Text(
                text = (curPercent * statMaxValue).toInt().toString(),
                fontWeight = FontWeight.Bold,
                color = labelColor
            )
        }
    }
}

@Composable
fun HeroBaseStats(
    powerstat: PowerStats,
    animDelayPerItem: Int = 80
) {
    val maxBaseStat = 100
    var expanded by rememberSaveable { mutableStateOf(true) }

    val properties = remember(powerstat) {
        listOf(
            "Combat" to powerstat.combat,
            "Durability" to powerstat.durability,
            "Intelligence" to powerstat.intelligence,
            "Power" to powerstat.power,
            "Speed" to powerstat.speed,
            "Strength" to powerstat.strength
        )
    }

    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Powerstats",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { expanded = !expanded },
                    modifier = Modifier
                        .width(96.dp)
                        .height(38.dp)
                ) {
                    Text(if (expanded) "Hide" else "Show")
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = slideInVertically(initialOffsetY = { 24 }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { 24 }) + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                ) {
                    properties.forEachIndexed { index, (statName, statValue) ->
                        HeroStats(
                            statName = statName,
                            statValue = statValue,
                            statMaxValue = maxBaseStat,
                            statColor = HeroParse.parseStatToColor(statName),
                            animDelay = index * animDelayPerItem
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun BiographyItem(
    title: String,
    value: String
) {
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
        Text(
            text = value,
            fontSize = 14.sp
        )
    }
}

@Composable
fun HeroBiography(biography: Biography) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Biography",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { expanded = !expanded },
                    modifier = Modifier
                        .width(96.dp)
                        .height(38.dp)
                ) {
                    Text(if (expanded) "Hide" else "Show")
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = slideInVertically(initialOffsetY = { 24 }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { 24 }) + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                ) {
                    BiographyItem("Full Name:", biography.fullName.displayOrUnknown())
                    BiographyItem("Alter Egos:", biography.alterEgos.displayOrUnknown())
                    BiographyItem(
                        "Aliases:",
                        biography.aliases.filter { it.isNotBlank() && it != "-" }.joinToString().displayOrUnknown()
                    )
                    BiographyItem("Place of birth:", biography.placeOfBirth.displayOrUnknown())
                    BiographyItem("First Appearance:", biography.firstAppearance.displayOrUnknown())
                    BiographyItem("Publisher:", biography.publisher.displayOrUnknown())
                    BiographyItem("Alignment:", biography.alignment.displayOrUnknown().capitalizeFirst())
                }
            }
        }
    }
}
