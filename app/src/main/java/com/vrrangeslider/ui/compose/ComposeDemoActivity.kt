package com.vrrangeslider.ui.compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vrrangeslider.R
import com.vrrangeslider.ui.compose.components.GradientHero
import com.vrrangeslider.ui.compose.demos.SliderDemos
import com.vrrangeslider.ui.compose.theme.ShowcaseTheme

class ComposeDemoActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        setContent {
            ShowcaseTheme { GalleryScreen(onBack = ::finish) }
        }
    }
}

@Composable
private fun GalleryScreen(onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        GradientHero(Modifier.fillMaxWidth()) {
            Column(
                Modifier
                    .statusBarsPadding()
                    .padding(bottom = 56.dp),
            ) {
                IconButton(onClick = onBack, modifier = Modifier.padding(start = 4.dp, top = 4.dp)) {
                    Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.navigate_up), tint = Color.White)
                }
                Text(
                    stringResource(R.string.screen_xml_title),
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 28.sp),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
                Text(
                    stringResource(R.string.screen_compose_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 4.dp),
                )
            }
        }
        val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .overlapAbove(HERO_OVERLAP),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = bottom + 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(SliderDemos.all.size) { index -> Entrance(index) { SliderDemos.all[index]() } }
            item { Spacer(Modifier.fillMaxWidth().height(8.dp)) }
        }
    }
}

@Composable
private fun Entrance(index: Int, content: @Composable () -> Unit) {
    val progress = remember { Animatable(if (index < ENTRANCE_COUNT) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (progress.value < 1f) progress.animateTo(1f, tween(420, delayMillis = index * 70, easing = FastOutSlowInEasing))
    }
    Box(
        Modifier.graphicsLayer {
            alpha = progress.value
            translationY = (1f - progress.value) * 48.dp.toPx()
        },
    ) { content() }
}

private fun Modifier.overlapAbove(overlap: Dp): Modifier = layout { measurable, constraints ->
    val extra = overlap.roundToPx()
    val height = if (constraints.hasBoundedHeight) constraints.maxHeight else 0
    val placeable = measurable.measure(constraints.copy(minHeight = height + extra, maxHeight = height + extra))
    layout(placeable.width, height) { placeable.place(0, -extra) }
}

private const val ENTRANCE_COUNT = 4
private val HERO_OVERLAP = 40.dp
