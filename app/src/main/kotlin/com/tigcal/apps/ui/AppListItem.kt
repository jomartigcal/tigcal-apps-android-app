package com.tigcal.apps.ui

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.tigcal.apps.App
import com.tigcal.apps.R
import com.tigcal.apps.ui.theme.TigcalAppsTheme

@Composable
fun AppListItem(
    app: App,
    onOpenApp: () -> Unit,
    onShareApp: () -> Unit,
    onClick: () -> Unit
) {
    ListItem(
        modifier = Modifier
            .height(IntrinsicSize.Min)
            .clickable(onClick = onClick),
        headlineContent = { Text(text = app.name.orEmpty(), fontWeight = FontWeight.Bold) },
        supportingContent = {
            if (app.link.isNotEmpty()) {
                Text(
                    text = app.link,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontStyle = FontStyle.Italic
                )
            }
        },
        leadingContent = {
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxHeight()
            ) {
                if (app.icon != 0) {
                    Image(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(
                                width = 2.dp,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape
                            ),
                        painter = painterResource(app.icon),
                        contentDescription = null,
                    )
                }
            }

        },
        trailingContent = {
            Row(
                modifier = Modifier.fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (app.isAndroid) {
                    IconButton(onClick = onOpenApp) {
                        Icon(
                            painter = painterResource(if (app.isInstalled) R.drawable.ic_open else R.drawable.ic_install),
                            contentDescription = stringResource(if (app.isInstalled) R.string.action_open else R.string.action_install)
                        )
                    }
                }
                if (app.link.isNotEmpty()) {
                    IconButton(onClick = onShareApp) {
                        Icon(
                            painter = painterResource(R.drawable.ic_share),
                            contentDescription = stringResource(R.string.action_share)
                        )
                    }
                }
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
fun AndroidAppListItemPreview(installed: Boolean = true) {
    TigcalAppsTheme {
        AppListItem(
            app = App(
                name = "MP2 Calc",
                icon = R.drawable.ic_app_mp2_calc,
                link = "https://play.google.com/store/apps/details?id=com.sweldongpinoy.mp2calc",
                isAndroid = true,
                isInstalled = installed
            ),
            onOpenApp = {},
            onShareApp = {},
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AndroidUninstalledAppListItemPreview() {
    AndroidAppListItemPreview(installed = false)
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun WebAppListItemPreview() {
    TigcalAppsTheme {
        AppListItem(
            app = App(
                name = "Sweldong Pinoy",
                icon = R.drawable.ic_app_sweldong_pinoy,
                link = "https://www.sweldongpinoy.com",
                isAndroid = false,
            ),
            onOpenApp = {},
            onShareApp = {},
            onClick = {}
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun OtherAppListItemPreview() {
    TigcalAppsTheme {
        AppListItem(
            app = App(
                name = "Tigcal Tech",
                icon = R.drawable.ic_app_tigcal_apps_and_projects,
                link = "",
                isAndroid = false,
            ),
            onOpenApp = {},
            onShareApp = {},
            onClick = {}
        )
    }
}
