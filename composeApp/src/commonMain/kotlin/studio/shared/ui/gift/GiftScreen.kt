package studio.shared.ui.gift

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sin
import studio.shared.domain.model.User
import studio.shared.environment.LocalAppInsets
import studio.shared.ui.components.ExpressiveSegmentedTabRow

data class TopFeaturedGift(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconEmoji: String,
    val priceFormatted: String,
    val discountTag: String? = null
)

data class CatalogGiftItem(
    val id: String,
    val emoji: String,
    val name: String,
    val starPrice: Int,
    val tagLine: String
)

val sampleTopFeaturedGifts = listOf(
    TopFeaturedGift(
        id = "star",
        title = "Star Status",
        subtitle = "1,000 Stars",
        iconEmoji = "🌟",
        priceFormatted = "IDR 99,000"
    ),
    TopFeaturedGift(
        id = "vip",
        title = "VIP Member",
        subtitle = "3 Months",
        iconEmoji = "👑",
        priceFormatted = "IDR 299,000",
        discountTag = "-30%"
    ),
    TopFeaturedGift(
        id = "verified",
        title = "Verified Badge",
        subtitle = "Lifetime",
        iconEmoji = "⚡",
        priceFormatted = "IDR 499,000",
        discountTag = "-35%"
    )
)

// Koleksi Gift Khas Anak Muda Indonesia (Gen Z & Millennial 16-30 Thn)
// 100% Presisi antara Gambar Emoji & Penamaan
val sampleCatalogGifts = listOf(
    CatalogGiftItem("g1", "☕", "Kopi Aren", 5, "Asupan nugas & gawe"),
    CatalogGiftItem("g2", "🍜", "Indomie", 10, "Penyelamat akhir bulan"),
    CatalogGiftItem("g3", "🍦", "Es Krim Cone", 15, "Penyejuk mood manis"),
    CatalogGiftItem("g4", "🧋", "Boba Sugar", 15, "Asupan gula pas nongkrong"),
    CatalogGiftItem("g5", "🛵", "Vespa Kalcer", 25, "Anak kopdar sunmori"),
    CatalogGiftItem("g6", "🐱", "Kucing Oren", 35, "Si pembuat onar lucu"),
    CatalogGiftItem("g7", "🎫", "Tiket Konser", 50, "Nonton music fest bareng"),
    CatalogGiftItem("g8", "📷", "Digicam Retro", 75, "Aesthetic Instagram feed"),
    CatalogGiftItem("g9", "🍛", "Padang Sultan", 150, "Rendang komplit porsi ganda"),
    CatalogGiftItem("g10", "📱", "iPhone Pro", 300, "Flagship idaman anak muda"),
    CatalogGiftItem("g11", "🏝️", "Trip Bali", 500, "Healing bebas beban")
)

sealed interface GiftScreenAction {
    object BackClicked : GiftScreenAction
    data class FeaturedGiftClicked(val gift: TopFeaturedGift) : GiftScreenAction
    data class CatalogGiftClicked(val gift: CatalogGiftItem, val note: String = "") : GiftScreenAction
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GiftScreen(
    recipientUser: User,
    onAction: (GiftScreenAction) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilterIndex by remember { mutableStateOf(0) }
    var selectedGiftToConfirm by remember { mutableStateOf<CatalogGiftItem?>(null) }
    var selectedFeaturedToConfirm by remember { mutableStateOf<TopFeaturedGift?>(null) }
    var customGiftNote by remember { mutableStateOf("") }

    // Infinite transition untuk efek floating & pulse di seluruh Gift Screen
    val infiniteTransition = rememberInfiniteTransition(label = "gift_infinite_pulse")

    val globalFloatOffsetY by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "global_float_y"
    )

