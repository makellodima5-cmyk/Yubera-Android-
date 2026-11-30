package com.yubera.app.features.auth

import android.content.Intent
import android.net.Uri
import android.content.ActivityNotFoundException
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.yubera.app.R
import com.yubera.app.core.ui.components.YuberaLogo
import com.yubera.app.core.ui.components.rememberSystemAnimationsEnabled
import com.yubera.app.core.ui.theme.YuberaOnAccent
import com.yubera.app.core.ui.theme.YuberaBackground
import com.yubera.app.core.ui.theme.YuberaMuted
import com.yubera.app.core.ui.theme.YuberaPrimary
import com.yubera.app.core.ui.theme.YuberaPressed
import com.yubera.app.core.ui.theme.YuberaAccent
import com.yubera.app.core.ui.theme.YuberaBorder
import com.yubera.app.core.ui.theme.YuberaSurface
import com.yubera.app.core.ui.theme.YuberaTelegramBlue
import com.yubera.app.core.ui.theme.YuberaTelegramFold

private object AuthRoute { const val Welcome="welcome"; const val SignIn="sign-in"; const val Register="register" }

@Composable fun AuthNavHost() {
    val nav=rememberNavController(); val vm:AuthViewModel=hiltViewModel(); val motionAllowed=rememberMotionAllowed()
    NavHost(navController=nav,startDestination=AuthRoute.Welcome,modifier=Modifier.fillMaxSize(),
        enterTransition={if(motionAllowed) fadeIn(tween(220))+slideInHorizontally(tween(220)){it/12} else fadeIn(tween(100))},
        exitTransition={if(motionAllowed) fadeOut(tween(180))+slideOutHorizontally(tween(180)){-it/24} else fadeOut(tween(100))},
        popEnterTransition={if(motionAllowed) fadeIn(tween(220))+slideInHorizontally(tween(220)){-it/12} else fadeIn(tween(100))},
        popExitTransition={if(motionAllowed) fadeOut(tween(180))+slideOutHorizontally(tween(180)){it/24} else fadeOut(tween(100))}) {
        composable(AuthRoute.Welcome){WelcomeScreen({nav.navigate(AuthRoute.SignIn){launchSingleTop=true}},{nav.navigate(AuthRoute.Register){launchSingleTop=true}})}
        composable(AuthRoute.SignIn){AuthSignInScreen(vm,{nav.popBackStack()},{nav.navigate(AuthRoute.Register){launchSingleTop=true}})}
        composable(AuthRoute.Register){RegistrationScreen(vm){if(!nav.popBackStack(AuthRoute.SignIn,false)){nav.navigate(AuthRoute.SignIn){popUpTo(AuthRoute.Welcome){inclusive=false};launchSingleTop=true}}}}
    }
}

@Composable private fun WelcomeScreen(onSignIn:()->Unit,onRegister:()->Unit) {
    Box(Modifier.fillMaxSize().background(YuberaBackground)) {
        Image(painterResource(R.drawable.yubera_login_background),null,Modifier.fillMaxSize(),contentScale=ContentScale.Crop,alignment=Alignment.TopCenter)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(colorStops=arrayOf(0f to Color.Transparent,.34f to Color.Transparent,.52f to YuberaBackground.copy(.24f),.70f to YuberaBackground.copy(.42f),1f to YuberaBackground.copy(.36f)))))
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val scrollModifier = if (maxHeight < 360.dp || LocalConfiguration.current.fontScale >= 1.1f) {
                Modifier.verticalScroll(rememberScrollState())
            } else Modifier
            Column(
                Modifier.fillMaxWidth().heightIn(min = maxHeight).then(scrollModifier)
                    .padding(WindowInsets.safeDrawing.asPaddingValues()).padding(horizontal=28.dp,vertical=20.dp),
                horizontalAlignment=Alignment.CenterHorizontally,
                verticalArrangement=Arrangement.Center
            ) {
                Image(
                    painterResource(R.drawable.yubera_logo_vertical),
                    "Фирменный знак и название YUBERA",
                    Modifier.width(156.dp),
                    contentScale=ContentScale.Fit
                )
                Spacer(Modifier.height(26.dp))
                Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally) {
                    Text(
                        "Твой мир аниме в одном приложении",
                        color=YuberaMuted,
                        fontSize=17.sp,
                        lineHeight=23.sp,
                        textAlign=TextAlign.Center,
                        modifier=Modifier.padding(bottom=22.dp)
                    )
                    WelcomeButton("Войти",Icons.Default.Login,true,onSignIn)
                    WelcomeButton("Регистрация",Icons.Default.PersonAdd,false,onRegister,Modifier.padding(top=12.dp))
                }
            }
        }
    }
}
@Composable private fun WelcomeButton(text:String,icon:androidx.compose.ui.graphics.vector.ImageVector,primary:Boolean,onClick:()->Unit,modifier:Modifier=Modifier) {
    val motionAllowed=rememberMotionAllowed(); val shape=RoundedCornerShape(22.dp); val interaction=remember{MutableInteractionSource()}; val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if(pressed && motionAllowed).975f else 1f,tween(if(pressed)150 else 190),label="welcomePress")
    Box(modifier.fillMaxWidth().height(58.dp).scale(scale).background(if(primary)Brush.horizontalGradient(if(pressed) listOf(YuberaPressed,YuberaPressed) else listOf(YuberaPrimary,YuberaAccent)) else Brush.linearGradient(listOf(YuberaSurface.copy(alpha = 0.75f),YuberaSurface.copy(alpha = 0.75f))),shape).border(1.dp,if(primary)YuberaAccent.copy(.7f) else YuberaBorder,shape).clickable(interactionSource=interaction,indication=null,role=Role.Button,onClick=onClick).padding(horizontal=18.dp),contentAlignment=Alignment.Center) {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center) { Icon(icon,null,tint=YuberaOnAccent,modifier=Modifier.size(21.dp)); Spacer(Modifier.width(10.dp)); Text(text,color=YuberaOnAccent,fontSize=18.sp,fontWeight=FontWeight.SemiBold) }
    }
}

