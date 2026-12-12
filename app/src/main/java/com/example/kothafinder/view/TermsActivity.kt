package com.example.kothafinder.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kothafinder.ui.theme.KothaFinderTheme
import com.example.kothafinder.ui.theme.KothaSpacing
import com.example.kothafinder.ui.theme.KothaTopBar

private data class TermsSection(
    val title: String,
    val body: String
)

class TermsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KothaFinderTheme {
                TermsScreen(onBack = { finish() })
            }
        }
    }
}

@Composable
private fun TermsScreen(onBack: () -> Unit) {
    val listState = rememberLazyListState()

    val sections = listOf(
        TermsSection(
            title = "About KothaFinder",
            body = "KothaFinder connects room seekers and property owners across Kathmandu, Lalitpur, and Bhaktapur with clear Nepali Rupee pricing and structured property details."
        ),
        TermsSection(
            title = "Listing Accuracy & Moderation",
            body = "Every newly submitted listing enters admin review before appearing publicly. Owners must provide truthful monthly rent, security deposit, estimated utility costs, water supply, and location details."
        ),
        TermsSection(
            title = "Zero-Broker Direct Visits",
            body = "KothaFinder enables direct viewing inquiries between seekers and property owners without hidden brokerage commissions. Final rental agreements are arranged directly between both parties."
        ),
        TermsSection(
            title = "Safety Guidelines for Kathmandu Viewings",
            body = "Always inspect the room, water supply, and neighborhood in person during daylight hours before paying any deposit. Request a written rental receipt and verify ownership or landlord authorization."
        ),
        TermsSection(
            title = "Privacy & Account Responsibility",
            body = "Account credentials and contact details are used solely for room discovery, saved listings, and viewing coordination. Users are responsible for keeping their profile information accurate and respectful."
        )
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            KothaTopBar(
                title = "Terms & Conditions",
                scrolled = listState.canScrollBackward,
                onBack = onBack
            )
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + KothaSpacing.sm,
                bottom = innerPadding.calculateBottomPadding() + KothaSpacing.xxl,
                start = KothaSpacing.lg,
                end = KothaSpacing.lg
            ),
            verticalArrangement = Arrangement.spacedBy(KothaSpacing.lg)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        0.5.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    )
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        sections.forEachIndexed { index, section ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(KothaSpacing.lg),
                                verticalArrangement = Arrangement.spacedBy(KothaSpacing.sm)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm)
                                ) {
                                    Surface(
                                        modifier = Modifier.size(24.dp),
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${index + 1}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Text(
                                        text = section.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = section.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (index < sections.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = KothaSpacing.lg),
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(KothaSpacing.md))
            }
        }
    }
}
