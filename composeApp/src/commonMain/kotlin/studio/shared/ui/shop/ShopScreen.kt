package studio.shared.ui.shop

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.shared.environment.LocalAppInsets

enum class ShopCategory(val title: String, val icon: String) {
    COIN("Koin", "🪙"),
    VERIFIED("Verified", "⚡"),
    GIFT("Gift Pack", "🎁"),
    FRAME("Frame", "🖼️"),
    AVATAR("Avatar", "🎭")
}

data class ShopPackage(
    val id: String,
    val category: ShopCategory,
    val title: String,
    val description: String,
    val iconEmoji: String,
    val priceFormatted: String,
    val isPopular: Boolean = false,
    val bonusTag: String? = null
)

val sampleCoinPackages = listOf(
    ShopPackage("c1", ShopCategory.COIN, "Kantong Koin", "100 Coins untuk transaksi & gift", "🪙", "IDR 15,000"),
    ShopPackage("c2", ShopCategory.COIN, "Karung Koin", "500 Coins + 50 Bonus Extra", "💰", "IDR 69,000", bonusTag = "+50 Bonus"),
    ShopPackage("c3", ShopCategory.COIN, "Peti Emas Sultan", "2,000 Coins + 300 Bonus Extra", "👑", "IDR 249,000", isPopular = true, bonusTag = "+300 Bonus")
)

val sampleShopPackages = listOf(
    // 🎁 GIFT PACKS
    ShopPackage("g_pack1", ShopCategory.GIFT, "Paket Jajanan Indo", "Isi 3 Gift: Kopi Aren + Indomie + Es Krim", "🎁", "50 Coins", bonusTag = "Hemat 20%"),
    ShopPackage("g_pack2", ShopCategory.GIFT, "Paket Sunmori Kalcer", "Isi 3 Gift: Vespa + Kucing Oren + Digicam", "🛵", "200 Coins", isPopular = true, bonusTag = "Special Pack"),
    ShopPackage("g_pack3", ShopCategory.GIFT, "Paket Sultan Healing", "Isi 3 Gift: Nasi Padang + iPhone Pro + Trip Bali", "🏝️", "1,500 Coins", isPopular = true, bonusTag = "Sultan Edition"),

    // 🖼️ PROFILE FRAMES
    ShopPackage("f1", ShopCategory.FRAME, "Frame Cyberpunk Neon", "Bingkai neon berkilau melingkari avatar", "🌈", "500 Coins", isPopular = true),
    ShopPackage("f2", ShopCategory.FRAME, "Frame Golden Crown", "Bingkai mahkota emas sultan", "👑", "1,000 Coins"),
    ShopPackage("f3", ShopCategory.FRAME, "Frame Fire Flame", "Bingkai api berdenyut membara", "🔥", "750 Coins"),

    // 🎭 EXCLUSIVE AVATARS
    ShopPackage("a1", ShopCategory.AVATAR, "Notionist 3D Avatar", "Karakter avatar 3D edisi terbatas", "🎭", "1,500 Coins", isPopular = true),
    ShopPackage("a2", ShopCategory.AVATAR, "Cyber Samurai Seed", "Avatar gaya anime cyberpunk", "⚔️", "2,000 Coins"),
    ShopPackage("a3", ShopCategory.AVATAR, "Golden Sphinx", "Avatar mitologi emas langka", "🏺", "3,500 Coins", bonusTag = "Rare")
)

