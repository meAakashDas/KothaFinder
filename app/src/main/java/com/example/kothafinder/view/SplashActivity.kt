package com.example.kothafinder.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kothafinder.repository.UserRepoImpl
import com.example.kothafinder.ui.theme.KothaFinderTheme
import com.example.kothafinder.ui.theme.KothaMotion
import com.example.kothafinder.ui.theme.KothaSpacing
import com.example.kothafinder.ui.theme.rememberReducedMotion
import com.example.kothafinder.utils.FirebaseStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KothaFinderTheme {
                SplashScreen(
                    onNavigate = { targetClass ->
                        val intent = Intent(this, targetClass).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
private fun SplashScreen(onNavigate: (Class<*>) -> Unit) {
    val context = LocalContext.current
    val reducedMotion = rememberReducedMotion()
    val enterAlpha = remember { Animatable(0f) }
    val enterScale = remember { Animatable(if (reducedMotion) 1f else 0.90f) }

    LaunchedEffect(Unit) {
        launch {
            enterAlpha.animateTo(
                targetValue = 1f,
                animationSpec = if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.standardSpring()
            )
        }
        if (!reducedMotion) {
            launch {
                enterScale.animateTo(
                    targetValue = 1f,
                    animationSpec = KothaMotion.standardSpring()
                )
            }
        }
        delay(450L)
        val isSignedIn = FirebaseStatus.isConfigured(context) &&
            UserRepoImpl().getCurrentUserId() != null
        val target = if (isSignedIn) {
            DashboardActivity::class.java
        } else {
            LoginActivity::class.java
        }
        onNavigate(target)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(KothaSpacing.xl),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.graphicsLayer {
                    alpha = enterAlpha.value
                    scaleX = enterScale.value
                    scaleY = enterScale.value
                },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    modifier = Modifier.size(84.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.HomeWork,
                            contentDescription = "KothaFinder logo",
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(KothaSpacing.lg))
                Text(
                    text = "KothaFinder",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Kathmandu Valley",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
