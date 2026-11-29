package com.yubera.app.features.profile

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
    val downloadState = update.downloadWorkInfo?.state
    val isDownloading = downloadState == WorkInfo.State.ENQUEUED ||
        downloadState == WorkInfo.State.RUNNING ||
        downloadState == WorkInfo.State.BLOCKED
    val updateReadyToInstall = downloadState == WorkInfo.State.SUCCEEDED
    val updateStatus = when {
        update.isChecking -> "Проверяем наличие обновлений…"
        isDownloading -> "Скачиваем обновление…"
        updateReadyToInstall -> "Обновление загружено и готово к установке."
        else -> when (val result = update.checkResult) {
            AppUpdateCheckResult.UpToDate -> "У вас установлена последняя версия"
            is AppUpdateCheckResult.Available -> "Доступно обновление ${result.update.versionName}"
            is AppUpdateCheckResult.Failed -> "Не удалось проверить обновления. Повторите попытку."
            null -> null
        }
    }
    val updateButtonLabel = when {
        update.isChecking -> "Проверка"
        isDownloading -> "Скачивание"
        updateReadyToInstall -> "Установить"
        update.availableUpdate != null -> if (downloadState == WorkInfo.State.FAILED) "Повторить" else "Скачать"
        else -> "Проверить"
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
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
            ) {
                Text("‹", color = YuberaOnBackground, style = MaterialTheme.typography.headlineSmall)
            }
            Text(
                "О проекте",
                color = YuberaOnBackground,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        Image(
            painter = painterResource(R.drawable.yubera_about_project_banner),
            contentDescription = "YUBERA — Твоя платформа для мира аниме",
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(164.dp).clip(RoundedCornerShape(18.dp)),
            contentScale = ContentScale.Crop
        )
        AboutCard(
            title = "Что такое YUBERA?",
            icon = { Icon(Icons.Default.Info, contentDescription = null, tint = YuberaPrimary, modifier = Modifier.size(20.dp)) }
        ) {
            Text(
                "YUBERA — это единая платформа для всех, кто любит аниме. Здесь ты можешь находить и отслеживать тайтлы, создавать собственные подборки, делиться ими с сообществом, читать новости и быть в курсе новых релизов.",
                color = YuberaMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        AboutCard(
            title = "Версия приложения",
            icon = { Icon(Icons.Default.Layers, contentDescription = null, tint = YuberaPrimary, modifier = Modifier.size(20.dp)) }
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Версия ${BuildConfig.VERSION_NAME}",
                        color = YuberaOnBackground,
                        fontWeight = FontWeight.SemiBold
                    )
                    updateStatus?.let {
                        Text(it, color = YuberaMuted, style = MaterialTheme.typography.bodySmall)
                    }
                    if (update.isMandatory) {
                        Text(
                            "Обновление обязательно",
                            color = YuberaPrimary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Button(
                    onClick = {
                        when {
                            updateReadyToInstall -> {
                                val installIntent = viewModel.createInstallIntent()
                                if (installIntent != null) context.startActivity(installIntent)
                                else Toast.makeText(context, "Не удалось подготовить установку. Повторите проверку.", Toast.LENGTH_SHORT).show()
                            }
                            update.availableUpdate != null -> viewModel.downloadUpdate()
                            else -> viewModel.checkForUpdates()
                        }
                    },
                    enabled = !update.isChecking && !isDownloading,
                    colors = ButtonDefaults.buttonColors(containerColor = YuberaPrimary),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (update.isChecking || isDownloading) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = YuberaOnBackground)
                    } else {
                        Icon(
                            if (updateReadyToInstall) Icons.Default.Layers else Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(updateButtonLabel, modifier = Modifier.padding(start = 6.dp), maxLines = 1)
                    }
                }
            }
        }
        AboutCard(
            title = "Полезные ссылки",
            icon = { Icon(Icons.Default.Link, contentDescription = null, tint = YuberaPrimary, modifier = Modifier.size(20.dp)) }
        ) {
            AboutExternalLink(
                title = "Наш Telegram",
                subtitle = "Новости, анонсы и обновления",
                url = "https://t.me/yuberanime_news",
                icon = { Icon(Icons.Default.Send, contentDescription = null, tint = YuberaPrimary, modifier = Modifier.size(20.dp)) }
            )
            AboutExternalLink(
                title = "Telegram-сообщество",
                subtitle = "Общение и сообщество",
                url = "https://t.me/Yubera_fandom",
                icon = { Icon(Icons.Default.Group, contentDescription = null, tint = YuberaPrimary, modifier = Modifier.size(20.dp)) }
            )
        }
    }
}

@Composable
private fun AboutCard(
    title: String,
    icon: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = YuberaSurface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                icon()
                Text(
                    title,
                    color = YuberaOnBackground,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            content()
        }
    }
}

@Composable
private fun AboutExternalLink(
    title: String,
    subtitle: String,
    url: String,
    icon: @Composable () -> Unit
) {
    val context = LocalContext.current
    val interaction = rememberYuberaPressInteractionSource()
    TextButton(
        onClick = {
            val uri = Uri.parse(url)
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, uri).setPackage("org.telegram.messenger"))
            }.recoverCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            }.onFailure {
                Toast.makeText(context, "Не удалось открыть ссылку. Проверьте доступные приложения.", Toast.LENGTH_SHORT).show()
            }
        },
        modifier = Modifier.fillMaxWidth().yuberaPressScale(interaction),
        interactionSource = interaction,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            icon()
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = YuberaOnBackground, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = YuberaMuted, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
