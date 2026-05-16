package com.tigcal.apps.ui

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.tigcal.apps.R
import com.tigcal.apps.ui.theme.TigcalAppsTheme

private const val DEV_EMAIL = "dev@tigcal.com"
private const val DEV_WEBSITE = "https://www.tigcal.com"

@Composable
fun AboutDialog(modifier: Modifier = Modifier, onDismiss: () -> Unit) {
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(16.dp)
        ) {
            AboutDialogContent(appVersion = getAppVersion(context))
        }
    }
}

@Composable
fun AboutDialogContent(appVersion: String, modifier: Modifier = Modifier) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        val appName = stringResource(id = R.string.app_name)
        Text(
            text = stringResource(id = R.string.about_title, appName, appVersion),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        HorizontalDivider(
            color = MaterialTheme.colorScheme.primary
        )

        val textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = MaterialTheme.colorScheme.onSurface
        )
        val linkStyle = SpanStyle(
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
            textDecoration = TextDecoration.Underline
        )
        val uriHandler = LocalUriHandler.current
        AboutDeveloperSection(textStyle = textStyle, linkStyle = linkStyle) { link ->
            uriHandler.openUri(link)
        }
        ContactDeveloperSection(textStyle = textStyle, linkStyle = linkStyle) { link ->
            uriHandler.openUri(link)
        }
    }
}

@Composable
private fun AboutDeveloperSection(
    textStyle: TextStyle,
    linkStyle: SpanStyle,
    onClick: (String) -> Unit
) {
    val annotatedString = buildAnnotatedString {
        val aboutDev = stringResource(id = R.string.about_description)
        append(aboutDev)

        val developer = "Jomar Tigcal"
        val annotationTag = "website"
        val start = aboutDev.indexOf(developer)

        addLink(
            clickable = LinkAnnotation.Clickable(
                tag = annotationTag,
                styles = TextLinkStyles(style = linkStyle),
                linkInteractionListener = {
                    onClick(DEV_WEBSITE)
                }
            ),
            start = start,
            end = start + developer.length
        )
    }

    Text(
        text = annotatedString,
        style = textStyle,
    )
}

@Composable
private fun ContactDeveloperSection(
    textStyle: TextStyle,
    linkStyle: SpanStyle,
    onClick: (String) -> Unit
) {
    val annotatedString = buildAnnotatedString {
        val aboutContact = stringResource(id = R.string.about_contact_info, DEV_EMAIL)
        append(aboutContact)

        val emailTag = "email"
        val emailStart = aboutContact.indexOf(DEV_EMAIL)
        addLink(
            clickable = LinkAnnotation.Clickable(
                tag = emailTag,
                styles = TextLinkStyles(style = linkStyle),
                linkInteractionListener = {
                    onClick("mailto:$DEV_EMAIL")
                }
            ),
            start = emailStart,
            end = emailStart + DEV_EMAIL.length
        )
    }

    Text(
        text = annotatedString,
        style = textStyle,
    )
}

private fun getAppVersion(context: Context): String {
    return try {
        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName, PackageManager.PackageInfoFlags.of(0)
            )
        } else {
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        packageInfo?.versionName ?: ""
    } catch (e: PackageManager.NameNotFoundException) {
        Log.e("AboutDialog", "PackageManager in getAppVersion: " + e.localizedMessage)
        ""
    }
}

@Preview(showBackground = true)
@Composable
fun AboutDialogPreview() {
    TigcalAppsTheme {
        AboutDialogContent(
            appVersion = "X.Y.Z",
            modifier = Modifier.fillMaxSize().padding(16.dp)
        )
    }
}
