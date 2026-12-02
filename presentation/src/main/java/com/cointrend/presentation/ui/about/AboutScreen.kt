package com.cointrend.presentation.ui.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cointrend.presentation.R
import com.cointrend.presentation.commoncomposables.SectionTitle
import com.cointrend.presentation.models.REPOSITORY_DONATE_URL
import com.cointrend.presentation.models.REPOSITORY_ISSUES_URL
import com.cointrend.presentation.models.REPOSITORY_RELEASES_URL
import com.cointrend.presentation.models.REPOSITORY_URL
import com.cointrend.presentation.models.SUPPORT_EMAIL
import com.cointrend.presentation.models.Screen
import com.cointrend.presentation.theme.StocksDarkSelectedChip
import dev.olshevski.navigation.reimagined.NavController
import dev.olshevski.navigation.reimagined.pop


private val defaultHorizontalPadding = 16.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    navController: NavController<Screen>,
    playStoreCoinTrendPackageName: String,
    onLinkClick: (String) -> Unit,
    onEmailClick: (String, String) -> Unit,
    onPlayStoreClick: () -> Unit
) {

    Scaffold(
        modifier = Modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = "About") },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.pop()
                    }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back_ios),
                            contentDescription = "Return to previous screen",
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                },
            )
        }
    ) { padding ->


        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
        ) {

            item {
                Spacer(modifier = Modifier.size(32.dp))
            }

            item {
                CoinTrend(modifier = Modifier.fillMaxWidth())
            }

            item {
                Spacer(modifier = Modifier.size(16.dp))
            }

            item {
                SectionTitle(
                    title = "Source Code", modifier = Modifier.padding(
                        defaultHorizontalPadding
                    )
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .background(
                            color = StocksDarkSelectedChip,
                            shape = MaterialTheme.shapes.large
                        ),
                ) {
                    SectionInfoItemAbout(
                        name = "GitHub",
                        info = REPOSITORY_URL,
                        image = R.drawable.ic_github,
                        showDivider = true,
                        onClick = {
                            onLinkClick(REPOSITORY_URL)
                        }
                    )
                    SectionInfoItemAbout(
                        name = "Changelog",
                        info = REPOSITORY_RELEASES_URL,
                        image = R.drawable.ic_github,
                        showDivider = false,
                        onClick = {
                            onLinkClick(REPOSITORY_RELEASES_URL)
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.size(16.dp))
            }

            item {
                SectionTitle(
                    title = "Contact", modifier = Modifier.padding(
                        defaultHorizontalPadding
                    )
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .background(
                            color = StocksDarkSelectedChip,
                            shape = MaterialTheme.shapes.large
                        ),
                ) {
                    SectionInfoItemAbout(
                        name = "Email",
                        info = SUPPORT_EMAIL,
                        image = R.drawable.ic_mail,
                        showDivider = true,
                        onClick = {
                            onEmailClick(
                                SUPPORT_EMAIL,
                                "[CoinTrend App Support]"
                            )
                        }
                    )
                    SectionInfoItemAbout(
                        name = "GitHub Issues",
                        info = REPOSITORY_ISSUES_URL,
                        image = R.drawable.ic_github,
                        showDivider = false,
                        onClick = {
                            onLinkClick(REPOSITORY_ISSUES_URL)
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.size(16.dp))
            }

            item {
                SectionTitle(
                    title = "Support", modifier = Modifier.padding(
                        defaultHorizontalPadding
                    )
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .background(
                            color = StocksDarkSelectedChip,
                            shape = MaterialTheme.shapes.large
                        ),
                ) {
                    SectionInfoItemAbout(
                        name = "Donate",
                        info = REPOSITORY_DONATE_URL,
                        image = R.drawable.ic_donate,
                        showDivider = true,
                        onClick = {
                            onLinkClick(REPOSITORY_DONATE_URL)
                        }
                    )
                    SectionInfoItemAbout(
                        name = "Rate on Google Play",
                        info = "https://play.google.com/store/apps/details?id=$playStoreCoinTrendPackageName",
                        image = R.drawable.ic_google_play,
                        showDivider = false,
                        onClick = {
                            onPlayStoreClick()
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.size(32.dp))
            }

        }
    }
}

@Composable
private fun CoinTrend(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            modifier = Modifier
                .requiredHeight(120.dp),
            contentDescription = "CoinTrend logo icon",
            contentScale = ContentScale.Fit,
            painter = painterResource(id = R.drawable.ic_launcher),
        )
        Text(
            modifier = Modifier.padding(top = 2.dp),
            text = "CoinTrend",
            fontSize = MaterialTheme.typography.bodyLarge.lineHeight,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun SectionInfoItemAbout(
    name: String,
    info: String?,
    image: Int,
    showDivider: Boolean,
    onClick: () -> Unit
) {
    val showInfo by remember {
        derivedStateOf {
            info?.isNotBlank() ?: false
        }
    }

    Row(
        modifier = Modifier
            .clickable { onClick.invoke() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {

        Image(
            modifier = Modifier
                .size(size = 30.dp)
                .clip(shape = MaterialTheme.shapes.small),
            painter = painterResource(id = image),
            contentDescription = null
        )
        Column {
            Text(
                text = name,
                fontWeight = FontWeight.Bold,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1
            )

            if (showInfo) {
                Spacer(modifier = Modifier.size(2.dp))
                Text(
                    text = info.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
    if (showDivider) {
        HorizontalDivider(
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .alpha(.2f),
            color = Color.White
        )
    }
}