    val globalRotationAngle by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "global_rotation"
    )

    val starGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_glow_alpha"
    )

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Kirim Gift ke @${recipientUser.username}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { onAction(GiftScreenAction.BackClicked) }) {
                        Text(
                            text = "←",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ─── TOP 3 FEATURED CARDS (Star, VIP, Verified) ───
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                sampleTopFeaturedGifts.forEachIndexed { index, item ->
                    TopFeaturedCard(
                        item = item,
                        floatOffsetY = if (index % 2 == 0) globalFloatOffsetY else -globalFloatOffsetY,
                        glowAlpha = starGlowAlpha,
                        onClick = {
                            selectedFeaturedToConfirm = item
                            onAction(GiftScreenAction.FeaturedGiftClicked(item))
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ─── MIDDLE HEADER: "Send a Gift" ───
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text = "Kirim Gift Indo Vibe",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Hadiah yang kamu kirim akan terpajang di profil @${recipientUser.username} atau dapat ditukar ke Stars.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Expressive Segmented Filter Pills
                ExpressiveSegmentedTabRow(
                    items = listOf("Semua Gift", "Jajanan", "Kalcer & Sultan"),
                    selectedIndex = selectedFilterIndex,
                    onTabSelected = { selectedFilterIndex = it },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Filter Catalog berdasarkan Tab
            val filteredCatalog = remember(selectedFilterIndex) {
                when (selectedFilterIndex) {
                    1 -> sampleCatalogGifts.filter { it.starPrice <= 20 }
                    2 -> sampleCatalogGifts.filter { it.starPrice > 20 }
                    else -> sampleCatalogGifts
                }
            }

            // ─── CATALOG GIFTS GRID WITH LIVE UNIQUE EMOJI ANIMATIONS ───
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredCatalog, key = { it.id }) { gift ->
                    CatalogGiftCard(
                        gift = gift,
                        floatOffsetY = globalFloatOffsetY,
                        rotationAngle = globalRotationAngle,
                        glowAlpha = starGlowAlpha,
                        onClick = {
                            customGiftNote = ""
                            selectedGiftToConfirm = gift
                        }
                    )
                }
            }
        }

        // ─── CONFIRMATION SHEET FOR CATALOG GIFT (with Custom Message Note) ───
        if (selectedGiftToConfirm != null) {
            val gift = selectedGiftToConfirm!!

            // Animated Scale Spring saat dialog terbuka
            var isModalVisible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                isModalVisible = true
            }

            val emojiScale by animateFloatAsState(
                targetValue = if (isModalVisible) 1.0f else 0.4f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                ),
                label = "modal_emoji_scale"
            )

            ModalBottomSheet(
                onDismissRequest = {
                    isModalVisible = false
                    selectedGiftToConfirm = null
                },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 36.dp)
                ) {
                    // Glowing Radial Aura behind Emoji
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(110.dp)
                            .padding(vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFFFF9E20).copy(alpha = starGlowAlpha * 0.45f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )

                        Text(
                            text = gift.emoji,
                            fontSize = 76.sp,
                            modifier = Modifier.scale(emojiScale)
                        )
                    }

                    Text(
                        text = "Kirim ${gift.name}?",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = gift.tagLine,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFFF9E20)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Gift ini akan dikirimkan ke @${recipientUser.username} dan dipajang di profilnya.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Input Pesan / Ucapan Hadiah
                    OutlinedTextField(
                        value = customGiftNote,
                        onValueChange = { if (it.length <= 100) customGiftNote = it },
                        placeholder = {
                            Text(
                                "Tambahkan pesan/pesan anonim (opsional)...",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFF9E20),
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.3f)
                        ),
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, end = 4.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "${customGiftNote.length}/100",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = {
                            onAction(GiftScreenAction.CatalogGiftClicked(gift, customGiftNote))
                            selectedGiftToConfirm = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF9E20),
                            contentColor = Color.Black
                        ),
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(text = "⭐ ", fontSize = 16.sp)
                            Text(
                                text = if (customGiftNote.isNotBlank()) "Kirim Gift + Pesan (${gift.starPrice} Stars)" else "Kirim Gift (${gift.starPrice} Stars)",
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopFeaturedCard(
    item: TopFeaturedGift,
    floatOffsetY: Float,
    glowAlpha: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val cardScale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "card_press_scale"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.9f),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
        ),
        modifier = modifier
            .scale(cardScale)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Animated Discount Ribbon with Metallic Glow
            if (item.discountTag != null) {
                Surface(
                    shape = RoundedCornerShape(bottomStart = 12.dp, topEnd = 20.dp),
                    color = Color(0xFFA855F7),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = item.discountTag,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 14.dp)
            ) {
                // Large Glowing Floating Emoji Icon
                Text(
                    text = item.iconEmoji,
                    fontSize = 44.sp,
                    modifier = Modifier.graphicsLayer {
                        translationY = floatOffsetY.dp.toPx()
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = item.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = item.subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Sleek Glowing Price Pill Button
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF1E3A8A).copy(alpha = 0.6f + (glowAlpha * 0.2f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3B82F6).copy(alpha = 0.3f + (glowAlpha * 0.4f))),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.priceFormatted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF60A5FA),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CatalogGiftCard(
    gift: CatalogGiftItem,
    floatOffsetY: Float,
    rotationAngle: Float,
    glowAlpha: Float,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val cardScale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "gift_press_scale"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.75f),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.82f)
            .scale(cardScale)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 10.dp, horizontal = 4.dp)
        ) {
            // Live Unique 60fps Micro-Animations Khas Gift Indo
            Text(
                text = gift.emoji,
                fontSize = 56.sp,
                modifier = Modifier.graphicsLayer {
                    when (gift.id) {
                        "g1" -> { // Kopi Aren: Steam Bounce
                            translationY = (floatOffsetY * 0.5f).dp.toPx()
                        }
                        "g2" -> { // Indomie: Hop Bounce
                            translationY = (-floatOffsetY * 0.8f).dp.toPx()
                        }
                        "g3" -> { // Es Krim Cone: Soft Cooling Float
                            val pulse = 1.0f + (sin((floatOffsetY * 0.4f).toDouble()).toFloat() * 0.10f)
                            scaleX = pulse
                            scaleY = pulse
                        }
                        "g4" -> { // Boba Sugar: Wiggling
                            rotationZ = rotationAngle * 0.7f
                        }
                        "g5" -> { // Vespa Kalcer: Sunmori Riding Hop
                            translationY = (floatOffsetY * 0.9f).dp.toPx()
                        }
                        "g6" -> { // Kucing Oren: Waving & Tilt
                            rotationZ = rotationAngle
                        }
                        "g7" -> { // Tiket Konser: Music Bounce
                            val pulse = 1.0f + (sin((floatOffsetY * 0.4f).toDouble()).toFloat() * 0.1f)
                            scaleX = pulse
                            scaleY = pulse
                            rotationZ = -rotationAngle * 0.5f
                        }
                        "g8" -> { // Digicam Retro: Shimmer Tilt
                            rotationZ = -rotationAngle * 0.8f
                        }
                        "g9" -> { // Padang Sultan: Food Float
                            translationY = (-floatOffsetY * 0.6f).dp.toPx()
                        }
                        "g10" -> { // iPhone Pro: Metallic Shimmer Bounce
                            translationY = (-floatOffsetY * 0.7f).dp.toPx()
                            rotationZ = rotationAngle * 0.5f
                        }
                        "g11" -> { // Trip Bali: Healing Wave Rotation
                            rotationZ = rotationAngle * 1.2f
                            translationY = (-floatOffsetY * 0.7f).dp.toPx()
                        }
                    }
                }
            )

            // Name Label
            Text(
                text = gift.name,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Star Price Pill with Animated Soft Glow
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.45f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFD700).copy(alpha = 0.3f + (glowAlpha * 0.3f)))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "⭐",
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${gift.starPrice}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFFFD700)
                    )
                }
            }
        }
    }
}
