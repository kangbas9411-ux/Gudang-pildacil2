package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun PlayfulScreenBackground(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val isDark = isSystemInDarkTheme()
  val overlayColor = if (isDark) {
    Color(0xD60C1713)
  } else {
    Color(0x92FDFBF5)
  }

  Box(modifier = modifier.fillMaxSize()) {
    Image(
      painter = painterResource(id = R.drawable.img_screen_backdrop),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(overlayColor),
    )
    content()
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CartoonHeroTopBar(
  totalSpeeches: Int,
  practicedCount: Int,
  favoriteCount: Int,
  lastReadId: Int?,
  onOpenLastRead: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = MaterialTheme.shapes.extraLarge,
    shadowElevation = 4.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(MaterialTheme.shapes.extraLarge),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_banner_anak_kartun),
        contentDescription = "Ilustrasi kartun anak Islami ceria di bar atas",
        contentScale = ContentScale.Crop,
        alignment = Alignment.CenterEnd,
        modifier = Modifier.matchParentSize(),
      )

      Box(
        modifier = Modifier
          .matchParentSize()
          .background(
            Brush.horizontalGradient(
              0.0f to Color(0xF0083D2F),
              0.52f to Color(0xD90A4D3B),
              0.82f to Color(0x660B5440),
              1.0f to Color(0x220B5440),
            )
          )
      )

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 20.dp, top = 18.dp, bottom = 18.dp, end = 92.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(99.dp),
          color = Color(0x3DFCE9C5),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoStories,
              contentDescription = null,
              tint = Color(0xFFFCE9C5),
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = "$totalSpeeches NASKAH LENGKAP",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFFFCE9C5),
              fontWeight = FontWeight.Bold,
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = stringResource(R.string.hero_title),
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = Color.White,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = stringResource(R.string.hero_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFFE9F5EF),
        )

        Spacer(modifier = Modifier.height(14.dp))

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          CartoonStatChip(text = "$practicedCount Terlatih")
          CartoonStatChip(text = "$favoriteCount Favorit")
          if (lastReadId != null) {
            Surface(
              shape = RoundedCornerShape(99.dp),
              color = Color(0xFFE5A93B),
              modifier = Modifier
                .clip(RoundedCornerShape(99.dp))
                .clickable { onOpenLastRead(lastReadId) },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.PlayArrow,
                  contentDescription = null,
                  tint = Color(0xFF281900),
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "Lanjut #$lastReadId",
                  style = MaterialTheme.typography.labelMedium,
                  color = Color(0xFF281900),
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun CartoonSectionTopBar(
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
  applyStatusBarPadding: Boolean = false,
  roundedBottom: Boolean = true,
  navigationIcon: (@Composable () -> Unit)? = null,
  actions: @Composable RowScope.() -> Unit = {},
) {
  val shape = if (roundedBottom) {
    RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
  } else {
    RoundedCornerShape(0.dp)
  }

  Surface(
    shape = shape,
    shadowElevation = 4.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(shape),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_banner_anak_kartun),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        alignment = Alignment.CenterEnd,
        modifier = Modifier.matchParentSize(),
      )

      Box(
        modifier = Modifier
          .matchParentSize()
          .background(
            Brush.horizontalGradient(
              0.0f to Color(0xF2083D2F),
              0.58f to Color(0xDC0B523F),
              0.88f to Color(0x880B523F),
              1.0f to Color(0x550B523F),
            )
          )
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .then(if (applyStatusBarPadding) Modifier.statusBarsPadding() else Modifier)
          .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (navigationIcon != null) {
          navigationIcon()
        } else {
          Spacer(modifier = Modifier.size(10.dp))
        }

        Column(
          modifier = Modifier
            .weight(1f)
            .padding(horizontal = 4.dp),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFE3F4EC),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          content = actions,
        )
      }
    }
  }
}

@Composable
private fun CartoonStatChip(text: String) {
  Surface(
    shape = RoundedCornerShape(99.dp),
    color = Color(0x36FFFFFF),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      color = Color.White,
      modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
    )
  }
}
