package com.example.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PlayerProfile
import com.example.data.TopUpPack
import com.example.data.TopUpRequest
import com.example.data.TopUpSettings
import com.example.data.TopUpStatus
import com.example.data.UpiPaymentApps
import com.example.data.WalletTransaction
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ChampionshipGoldBright
import com.example.ui.theme.CrimsonRedBright
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class TopUpHistoryTab(val label: String) {
    REQUESTS("Top-Up Requests"),
    TRANSACTIONS("Wallet Ledger")
}

@Composable
fun TopUpCenterScreen(
    isAdmin: Boolean,
    playerProfile: PlayerProfile?,
    topUpSettingsState: UiState<TopUpSettings>,
    myTopUpRequestsState: UiState<List<TopUpRequest>>,
    myWalletTransactionsState: UiState<List<WalletTransaction>>,
    isBusy: Boolean,
    onSubmitTopUpRequest: (
        amountInr: Int,
        tokensRequested: Int,
        paymentApp: String,
        upiRefId: String,
        upiIdPaidTo: String,
        existingProfile: PlayerProfile?
    ) -> Unit,
    onNavigateToAdmin: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val settings = (topUpSettingsState as? UiState.Success)?.data ?: TopUpSettings()
    val packs = remember(settings.packsSpec) { settings.packs }
    val requests = (myTopUpRequestsState as? UiState.Success)?.data ?: emptyList()
    val transactions = (myWalletTransactionsState as? UiState.Success)?.data ?: emptyList()

    var selectedPack by remember(packs) { mutableStateOf(packs.firstOrNull() ?: TopUpPack(50, 52)) }
    var useCustomAmount by remember { mutableStateOf(false) }
    var customInrInput by remember { mutableStateOf("") }
    var selectedUpiApp by remember { mutableStateOf(UpiPaymentApps.first()) }
    var upiRefId by remember { mutableStateOf("") }
    var localStatusNote by remember { mutableStateOf<String?>(null) }
    var localErrorText by remember { mutableStateOf<String?>(null) }
    var activeHistoryTab by remember { mutableStateOf(TopUpHistoryTab.REQUESTS) }

    LaunchedEffect(packs) {
        if (!useCustomAmount && packs.none { it == selectedPack }) {
            selectedPack = packs.firstOrNull() ?: TopUpPack(50, 52)
        }
    }

    val chosenAmountInr = if (useCustomAmount) {
        customInrInput.toIntOrNull() ?: 0
    } else {
        selectedPack.amountInr
    }
    val chosenTokens = if (useCustomAmount) {
        chosenAmountInr
    } else {
        selectedPack.tokens
    }

    val walletTokens = playerProfile?.tokenBalance ?: 0L
    val upiConfigured = settings.upiId.trim().length >= 3
    val canPurchase = settings.topUpEnabled && upiConfigured

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Arena Token Wallet Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ObsidianCard,
                    border = BorderStroke(
                        1.5.dp,
                        Brush.linearGradient(listOf(ChampionshipGoldBright, NeonPurpleBright))
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        ChampionshipGold.copy(alpha = 0.14f),
                                        NeonPurple.copy(alpha = 0.12f),
                                        ObsidianCard
                                    )
                                )
                            )
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AccountBalanceWallet,
                                    contentDescription = "Top-Up-In Wallet",
                                    tint = ChampionshipGoldBright,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Top-Up-In Center (₹ INR)",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = settings.tokenRateNote,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChampionshipGoldBright
                                    )
                                }
                            }
                            Surface(
                                color = ChampionshipGold.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ChampionshipGoldBright.copy(alpha = 0.7f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = "BALANCE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "$walletTokens Tokens",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ChampionshipGoldBright,
                                        modifier = Modifier.testTag("topup_wallet_balance")
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Use Arena Tokens to buy Match Tickets or Audience Passes. Map Code (Room ID) & Password unlock automatically once the game starts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            if (topUpSettingsState is UiState.Loading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ChampionshipGoldBright)
                    }
                }
            }

            if (!canPurchase) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CrimsonRedBright.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, CrimsonRedBright.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (!settings.topUpEnabled) {
                                    "Top-Up-In Temporarily Paused"
                                } else {
                                    "Admin UPI ID Not Configured Yet"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFFECACA)
                            )
                            Text(
                                text = if (!settings.topUpEnabled) {
                                    "Owner ADILgamer@# has paused new INR top-up requests right now. Existing tokens in your wallet can still be used for match tickets."
                                } else {
                                    "Owner ADILgamer@# needs to set the official UPI ID in Admin Control Center → Top-Up-In before real INR payments can be submitted."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            if (isAdmin) {
                                Button(
                                    onClick = onNavigateToAdmin,
                                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRedBright),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("topup_configure_admin_button")
                                ) {
                                    Icon(Icons.Default.AdminPanelSettings, contentDescription = "Configure UPI", modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Configure UPI in Admin Panel", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            // 2. Choose Real INR Pack
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "1. Select Indian Rupee (₹) Pack",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            FilterChip(
                                selected = useCustomAmount,
                                onClick = { useCustomAmount = !useCustomAmount },
                                label = { Text("Custom ₹", style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                                    selectedLabelColor = NeonPurpleBright
                                )
                            )
                        }

                        if (!useCustomAmount) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                packs.chunked(2).forEach { rowPacks ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowPacks.forEach { pack ->
                                            val isSelected = selectedPack == pack
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (isSelected) ChampionshipGold.copy(alpha = 0.18f) else ObsidianElevated,
                                                border = BorderStroke(
                                                    width = if (isSelected) 1.5.dp else 1.dp,
                                                    color = if (isSelected) ChampionshipGoldBright else ObsidianBorder
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { selectedPack = pack }
                                                    .testTag("topup_pack_${pack.amountInr}")
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Text(
                                                        text = "₹${pack.amountInr} INR",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = if (isSelected) ChampionshipGoldBright else TextPrimary
                                                    )
                                                    Text(
                                                        text = "${pack.tokens} Tokens",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = EmeraldReady
                                                    )
                                                    if (pack.bonusTokens > 0) {
                                                        Text(
                                                            text = "+${pack.bonusTokens} Bonus",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = NeonPurpleBright
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        if (rowPacks.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        } else {
                            EsportsTextField(
                                value = customInrInput,
                                onValueChange = { customInrInput = it.filter { c -> c.isDigit() } },
                                label = "Custom Amount in INR (₹${settings.minInr} - ₹${settings.maxInr})",
                                placeholder = "e.g. 150",
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.testTag("topup_custom_inr_input")
                            )
                            Text(
                                text = "You will receive ${chosenTokens} Arena Tokens (1 ₹ INR = 1 Token)",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampionshipGoldBright
                            )
                        }
                    }
                }
            }

            // 3. Pay via Real UPI & Submit UTR Reference
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "2. Pay ₹${chosenAmountInr} INR via UPI",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )

                        Text(
                            text = settings.instructions,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        Surface(
                            color = ObsidianElevated,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ObsidianBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "PAY TO (${settings.merchantName})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = settings.upiId.ifBlank { "Not configured by Admin yet" },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (upiConfigured) ChampionshipGoldBright else TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        if (upiConfigured) {
                                            clipboard.setText(AnnotatedString(settings.upiId.trim()))
                                            localStatusNote = "UPI ID copied! Open your UPI app to pay ₹$chosenAmountInr."
                                        }
                                    },
                                    enabled = upiConfigured,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("topup_copy_upi_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy UPI ID",
                                        tint = if (upiConfigured) NeonPurpleBright else TextSecondary
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                if (!canPurchase) {
                                    localErrorText = "UPI payment is not ready yet."
                                    return@OutlinedButton
                                }
                                if (chosenAmountInr < settings.minInr || chosenAmountInr > settings.maxInr) {
                                    localErrorText = "Enter amount between ₹${settings.minInr} and ₹${settings.maxInr}."
                                    return@OutlinedButton
                                }
                                localErrorText = null
                                val upiUri = Uri.Builder()
                                    .scheme("upi")
                                    .authority("pay")
                                    .appendQueryParameter("pa", settings.upiId.trim())
                                    .appendQueryParameter("pn", settings.merchantName.trim().ifBlank { "ADILgamer" })
                                    .appendQueryParameter("am", chosenAmountInr.toString())
                                    .appendQueryParameter("cu", "INR")
                                    .appendQueryParameter("tn", "ADILgamer TopUp $chosenTokens Tokens")
                                    .build()
                                val intent = Intent(Intent.ACTION_VIEW, upiUri)
                                try {
                                    context.startActivity(intent)
                                    localStatusNote = "After paying ₹$chosenAmountInr, enter your 12-digit UTR / Ref ID below."
                                } catch (_: ActivityNotFoundException) {
                                    localStatusNote = "No UPI app auto-launched. Copy the UPI ID above, pay ₹$chosenAmountInr in GPay/PhonePe/Paytm, and submit your UTR below."
                                }
                            },
                            enabled = canPurchase && chosenAmountInr > 0,
                            border = BorderStroke(1.dp, ChampionshipGoldBright),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("topup_pay_upi_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CurrencyRupee,
                                contentDescription = "Pay INR via UPI",
                                tint = ChampionshipGoldBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Pay ₹${chosenAmountInr} via UPI App",
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampionshipGoldBright
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.OpenInNew,
                                contentDescription = "Launch UPI",
                                tint = ChampionshipGoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Text(
                            text = "3. Submit Payment UTR / Transaction Reference",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            UpiPaymentApps.forEach { appName ->
                                FilterChip(
                                    selected = selectedUpiApp == appName,
                                    onClick = { selectedUpiApp = appName },
                                    label = { Text(appName, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                                        selectedLabelColor = NeonPurpleBright
                                    )
                                )
                            }
                        }

                        EsportsTextField(
                            value = upiRefId,
                            onValueChange = { upiRefId = it },
                            label = "12-Digit UPI UTR / Reference ID",
                            placeholder = "e.g. 432918273645",
                            modifier = Modifier.testTag("topup_utr_input")
                        )

                        if (settings.supportContact.isNotBlank()) {
                            Text(
                                text = "Support: ${settings.supportContact}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }

                        AnimatedVisibility(visible = localStatusNote != null) {
                            Text(
                                text = localStatusNote ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldReady
                            )
                        }
                        AnimatedVisibility(visible = localErrorText != null) {
                            Text(
                                text = localErrorText ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrimsonRedBright
                            )
                        }

                        Button(
                            onClick = {
                                val cleanUtr = upiRefId.trim()
                                when {
                                    !canPurchase -> localErrorText = "Top-Up-In is currently unavailable."
                                    chosenAmountInr < settings.minInr || chosenAmountInr > settings.maxInr ->
                                        localErrorText = "Amount must be ₹${settings.minInr} to ₹${settings.maxInr}."
                                    cleanUtr.length < 6 ->
                                        localErrorText = "Enter valid UPI UTR / Ref ID (min 6 characters)."
                                    else -> {
                                        localErrorText = null
                                        localStatusNote = null
                                        onSubmitTopUpRequest(
                                            chosenAmountInr,
                                            chosenTokens,
                                            selectedUpiApp,
                                            cleanUtr,
                                            settings.upiId.trim(),
                                            playerProfile
                                        )
                                        upiRefId = ""
                                    }
                                }
                            },
                            enabled = canPurchase && !isBusy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampionshipGold,
                                contentColor = ObsidianBlack
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("topup_submit_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(Modifier.size(20.dp), color = ObsidianBlack, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.Verified, contentDescription = "Submit UTR", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Submit ₹${chosenAmountInr} -> $chosenTokens Tokens",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            // 4. Requests & Wallet Ledger
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TopUpHistoryTab.entries.forEach { tab ->
                        FilterChip(
                            selected = activeHistoryTab == tab,
                            onClick = { activeHistoryTab = tab },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                                selectedLabelColor = NeonPurpleBright
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            when (activeHistoryTab) {
                TopUpHistoryTab.REQUESTS -> {
                    if (myTopUpRequestsState is UiState.Loading) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = NeonPurpleBright)
                            }
                        }
                    } else if (requests.isEmpty()) {
                        item {
                            EmptyArenaCard(
                                title = "No Top-Up-In Requests Yet",
                                message = "Your submitted ₹ INR UPI top-up requests and admin verification statuses will appear here."
                            )
                        }
                    } else {
                        items(requests, key = { "req_${it.id}" }) { req ->
                            UserTopUpRequestCard(request = req)
                        }
                    }
                }

                TopUpHistoryTab.TRANSACTIONS -> {
                    if (myWalletTransactionsState is UiState.Loading) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = NeonPurpleBright)
                            }
                        }
                    } else if (transactions.isEmpty()) {
                        item {
                            EmptyArenaCard(
                                title = "No Wallet Transactions Yet",
                                message = "Top-Up-In credits, Match Tickets, Audience Passes, and Refunds appear here."
                            )
                        }
                    } else {
                        items(transactions, key = { "tx_${it.id}" }) { tx ->
                            WalletTransactionCard(transaction = tx)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun UserTopUpRequestCard(request: TopUpRequest) {
    val (statusColor, statusBg) = when (request.statusEnum) {
        TopUpStatus.APPROVED -> EmeraldReady to EmeraldReady.copy(alpha = 0.16f)
        TopUpStatus.REJECTED -> CrimsonRedBright to CrimsonRedBright.copy(alpha = 0.16f)
        TopUpStatus.PENDING -> ChampionshipGoldBright to ChampionshipGold.copy(alpha = 0.16f)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "₹${request.amountInr} INR -> ${request.tokensRequested} Tokens",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Surface(
                    color = statusBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = request.statusEnum.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                text = "${request.paymentApp} • UTR: ${request.upiRefId}",
                style = MaterialTheme.typography.bodySmall,
                color = ChampionshipGoldBright
            )
            if (request.adminNote.isNotBlank()) {
                Text(
                    text = "Admin Note: ${request.adminNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun WalletTransactionCard(transaction: WalletTransaction) {
    val isCredit = transaction.amountTokens >= 0L
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isCredit) Icons.Default.CheckCircle else Icons.Default.ReceiptLong,
                    contentDescription = transaction.typeEnum.label,
                    tint = if (isCredit) EmeraldReady else ChampionshipGoldBright,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = transaction.title.ifBlank { transaction.typeEnum.label },
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = transaction.typeEnum.label +
                            if (transaction.amountInr > 0L) " • ₹${transaction.amountInr} INR" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            Text(
                text = if (isCredit) "+${transaction.amountTokens} T" else "${transaction.amountTokens} T",
                style = MaterialTheme.typography.titleMedium,
                color = if (isCredit) EmeraldReady else CrimsonRedBright
            )
        }
    }
}
