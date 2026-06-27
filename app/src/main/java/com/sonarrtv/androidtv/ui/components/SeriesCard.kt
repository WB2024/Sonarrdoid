package com.sonarrtv.androidtv.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.sonarrtv.androidtv.data.api.model.Series
import com.sonarrtv.androidtv.ui.theme.*

@Composable
fun SeriesCard(
    series: Series,
    posterUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        if (isFocused) SonarrTeal else Color.Transparent,
        label = "cardBorder"
    )

    val stats = series.statistics
    val hasEpisodes = (stats?.episodeFileCount ?: 0) > 0

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .border(3.dp, borderColor, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .background(SonarrCard)
        ) {
            AsyncImage(
                model = posterUrl,
                contentDescription = series.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(Modifier.align(Alignment.TopEnd).padding(6.dp)) {
                when {
                    hasEpisodes -> StatusBadge("✓", SonarrGreen)
                    series.monitored -> StatusBadge("●", SonarrOrange)
                }
            }
            if (series.ended) {
                Box(Modifier.align(Alignment.TopStart).padding(6.dp)) {
                    StatusBadge("Ended", SonarrMuted)
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isFocused) SonarrSurface else SonarrCard)
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Text(
                text = if (series.year > 0) "${series.title} (${series.year})" else series.title,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isFocused) SonarrWhite else SonarrMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