sealed interface ShopScreenAction {
    object BackClicked : ShopScreenAction
    data class BuyPackage(val item: ShopPackage) : ShopScreenAction
    data class SubscribeVerified(val isMonthly: Boolean, val priceFormatted: String) : ShopScreenAction
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(
    currentCoins: Int,
    onAction: (ShopScreenAction) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategoryIndex by remember { mutableStateOf(0) }
    var selectedPackageToBuy by remember { mutableStateOf<ShopPackage?>(null) }
    var isMonthlySelected by remember { mutableStateOf(true) }
    var isTopUpSheetOpen by remember { mutableStateOf(false) }

    // Clean Tab Categories tanpa Koin (Koin diakses via TopUp button!)
    val categories = listOf("Semua", "⚡ Verified", "🎁 Gift Pack", "🖼️ Frame", "🎭 Avatar")

    val filteredPackages = remember(selectedCategoryIndex) {
        when (selectedCategoryIndex) {
            2 -> sampleShopPackages.filter { it.category == ShopCategory.GIFT }
            3 -> sampleShopPackages.filter { it.category == ShopCategory.FRAME }
            4 -> sampleShopPackages.filter { it.category == ShopCategory.AVATAR }
            else -> sampleShopPackages
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Lacify Shop",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { onAction(ShopScreenAction.BackClicked) }) {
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
        LazyColumn(
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            // Balance Card Header dengan Tombol [ Top Up ] -> Pemicu Modal Bottom Sheet Koin
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        color = Color(0xFFFF9E20).copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Column {
                            Text(
                                text = "Saldo Koin Kamu",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "🪙 ", fontSize = 24.sp)
                                Text(
                                    text = "$currentCoins Coins",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFFFF9E20)
                                )
                            }
                        }

                        // Tombol Top Up -> Membuka Bottom Sheet Nominal Koin
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFFF9E20),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { isTopUpSheetOpen = true }
                        ) {
                            Text(
                                text = "Top Up",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Black,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Category Filter Pills (Clean, Spasi Lega)
            item {
                ExpressiveScrollableFilterRow(
                    categories = categories,
                    selectedIndex = selectedCategoryIndex,
                    onSelectCategory = { selectedCategoryIndex = it }
                )
            }

            // If Verified Tab (Index 1) is selected, show Dedicated Verified Membership Card (Koni Style)
            if (selectedCategoryIndex == 1) {
                item {
                    VerifiedSubscriptionCard(
                        isMonthlySelected = isMonthlySelected,
                        onMonthlySelectedChange = { isMonthlySelected = it },
                        onSubscribeClick = {
                            val price = if (isMonthlySelected) "IDR 60,000" else "IDR 20,000"
                            onAction(ShopScreenAction.SubscribeVerified(isMonthlySelected, price))
                        }
                    )
                }
            } else if (selectedCategoryIndex == 0) {
                // TAB "SEMUA": Tampilkan Dedicated Verified Card, Frame, dan Avatar
                // 1. Section Dedicated Verified Card (Koni Style)
                item { SectionHeader(title = "Lacify Verified Membership", icon = "⚡") }
                item {
                    VerifiedSubscriptionCard(
                        isMonthlySelected = isMonthlySelected,
                        onMonthlySelectedChange = { isMonthlySelected = it },
                        onSubscribeClick = {
                            val price = if (isMonthlySelected) "IDR 60,000" else "IDR 20,000"
                            onAction(ShopScreenAction.SubscribeVerified(isMonthlySelected, price))
                        }
                    )
                }

                // 2. Section Gift Pack
                item { SectionHeader(title = "Paket Bundle Gift", icon = "🎁") }
                items(sampleShopPackages.filter { it.category == ShopCategory.GIFT }, key = { it.id }) { pkg ->
                    ShopPackageRow(item = pkg, onClick = { selectedPackageToBuy = pkg })
                }

                // 3. Section Frame
                item { SectionHeader(title = "Frame Profil", icon = "🖼️") }
                items(sampleShopPackages.filter { it.category == ShopCategory.FRAME }, key = { it.id }) { pkg ->
                    ShopPackageRow(item = pkg, onClick = { selectedPackageToBuy = pkg })
                }

                // 4. Section Avatar
                item { SectionHeader(title = "Avatar Eksklusif", icon = "🎭") }
                items(sampleShopPackages.filter { it.category == ShopCategory.AVATAR }, key = { it.id }) { pkg ->
                    ShopPackageRow(item = pkg, onClick = { selectedPackageToBuy = pkg })
                }
            } else {
                // Tampilkan daftar item filtered (Frame / Avatar)
                items(filteredPackages, key = { it.id }) { pkg ->
                    ShopPackageRow(
                        item = pkg,
                        onClick = { selectedPackageToBuy = pkg }
                    )
                }
            }
        }

        // ─── MODAL BOTTOM SHEET TOP-UP KOIN & STAR ───
        if (isTopUpSheetOpen) {
            ModalBottomSheet(
                onDismissRequest = { isTopUpSheetOpen = false },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 36.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "🪙 ", fontSize = 24.sp)
                        Text(
                            text = "Pilih Nominal Top Up Koin",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Koin akan langsung ditambahkan ke saldo akunmu.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    sampleCoinPackages.forEach { coinPkg ->
                        ShopPackageRow(
                            item = coinPkg,
                            onClick = {
                                isTopUpSheetOpen = false
                                onAction(ShopScreenAction.BuyPackage(coinPkg))
                            }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }

        // ─── MODAL BOTTOM SHEET BELI PAKET ITEM SHOP ───
        if (selectedPackageToBuy != null) {
            val pkg = selectedPackageToBuy!!
            ModalBottomSheet(
                onDismissRequest = { selectedPackageToBuy = null },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 36.dp)
                ) {
                    Text(text = pkg.iconEmoji, fontSize = 68.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Beli ${pkg.title}?",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = pkg.description,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            onAction(ShopScreenAction.BuyPackage(pkg))
                            selectedPackageToBuy = null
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
                        Text(
                            text = "Beli Sekarang (${pkg.priceFormatted})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

/**
 * Expressive Scrollable Filter Chips
 */
@Composable
private fun ExpressiveScrollableFilterRow(
    categories: List<String>,
    selectedIndex: Int,
    onSelectCategory: (Int) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        itemsIndexed(categories) { index, title ->
            val isSelected = selectedIndex == index
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()

            val scale by animateFloatAsState(
                targetValue = if (isPressed) 0.92f else (if (isSelected) 1.04f else 1.0f),
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "chip_scale"
            )

            Surface(
                shape = CircleShape,
                color = if (isSelected) Color(0xFFFF9E20) else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
                border = if (!isSelected) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)) else null,
                modifier = Modifier
                    .scale(scale)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { onSelectCategory(index) }
                    )
            ) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Medium,
                    color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
        }
    }
}

/**
 * Dedicated Verified Subscription Card (Sesuai spesifikasi Koni)
 */
@Composable
private fun VerifiedSubscriptionCard(
    isMonthlySelected: Boolean,
    onMonthlySelectedChange: (Boolean) -> Unit,
    onSubscribeClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = Color(0xFF3B82F6).copy(alpha = 0.5f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Banner Header
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF1E3A8A).copy(alpha = 0.5f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3B82F6).copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(text = "⚡", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Lacify Verified Membership",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF60A5FA)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Dapatkan centang biru resmi, cover video bergerak, dan panen koin 8x lebih cepat!",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                }
            }

            // Pilihan Paket Langganan (Mingguan vs Bulanan)
            Column {
                Text(
                    text = "Pilih Paket Langganan",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Paket Mingguan
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (!isMonthlySelected) Color(0xFF2563EB) else MaterialTheme.colorScheme.surface,
                        border = if (isMonthlySelected) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)) else null,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onMonthlySelectedChange(false) }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = "Mingguan",
                                fontSize = 12.sp,
                                color = if (!isMonthlySelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "IDR 20,000",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (!isMonthlySelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "/ minggu",
                                fontSize = 10.sp,
                                color = if (!isMonthlySelected) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Paket Bulanan (dengan Discount Ribbon)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isMonthlySelected) Color(0xFF2563EB) else MaterialTheme.colorScheme.surface,
                        border = if (!isMonthlySelected) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)) else null,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onMonthlySelectedChange(true) }
                    ) {
                        Box {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(12.dp).fillMaxWidth()
                            ) {
                                Text(
                                    text = "Bulanan",
                                    fontSize = 12.sp,
                                    color = if (isMonthlySelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "IDR 60,000",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isMonthlySelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "/ bulan",
                                    fontSize = 10.sp,
                                    color = if (isMonthlySelected) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(bottomStart = 8.dp, topEnd = 16.dp),
                                color = Color(0xFFF59E0B),
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Text(
                                    text = "Hemat 25%",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Keuntungan Verified (Benefits List)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Text(
                        text = "Keuntungan Lacify Verified",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    val benefits = listOf(
                        "Cover Profil Video Animasi" to "Bisa pasang video animasi bergerak untuk cover profilmu (Star hanya gambar statis).",
                        "Panen 8 Coin / 30 Menit" to "Claim koin gratis 8x lebih banyak & cepat.",
                        "Badge Verified Resmi" to "Tampilkan lencana centang biru ⚡ resmi di samping namamu."
                    )

                    benefits.forEach { (title, desc) ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "✓",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF10B981),
                                modifier = Modifier.padding(top = 1.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = desc,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            // Tombol Langganan
            Button(
                onClick = onSubscribeClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF3B82F6),
                    contentColor = Color.White
                ),
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = if (isMonthlySelected) "Langganan Bulanan (IDR 60,000)" else "Langganan Mingguan (IDR 20,000)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, icon: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
    ) {
        Text(text = icon, fontSize = 18.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun ShopPackageRow(
    item: ShopPackage,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.8f),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (item.isPopular) Color(0xFFFF9E20).copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(text = item.iconEmoji, fontSize = 36.sp)
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (item.bonusTag != null) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFA855F7),
                                modifier = Modifier.clip(CircleShape)
                            ) {
                                Text(
                                    text = item.bonusTag,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.description,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = CircleShape,
                color = Color(0xFF1E3A8A).copy(alpha = 0.6f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3B82F6).copy(alpha = 0.4f))
            ) {
                Text(
                    text = item.priceFormatted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF60A5FA),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}
