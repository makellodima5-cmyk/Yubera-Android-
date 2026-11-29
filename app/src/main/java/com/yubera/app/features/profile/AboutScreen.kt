package com.yubera.app.features.profile

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.work.WorkInfo
import com.yubera.app.BuildConfig
import com.yubera.app.R
import com.yubera.app.core.ui.components.YuberaLogo
import com.yubera.app.core.ui.components.rememberYuberaPressInteractionSource
import com.yubera.app.core.ui.components.yuberaPressScale
import com.yubera.app.core.ui.theme.YuberaMuted
import com.yubera.app.core.ui.theme.YuberaOnBackground
import com.yubera.app.core.ui.theme.YuberaPrimary
import com.yubera.app.core.ui.theme.YuberaSurface
import com.yubera.app.features.updates.AppUpdateCheckResult

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val update by viewModel.appUpdate.collectAsState()
    val updateStatus = when (val result = update.checkResult) {
        AppUpdateCheckResult.UpToDate -> "У вас установлена последняя версия"
        is AppUpdateCheckResult.Available -> "Доступно обновление ${result.update.versionName}"
        is AppUpdateCheckResult.Failed -> "Не удалось проверить обновления. Повторите попытку."
        null -> null
    }
    val updateReadyToInstall = update.downloadWorkInfo?.state == WorkInfo.State.SUCCEEDED

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            YuberaLogo(width = 126.dp)
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val backInteraction = rememberYuberaPressInteractionSource()
            TextButton(
                onClick = onBack,
                modifier = Modifier.yuberaPressScale(backInteraction),
                interactionSource = backInteraction
            ) { Text("‹", color = YuberaOnBackground, style = MaterialTheme.typography.headlineSmall) }
            Text("О проекте", color = YuberaOnBackground, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Image(
            painter = painterResource(R.drawable.yubera_about_project_banner),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(164.dp).clip(RoundedCornerShape(18.dp)),
            contentScale = ContentScale.Crop
        )
        AboutCard(title = "Что такое YUBERA?") {
            Text(
                "YUBERA — это единая платформа для всех, кто любит аниме. Здесь ты можешь находить и отслеживать тайтлы, создавать собственные подборки, делиться ими с сообществом, читать новости и быть в курсе новых релизов.",
                color = YuberaMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        AboutCard(title = "Версия приложения") {
            Text("Версия ${BuildConfig.VERSION_NAME}", color = YuberaOnBackground, fontWeight = FontWeight.SemiBold)
            updateStatus?.let { Text(it, color = YuberaMuted, style = MaterialTheme.typography.bodySmall) }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = {
                        when {
                            updateReadyToInstall -> viewModel.createInstallIntent()?.let(context::startActivity)
                            update.availableUpdate != null -> viewModel.downloadUpdate()
                            else -> viewModel.checkForUpdates()
                        }
                    },
                    enabled = !update.isChecking && (update.availableUpdate == null || updateReadyToInstall || update.downloadWorkInfo?.state != WorkInfo.State.RUNNING),
                    colors = ButtonDefaults.buttonColors(containerColor = YuberaPrimary),
                    modifier = Modifier.weight(1f)
                ) {
                    if (update.isChecking || update.downloadWorkInfo?.state == WorkInfo.State.RUNNING) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = YuberaOnBackground)
                    } else {
                        Text(
                            when {
                                updateReadyToInstall -> "Установить"
                                update.availableUpdate != null -> "Скачать обновление"
                                else -> "Проверить обновления"
                            }
                        )
                    }
                }
                if (update.availableUpdate != null && !updateReadyToInstall && update.downloadWorkInfo?.state == WorkInfo.State.FAILED) {
                    TextButton(onClick = viewModel::downloadUpdate) { Text("Повторить") }
                }
            }
        }
        AboutCard(title = "Полезные ссылки") {
            AboutExternalLink("Наш Telegram", "Новости, анонсы и обновления", "https://t.me/yuberanime_news")
            AboutExternalLink("Telegram-сообщество", "Общение и сообщество", "https://t.me/Yubera_fandom")
        }
    }
}

@Composable
private fun AboutCard(title: String, content: @Composable () -> Unit) {
    Card(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = YuberaSurface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, color = YuberaOnBackground, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun AboutExternalLink(title: String, subtitle: String, url: String) {
    val context = LocalContext.current
    val interaction = rememberYuberaPressInteractionSource()
    TextButton(
        onClick = {
            val uri = Uri.parse(url)
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, uri).setPackage("org.telegram.messenger"))
            } catch (_: ActivityNotFoundException) {
                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            } catch (_: SecurityException) {
                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            }
        },
        modifier = Modifier.fillMaxWidth().yuberaPressScale(interaction),
        interactionSource = interaction
    ) {
        Column(Modifier.fillMaxWidth()) {
            Text(title, color = YuberaOnBackground, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = YuberaMuted, style = MaterialTheme.typography.bodySmall)
        }
    }
}
