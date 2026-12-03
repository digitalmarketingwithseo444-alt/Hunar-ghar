package com.example.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.HunarGharLogoMark
import com.example.ui.theme.DarkBlackButton
import com.example.ui.theme.DarkGreenText
import com.example.ui.theme.DeepGreenSecondary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftLimeBackground
import com.example.ui.theme.WarmCreamCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onFinished: () -> Unit) {
  var visible by remember { mutableStateOf(false) }
  val scale by animateFloatAsState(
    targetValue = if (visible) 1f else 0.72f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "splash_logo_scale",
  )

  LaunchedEffect(Unit) {
    visible = true
    delay(1450L)
    onFinished()
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(EmeraldPrimary, DeepGreenSecondary, SoftLimeBackground)
        )
      )
      .statusBarsPadding()
      .navigationBarsPadding(),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(32.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = WarmCreamCard,
        shadowElevation = 12.dp,
        modifier = Modifier.size(136.dp).scale(scale),
      ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
          HunarGharLogoMark(size = 116.dp)
        }
      }

      Spacer(Modifier.height(28.dp))

      AnimatedVisibility(visible = visible, enter = fadeIn()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "HunarGhar",
            style = MaterialTheme.typography.displaySmall,
            color = WarmCreamCard,
          )
          Spacer(Modifier.height(8.dp))
          Text(
            text = "Your Skills, Your Home, Your Earnings.",
            style = MaterialTheme.typography.titleMedium,
            color = WarmCreamCard.copy(alpha = 0.94f),
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(6.dp))
          Text(
            text = "Empowering Women Entrepreneurs Across Pakistan",
            style = MaterialTheme.typography.bodySmall,
            color = WarmCreamCard.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
          )
        }
      }

      Spacer(Modifier.height(40.dp))

      LinearProgressIndicator(
        modifier = Modifier
          .width(160.dp)
          .height(5.dp)
          .clip(RoundedCornerShape(50)),
        color = WarmCreamCard,
        trackColor = WarmCreamCard.copy(alpha = 0.25f),
      )
    }
  }
}

private data class OnboardingPageData(
  val title: String,
  val subtitle: String,
  val imageRes: Int,
  val badge: String,
)

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
  val pages = remember {
    listOf(
      OnboardingPageData(
        title = "Discover Talented Women & Handmade Goods",
        subtitle = "Explore authentic embroidery, stitching, homemade delicacies, crafts, and home services created across Pakistan.",
        imageRes = R.drawable.img_onboarding_craft,
        badge = "15+ Craft & Service Categories",
      ),
      OnboardingPageData(
        title = "Showcase Your Skills & Earn From Home",
        subtitle = "Build your business profile, share photos of your creations, and manage enquiries effortlessly from your phone.",
        imageRes = R.drawable.img_hero_banner,
        badge = "Built for Women Entrepreneurs",
      ),
      OnboardingPageData(
        title = "Connect Directly With Customers Nationwide",
        subtitle = "Receive customer enquiries, chat on WhatsApp, earn trusted reviews, and grow your home business safely.",
        imageRes = R.drawable.img_hunarg_logo,
        badge = "Lahore • Karachi • Islamabad • Nationwide",
      ),
    )
  }

  val pagerState = rememberPagerState(pageCount = { pages.size })
  val scope = rememberCoroutineScope()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(SoftLimeBackground)
      .statusBarsPadding()
      .navigationBarsPadding()
      .padding(horizontal = 20.dp, vertical = 16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        HunarGharLogoMark(size = 36.dp)
        Text("HunarGhar", style = MaterialTheme.typography.titleMedium, color = DarkGreenText)
      }
      TextButton(
        onClick = onComplete,
        modifier = Modifier.testTag("onboarding_skip_button"),
      ) {
        Text("Skip", color = DarkGreenText, fontWeight = FontWeight.SemiBold)
      }
    }

    HorizontalPager(
      state = pagerState,
      modifier = Modifier.weight(1f).widthIn(max = 560.dp),
    ) { index ->
      val page = pages[index]
      Column(
        modifier = Modifier.fillMaxSize().padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Card(
          shape = MaterialTheme.shapes.extraLarge,
          colors = CardDefaults.cardColors(containerColor = WarmCreamCard),
          elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
          modifier = Modifier.fillMaxWidth().height(290.dp),
        ) {
          Image(
            painter = painterResource(id = page.imageRes),
            contentDescription = page.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = if (index == 2) ContentScale.Inside else ContentScale.Crop,
          )
        }
        Spacer(Modifier.height(24.dp))
        Surface(
          shape = RoundedCornerShape(50),
          color = EmeraldPrimary.copy(alpha = 0.14f),
        ) {
          Text(
            text = page.badge,
            style = MaterialTheme.typography.labelMedium,
            color = EmeraldPrimary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          )
        }
        Spacer(Modifier.height(14.dp))
        Text(
          text = page.title,
          style = MaterialTheme.typography.headlineMedium,
          color = DarkGreenText,
          textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Text(
          text = page.subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 8.dp),
        )
      }
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      repeat(pages.size) { i ->
        val selected = pagerState.currentPage == i
        Box(
          modifier = Modifier
            .height(8.dp)
            .width(if (selected) 28.dp else 8.dp)
            .clip(CircleShape)
            .background(if (selected) EmeraldPrimary else EmeraldPrimary.copy(alpha = 0.28f))
        )
      }
    }

    Spacer(Modifier.height(24.dp))

    val isLast = pagerState.currentPage == pages.lastIndex
    Button(
      onClick = {
        if (isLast) {
          onComplete()
        } else {
          scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
        }
      },
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 560.dp)
        .height(54.dp)
        .testTag(if (isLast) "onboarding_get_started_button" else "onboarding_next_button"),
      shape = MaterialTheme.shapes.medium,
      colors = ButtonDefaults.buttonColors(
        containerColor = DarkBlackButton,
        contentColor = PureWhite,
      ),
    ) {
      Text(
        text = if (isLast) "Get Started" else "Next",
        style = MaterialTheme.typography.titleMedium,
      )
      Spacer(Modifier.width(8.dp))
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
      )
    }
    Spacer(Modifier.height(8.dp))
  }
}
