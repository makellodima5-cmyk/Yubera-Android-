package com.yubera.app.core.ui.theme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
internal data class YuberaPalette(val background:Color,val surface:Color,val surfaceElevated:Color,val surfaceSecondary:Color,val primary:Color,val accent:Color,val onBackground:Color,val muted:Color,val border:Color,val divider:Color,val caption:Color,val disabled:Color)
internal val LocalYuberaPalette=staticCompositionLocalOf { YuberaPalette(Color(0xFF111216),Color(0xFF1A1B20),Color(0xFF202126),Color(0xFF27282E),Color(0xFFF47724),Color(0xFFFF9A3D),Color(0xFFF2F2F3),Color(0xFFA7A7AD),Color(0xFF35363D),Color(0xFF2B2C32),Color(0xFF8E8E96),Color(0xFF686970)) }
val YuberaBackground:Color @Composable get()=LocalYuberaPalette.current.background
val YuberaSurface:Color @Composable get()=LocalYuberaPalette.current.surface
val YuberaSurfaceElevated:Color @Composable get()=LocalYuberaPalette.current.surfaceElevated
val YuberaSurfaceSecondary:Color @Composable get()=LocalYuberaPalette.current.surfaceSecondary
val YuberaPrimary:Color @Composable get()=LocalYuberaPalette.current.primary
val YuberaAccent:Color @Composable get()=LocalYuberaPalette.current.accent
val YuberaOnBackground:Color @Composable get()=LocalYuberaPalette.current.onBackground
val YuberaMuted:Color @Composable get()=LocalYuberaPalette.current.muted
val YuberaBorder:Color @Composable get()=LocalYuberaPalette.current.border
val YuberaDivider:Color @Composable get()=LocalYuberaPalette.current.divider
val YuberaCaption:Color @Composable get()=LocalYuberaPalette.current.caption
val YuberaDisabled:Color @Composable get()=LocalYuberaPalette.current.disabled
val YuberaPressed=Color(0xFFD85D16)
val YuberaRed=Color(0xFFFF3B45)
val YuberaGold=Color(0xFFFFB547)
val YuberaTelegramBlue=Color(0xFF229ED9)
val YuberaTelegramFold=Color(0xFFB9E6FA)
val YuberaWavePrimary=Color(0xFFFF5A1F)
val YuberaWaveGold=Color(0xFFFFC06A)
val YuberaWaveShadow=Color(0xFF8E351D)
val YuberaScrim=Color(0xE8000000)
val YuberaOnAccent = Color(0xFFFFFFFF)
val YuberaOverlay = Color(0xB3000000)
val YuberaOverlayStrong = Color(0xCC000000)
val YuberaOverlaySubtle = Color(0x73000000)
val YuberaOverlayScrim = Color(0x47000000)
val YuberaOverlayDisabled = Color(0x66000000)
val YuberaSupportGradientStart = Color(0xFF351E24)
val YuberaSupportGradientMiddle = Color(0xFF281E2C)
val YuberaSupportGradientEnd = Color(0xFF43251F)
val YuberaSupportLabel = Color(0xFFFFB59D)
val YuberaSupportSelectionSurface = Color(0xFF51271F)
val YuberaSupportSelectionBorder = Color(0xFF3A3B44)
val YuberaSupportGold = Color(0xFFFFC044)
val YuberaSuccessSurface = Color(0xFF223529)
val YuberaSuccessText = Color(0xFFB2E6B8)
val YuberaSubscriptionActiveSurface = Color(0xFF273328)
val YuberaSubscriptionActiveText = Color(0xFF9FE0A6)
val YuberaErrorSurface = Color(0xFF3A2024)
val YuberaErrorText = Color(0xFFFFB8B8)