@Composable private fun AuthSignInScreen(vm:AuthViewModel,onBack:()->Unit,onRegister:()->Unit) {
    val context=LocalContext.current
    var launching by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) launching = false
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    Box(Modifier.fillMaxSize().background(YuberaBackground)) {
        Image(painterResource(R.drawable.yubera_login_background),null,Modifier.fillMaxSize(),contentScale=ContentScale.Crop,alignment=Alignment.TopCenter)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(colorStops=arrayOf(0f to Color.Transparent,.36f to Color.Transparent,.58f to YuberaBackground.copy(.24f),.78f to YuberaBackground.copy(.46f),1f to YuberaBackground.copy(.42f)))))
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val scrollModifier = if (maxHeight < 360.dp || LocalConfiguration.current.fontScale >= 1.1f) {
                Modifier.verticalScroll(rememberScrollState())
            } else Modifier
            Column(
                Modifier.fillMaxWidth().heightIn(min = maxHeight).then(scrollModifier)
                    .padding(WindowInsets.safeDrawing.asPaddingValues()).padding(horizontal=24.dp,vertical=20.dp),
                horizontalAlignment=Alignment.CenterHorizontally,
                verticalArrangement=Arrangement.SpaceBetween
            ) {
                Spacer(Modifier.height(10.dp))
                Image(painterResource(R.drawable.yubera_logo_vertical),"Фирменный знак и название YUBERA",Modifier.width(140.dp),contentScale=ContentScale.Fit)
                Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally) {
                    Text("Вход",color=YuberaOnAccent,fontSize=30.sp,fontWeight=FontWeight.SemiBold,textAlign=TextAlign.Center)
                    Spacer(Modifier.height(28.dp))
                    TelegramActionButton(text="Войти через Telegram",enabled=!launching) {
                        if(launching) return@TelegramActionButton
                        launching=true
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(vm.createAuthorizationUrl("login")))) }
                            .onFailure { launching=false }
                    }
                    RegistrationLink(onRegister,Modifier.padding(top=10.dp))
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}
@Composable private fun TelegramSignInButton(onClick:()->Unit) {
    TelegramActionButton(text="Войти через Telegram",onClick=onClick)
}
@Composable private fun TelegramActionButton(text:String,enabled:Boolean=true,onClick:()->Unit) {
    val motionAllowed=rememberMotionAllowed(); val interaction=remember{MutableInteractionSource()}
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if(pressed && motionAllowed).975f else 1f,tween(if(pressed)150 else 190),label="telegramActionPress")
    val buttonColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (pressed && enabled) YuberaPressed else YuberaTelegramBlue,
        animationSpec = if (motionAllowed) tween(120) else androidx.compose.animation.core.snap(),
        label = "telegramActionPressedColor"
    )
    Row(Modifier.fillMaxWidth().height(58.dp).scale(scale).background(buttonColor,RoundedCornerShape(18.dp)).clickable(interactionSource=interaction,indication=null,enabled=enabled,role=Role.Button,onClick=onClick).padding(horizontal=18.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center) {
        TelegramPlane(Modifier.size(22.dp).semantics { contentDescription = "Telegram" })
        Spacer(Modifier.width(11.dp))
        Text(text,color=YuberaOnAccent,fontSize=17.sp,fontWeight=FontWeight.SemiBold)
    }
}
@Composable private fun TelegramPlane(modifier:Modifier=Modifier) {
    Canvas(modifier) {
        val p=Path().apply{moveTo(size.width*.04f,size.height*.43f);lineTo(size.width*.94f,size.height*.06f);lineTo(size.width*.73f,size.height*.94f);lineTo(size.width*.49f,size.height*.65f);lineTo(size.width*.32f,size.height*.79f);lineTo(size.width*.35f,size.height*.55f);close()}
        drawPath(p,YuberaOnAccent)
        val fold=Path().apply{moveTo(size.width*.35f,size.height*.55f);lineTo(size.width*.94f,size.height*.06f);lineTo(size.width*.49f,size.height*.65f);close()}
        drawPath(fold,YuberaTelegramFold)
    }
}
@Composable private fun RegistrationLink(onClick:()->Unit,modifier:Modifier=Modifier,prefix:String="Или ",linkText:String="зарегистрироваться") {
    val interaction=remember{MutableInteractionSource()}
    val motionAllowed=rememberMotionAllowed()
    val pressed by interaction.collectIsPressedAsState()
    val pressedScale by animateFloatAsState(if (pressed && motionAllowed) 0.975f else 1f,tween(if(pressed)140 else 180),label="authLinkPressScale")
    Row(modifier.fillMaxWidth().heightIn(min=48.dp).scale(pressedScale).clickable(interactionSource=interaction,indication=null,role=Role.Button,onClick=onClick).padding(horizontal=8.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center) {
        Text(prefix,color=YuberaMuted,fontSize=15.sp)
        Text(linkText,color=if(pressed) YuberaPressed else YuberaPrimary,fontSize=15.sp,textDecoration=TextDecoration.Underline,fontWeight=FontWeight.Medium)
    }
}

@Composable private fun RegistrationScreen(vm:AuthViewModel,onSignIn:()->Unit) {
    val context=LocalContext.current
    var launching by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) launching = false
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    Box(Modifier.fillMaxSize().background(YuberaBackground)) {
        Image(painterResource(R.drawable.yubera_login_background),null,Modifier.fillMaxSize(),contentScale=ContentScale.Crop,alignment=Alignment.TopCenter)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(colorStops=arrayOf(0f to Color.Transparent,.38f to Color.Transparent,.58f to YuberaBackground.copy(.22f),.78f to YuberaBackground.copy(.44f),1f to YuberaBackground.copy(.40f)))))
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val scrollModifier = if (maxHeight < 360.dp || LocalConfiguration.current.fontScale >= 1.1f) {
                Modifier.verticalScroll(rememberScrollState())
            } else Modifier
            Column(
                Modifier.fillMaxWidth().heightIn(min = maxHeight).then(scrollModifier)
                    .padding(WindowInsets.safeDrawing.asPaddingValues()).padding(horizontal=24.dp,vertical=20.dp),
                horizontalAlignment=Alignment.CenterHorizontally,
                verticalArrangement=Arrangement.SpaceBetween
            ) {
                Spacer(Modifier.height(10.dp))
                Image(painterResource(R.drawable.yubera_logo_vertical),"Фирменный знак и название YUBERA",Modifier.width(140.dp),contentScale=ContentScale.Fit)
                Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally) {
                    Text("Регистрация",color=YuberaOnAccent,fontSize=30.sp,fontWeight=FontWeight.SemiBold,textAlign=TextAlign.Center)
                    Spacer(Modifier.height(28.dp))
                    TelegramActionButton(text="Зарегистрироваться",enabled=!launching) {
                        if(launching) return@TelegramActionButton
                        launching=true
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(vm.createAuthorizationUrl("register")))) }
                            .onFailure { launching=false }
                    }
                    RegistrationLink(onSignIn,Modifier.padding(top=10.dp),prefix="Или ",linkText="войти")
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}


@Composable
private fun rememberMotionAllowed():Boolean = rememberSystemAnimationsEnabled()
