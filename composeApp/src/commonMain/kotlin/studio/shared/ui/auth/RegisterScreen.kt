package studio.shared.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.shared.domain.auth.LacifyAnonymizer
import studio.shared.domain.model.User
import studio.shared.ui.components.ButtonLoadingIndicator
import studio.shared.ui.components.DicebearAvatarView
import studio.shared.ui.theme.VibrantHeaderGradient

data class RegisterState(
    val selectedSeed: String = LacifyAnonymizer.DEFAULT_AVATAR_SEEDS.first(),
    val avatarSeeds: List<String> = LacifyAnonymizer.DEFAULT_AVATAR_SEEDS,
    val avatarRerollCount: Int = 0,
    val selectedBgColor: String = LacifyAnonymizer.DEFAULT_AVATAR_COLORS.first(),
    val nickname: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val completedUser: User? = null
)

sealed interface RegisterAction {
    data class SelectSeed(val seed: String) : RegisterAction
    data class SelectBgColor(val colorHex: String) : RegisterAction
    data class ChangeNickname(val nickname: String) : RegisterAction
    data object RerollAvatars : RegisterAction
    data object CompleteSetup : RegisterAction
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    state: RegisterState,
    onAction: (RegisterAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "Anonymous Setup", 
                        fontWeight = FontWeight.Medium,
                        fontSize = 22.sp,
                        letterSpacing = (-0.5).sp
                    ) 
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                windowInsets = WindowInsets.statusBars
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Material 3 Expressive Glassmorphic Gradient Header Card
            ExpressiveAvatarPreviewHeader(
                selectedSeed = state.selectedSeed,
                bgColorHex = state.selectedBgColor,
                nickname = state.nickname
            )

            // Section 1: Nickname Input
            ExpressiveNicknameSection(
                nickname = state.nickname,
                onNicknameChange = { onAction(RegisterAction.ChangeNickname(it)) }
            )

            // Section 2: Choose Avatar Character
            ExpressiveAvatarCharacterSection(
                selectedSeed = state.selectedSeed,
                avatarSeeds = state.avatarSeeds,
                onSelectSeed = { onAction(RegisterAction.SelectSeed(it)) },
                onReroll = { onAction(RegisterAction.RerollAvatars) }
            )

            // Section 3: Pick Background Color
            ExpressiveBackgroundColorSection(
                selectedColorHex = state.selectedBgColor,
                onSelectColor = { onAction(RegisterAction.SelectBgColor(it)) }
            )

            Spacer(modifier = Modifier.height(4.dp))

            state.errorMessage?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            val canCompleteSetup = state.nickname.isNotBlank() && !state.isLoading
            Surface(
                onClick = { onAction(RegisterAction.CompleteSetup) },
                enabled = canCompleteSetup,
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent,
                shadowElevation = if (canCompleteSetup) 10.dp else 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = if (canCompleteSetup) {
                                    listOf(
                                        Color(0xFF4F46E5),
                                        Color(0xFF7C3AED),
                                        Color(0xFFFF9E20)
                                    )
                                } else {
                                    listOf(
                                        MaterialTheme.colorScheme.surfaceVariant,
                                        MaterialTheme.colorScheme.surfaceVariant
                                    )
                                }
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = if (canCompleteSetup) {
                                Color.White.copy(alpha = 0.22f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            },
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 18.dp)
                ) {
                    if (state.isLoading) {
                        ButtonLoadingIndicator(color = Color.White)
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Complete setup",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (canCompleteSetup) {
                                    Color.White
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.48f)
                                }
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Save your anonymous identity",
                                fontSize = 10.sp,
                                letterSpacing = 0.15.sp,
                                color = if (canCompleteSetup) {
                                    Color.White.copy(alpha = 0.78f)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                                }
                            )
                        }
                    }
                }
            }

            Text(
                "Your Google identity stays private and is never shown on your Lacify profile.",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
    }
}

@Composable
private fun ExpressiveAvatarPreviewHeader(
    selectedSeed: String,
    bgColorHex: String,
    nickname: String
) {
    val bgColor = parseHexColor(bgColorHex)

    Card(
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(VibrantHeaderGradient)
                .padding(3.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(24.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                DicebearAvatarView(
                    avatarSpec = studio.shared.domain.model.AvatarSpec(
                        character = selectedSeed,
                        backgroundHex = bgColorHex
                    ),
                    size = 108.dp,
                    modifier = Modifier.shadow(16.dp, CircleShape, spotColor = bgColor)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = if (nickname.isNotBlank()) "@$nickname" else "@your_nickname",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpressiveNicknameSection(
    nickname: String,
    onNicknameChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            "1. Enter Anonymous Nickname",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = nickname,
            onValueChange = onNicknameChange,
            placeholder = { Text("e.g. CyberWanderer") },
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ExpressiveAvatarCharacterSection(
    selectedSeed: String,
    avatarSeeds: List<String>,
    onSelectSeed: (String) -> Unit,
    onReroll: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Text(
                "2. Choose Base Character",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Surface(
                onClick = onReroll,
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            ) {
                Text(
                    text = "Reroll",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            avatarSeeds.forEachIndexed { index, seed ->
                val isSelected = selectedSeed == seed
                Surface(
                    shape = CircleShape,
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    shadowElevation = if (isSelected) 6.dp else 0.dp,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable { onSelectSeed(seed) }
                ) {
                    DicebearAvatarView(
                        avatarSpec = studio.shared.domain.model.AvatarSpec(
                            character = seed,
                            backgroundHex = LacifyAnonymizer.DEFAULT_AVATAR_COLORS[
                                index % LacifyAnonymizer.DEFAULT_AVATAR_COLORS.size
                            ]
                        ),
                        size = 72.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpressiveBackgroundColorSection(
    selectedColorHex: String,
    onSelectColor: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            "3. Personalize Background Color",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            LacifyAnonymizer.DEFAULT_AVATAR_COLORS.forEach { colorHex ->
                val isSelected = selectedColorHex == colorHex
                val color = parseHexColor(colorHex)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(if (isSelected) 8.dp else 0.dp, CircleShape, spotColor = color)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (isSelected) 3.dp else 0.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable { onSelectColor(colorHex) }
                )
            }
        }
    }
}

fun rerolledAvatarSeeds(round: Int): List<String> {
    val adjectives = listOf(
        "amber", "brisk", "calm", "cosmic", "dusk", "ember",
        "frost", "lunar", "mist", "nova", "quiet", "solar"
    )
    val subjects = listOf(
        "atlas", "comet", "echo", "orbit", "raven", "river",
        "signal", "spark", "tide", "vertex", "voyager", "wave"
    )
    val safeRound = round.coerceAtLeast(1)
    return List(3) { index ->
        val adjective = adjectives[(safeRound * 5 + index * 7) % adjectives.size]
        val subject = subjects[(safeRound * 11 + index * 5) % subjects.size]
        "$adjective-$subject-$safeRound-$index"
    }
}

private fun parseHexColor(hexString: String): Color {
    val cleanHex = hexString.removePrefix("#")
    val colorLong = cleanHex.toLong(16) or 0xFF000000
    return Color(colorLong)
}
