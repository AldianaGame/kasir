package com.example.ui.report

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.widget.Toast
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.data.model.CategoryPerformance
import com.example.data.model.ExpenseEntity
import com.example.data.model.InventoryValuation
import com.example.data.model.MonthlyFinanceSummary
import com.example.data.model.ProductSaleStat
import com.example.data.model.StoreProfile
import com.example.ui.components.MarginBadge
import com.example.ui.components.MetricCard
import com.example.ui.components.MonthSelectorRow
import com.example.ui.components.PdfExportDialog
import com.example.ui.components.StockBadge
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.ExpenseRedLight
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoBlueLight
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.ProfitGreenLight
import com.example.ui.theme.SleekIceBlueContainer
import com.example.ui.theme.SleekIceBlueOnContainer
import com.example.ui.theme.SleekIceBlueTertiary
import com.example.ui.theme.SleekIndigoContainer
import com.example.ui.theme.SleekIndigoOnContainer
import com.example.ui.theme.SleekIndigoPrimary
import com.example.ui.theme.SleekLavenderContainer
import com.example.ui.theme.SleekLavenderOnContainer
import com.example.ui.theme.WarningOrange
import com.example.ui.theme.WarningOrangeLight
import com.example.util.Formatters
import com.example.util.PdfReportExporter
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    viewModel: ReportViewModel,
    storeProfile: StoreProfile = StoreProfile(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val financeSummary by viewModel.monthlyFinanceSummary.collectAsStateWithLifecycle()
    val productStats by viewModel.productSalesStats.collectAsStateWithLifecycle()
    val categoryPerformances by viewModel.categoryPerformances.collectAsStateWithLifecycle()
    val inventoryValuation by viewModel.inventoryValuation.collectAsStateWithLifecycle()
    val monthlyExpenses by viewModel.monthlyExpenses.collectAsStateWithLifecycle()

    var exportedPdfFile by remember { mutableStateOf<File?>(null) }

    val handleExportPdf = {
        val data = PdfReportExporter.ReportData(
            storeProfile = storeProfile,
            monthDisplay = uiState.selectedMonth.displayName,
            summary = financeSummary,
            expenses = monthlyExpenses,
            productStats = productStats,
            categoryStats = categoryPerformances
        )
        val file = PdfReportExporter.generateMonthlyReportPdf(context, data)
        if (file != null) {
            exportedPdfFile = file
        } else {
            Toast.makeText(context, "Gagal membuat dokumen PDF", Toast.LENGTH_SHORT).show()
        }
    }

    val tabTitles = listOf("💰 Margin & Omset", "📊 Statistik Barang", "📦 Kategori & Aset")

    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Month Selector & Export Quick Button Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    MonthSelectorRow(
                        availableMonths = uiState.availableMonths,
                        selectedMonth = uiState.selectedMonth,
                        onMonthSelected = { viewModel.selectMonth(it) }
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SleekIndigoContainer,
                    modifier = Modifier.padding(vertical = 6.dp)
                ) {
                    IconButton(
                        onClick = { handleExportPdf() },
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("quick_export_pdf_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = "Ekspor PDF",
                            tint = SleekIndigoPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Sleek Tab Navigation
            TabRow(
                selectedTabIndex = uiState.selectedReportTab,
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                indicator = { tabPositions ->
                    if (uiState.selectedReportTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[uiState.selectedReportTab]),
                            color = SleekIndigoPrimary,
                            height = 3.dp
                        )
                    }
                }
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = uiState.selectedReportTab == index,
                        onClick = { viewModel.selectReportTab(index) },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (uiState.selectedReportTab == index) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (uiState.selectedReportTab == index) SleekIndigoPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        modifier = Modifier.testTag("report_tab_$index")
                    )
                }
            }

            // Tab Content
            when (uiState.selectedReportTab) {
                0 -> MonthlyFinanceTab(
                    summary = financeSummary,
                    onExportPdf = { handleExportPdf() }
                )
                1 -> ProductStatsTab(
                    stats = productStats,
                    currentSort = uiState.productStatSort,
                    onSortChanged = { viewModel.setProductStatSort(it) }
                )
                2 -> CategoryAndInventoryTab(
                    categories = categoryPerformances,
                    valuation = inventoryValuation
                )
            }
        }
    }

    // PDF Export Success Dialog with Share and Open actions
    if (exportedPdfFile != null) {
        PdfExportDialog(
            pdfFile = exportedPdfFile!!,
            monthDisplay = uiState.selectedMonth.displayName,
            storeName = storeProfile.name,
            onDismiss = { exportedPdfFile = null }
        )
    }
}

@Composable
fun MonthlyFinanceTab(
    summary: MonthlyFinanceSummary,
    onExportPdf: () -> Unit = {}
) {
    val isProfitable = summary.netProfit >= 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // PDF Export Banner Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SleekIndigoContainer),
            border = BorderStroke(1.dp, SleekIndigoPrimary.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(SleekIndigoPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Ekspor Laporan PDF",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = SleekIndigoOnContainer
                        )
                        Text(
                            text = "Unduh / bagikan laporan ${summary.monthDisplay}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SleekIndigoOnContainer.copy(alpha = 0.8f)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onExportPdf,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SleekIndigoPrimary),
                    modifier = Modifier.testTag("export_pdf_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ekspor", fontWeight = FontWeight.Bold)
                }
            }
        }
        // Top 2 Grid Cards: Omset (Lavender Sleek) & Pengeluaran (Crisp Border Sleek)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Omset Card (Lavender #eaddff)
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(130.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SleekLavenderContainer)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        imageVector = Icons.Default.Payments,
                        contentDescription = null,
                        tint = SleekLavenderOnContainer,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = "Omset (${summary.monthDisplay})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = SleekLavenderOnContainer.copy(alpha = 0.75f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = Formatters.formatRupiah(summary.omset),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = SleekLavenderOnContainer
                            )
                        )
                    }
                }
            }

            // Pengeluaran Card (Sleek SurfaceVariant #f3f3fa with border #e2e2ec)
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(130.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCartCheckout,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = "Pengeluaran",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = Formatters.formatRupiah(summary.totalExpenses),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }
        }

        // Hero Card: Margin Keuntungan (Ice Blue Sleek Card #d7effe)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = SleekIceBlueContainer)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Margin Keuntungan (Laba Bersih)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = SleekIceBlueOnContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = Formatters.formatRupiah(summary.netProfit),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 24.sp,
                            color = SleekIceBlueOnContainer
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isProfitable) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                            contentDescription = null,
                            tint = if (isProfitable) SleekIceBlueTertiary else ExpenseRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${Formatters.formatPercent(summary.netMarginPercentage)} net margin • ${summary.totalTransactionsCount} trx",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isProfitable) SleekIceBlueTertiary else ExpenseRed
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = null,
                        tint = SleekIceBlueOnContainer,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // 2 Sub-Metric Cards: Modal Terjual (HPP) & Margin Kotor
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                title = "Total HPP (Modal)",
                value = Formatters.formatRupiah(summary.hpp),
                subtitle = "${summary.totalItemsSold} Item Terjual",
                icon = Icons.Default.ShoppingBag,
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.weight(1f)
            )

            MetricCard(
                title = "Margin Kotor",
                value = Formatters.formatRupiah(summary.grossMargin),
                subtitle = "Gross: ${Formatters.formatPercent(summary.grossMarginPercentage)}",
                badgeText = "${Formatters.formatPercent(summary.grossMarginPercentage)}",
                badgeColor = ProfitGreen,
                badgeBgColor = ProfitGreenLight,
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.weight(1f)
            )
        }

        // Financial Flow Breakdown Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Arus Perhitungan Keuntungan",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Kalkulasi omset, margin kotor, dan laba bersih",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                FinancialFlowRow(
                    label = "(+) Total Omset Penjualan",
                    amount = summary.omset,
                    color = SleekIndigoPrimary,
                    isPositive = true
                )

                FinancialFlowRow(
                    label = "(-) Harga Pokok Penjualan (HPP)",
                    amount = summary.hpp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    isPositive = false
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant)

                FinancialFlowRow(
                    label = "(=) Margin Kotor (Gross Profit)",
                    amount = summary.grossMargin,
                    color = ProfitGreen,
                    isBold = true
                )

                FinancialFlowRow(
                    label = "(-) Pengeluaran Operasional Bulanan",
                    amount = summary.totalExpenses,
                    color = ExpenseRed,
                    isPositive = false
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), thickness = 2.dp, color = MaterialTheme.colorScheme.outline)

                FinancialFlowRow(
                    label = "(=) Laba Bersih Usaha (Net Profit)",
                    amount = summary.netProfit,
                    color = if (isProfitable) ProfitGreen else ExpenseRed,
                    isBold = true,
                    isLarge = true
                )
            }
        }

        // Average Basket Size Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Rata-rata Nilai Belanja (Basket Size)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = Formatters.formatRupiah(summary.averageTicketSize),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = "Per Struk",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ProductStatsTab(
    stats: List<ProductSaleStat>,
    currentSort: ProductStatSort,
    onSortChanged: (ProductStatSort) -> Unit
) {
    val sortedStats = when (currentSort) {
        ProductStatSort.TOP_SELLING_QTY -> stats.sortedByDescending { it.totalQtySold }
        ProductStatSort.TOP_SELLING_REVENUE -> stats.sortedByDescending { it.totalRevenue }
        ProductStatSort.HIGHEST_MARGIN_VALUE -> stats.sortedByDescending { it.totalMargin }
        ProductStatSort.HIGHEST_MARGIN_PCT -> stats.sortedByDescending { it.marginPercentage }
        ProductStatSort.LOW_STOCK -> stats.sortedBy { it.currentStock }
        ProductStatSort.SLOW_MOVING -> stats.sortedBy { it.totalQtySold }
    }

    val maxQty = (stats.maxOfOrNull { it.totalQtySold } ?: 1).coerceAtLeast(1)

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Filter Sort Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val sortOptions = listOf(
                ProductStatSort.TOP_SELLING_QTY to "🔥 Terlaris (Qty)",
                ProductStatSort.TOP_SELLING_REVENUE to "💰 Omset Tertinggi",
                ProductStatSort.HIGHEST_MARGIN_VALUE to "💎 Margin Tertinggi (Rp)",
                ProductStatSort.HIGHEST_MARGIN_PCT to "📈 % Margin Tertinggi",
                ProductStatSort.LOW_STOCK to "⚠️ Stok Kritis",
                ProductStatSort.SLOW_MOVING to "🐢 Slow Moving"
            )

            sortOptions.forEach { (sort, label) ->
                val isSelected = currentSort == sort
                FilterChip(
                    selected = isSelected,
                    onClick = { onSortChanged(sort) },
                    label = { Text(label) },
                    shape = RoundedCornerShape(100.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SleekIndigoPrimary,
                        selectedLabelColor = Color.White,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = if (isSelected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.testTag("sort_chip_${sort.name}")
                )
            }
        }

        // Product Statistics List
        if (sortedStats.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tidak ada data transaksi untuk periode ini",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(sortedStats, key = { _, item -> item.productId }) { index, stat ->
                    SleekProductStatCard(
                        rank = index + 1,
                        stat = stat,
                        maxQty = maxQty
                    )
                }
            }
        }
    }
}

@Composable
fun SleekProductStatCard(
    rank: Int,
    stat: ProductSaleStat,
    maxQty: Int,
    modifier: Modifier = Modifier
) {
    val progress = (stat.totalQtySold.toFloat() / maxQty.toFloat()).coerceIn(0f, 1f)

    val itemIcon: ImageVector = when {
        stat.category.contains("kopi", ignoreCase = true) || stat.category.contains("minum", ignoreCase = true) -> Icons.Default.Coffee
        stat.category.contains("roti", ignoreCase = true) || stat.category.contains("kue", ignoreCase = true) || stat.category.contains("bakery", ignoreCase = true) -> Icons.Default.BakeryDining
        stat.category.contains("snack", ignoreCase = true) || stat.category.contains("makan", ignoreCase = true) -> Icons.Default.Fastfood
        stat.category.contains("ice", ignoreCase = true) || stat.category.contains("gelato", ignoreCase = true) -> Icons.Default.Icecream
        else -> Icons.Default.Inventory2
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category / Item Icon in soft surface variant
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = itemIcon,
                        contentDescription = null,
                        tint = SleekIndigoPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Name & Progress bar
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stat.productName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${stat.totalQtySold} terjual",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = SleekIndigoPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Sleek progress bar
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = SleekIndigoPrimary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sub-metrics: Omset, Laba, Margin %, Sisa Stok
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Omset: ${Formatters.formatRupiah(stat.totalRevenue)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                    )
                    Text(
                        text = "Laba: +${Formatters.formatRupiah(stat.totalMargin)} (${Formatters.formatPercent(stat.marginPercentage)})",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = ProfitGreen
                        )
                    )
                    Text(
                        text = "Stok: ${stat.currentStock}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = if (stat.currentStock <= 5) WarningOrange else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryAndInventoryTab(
    categories: List<CategoryPerformance>,
    valuation: InventoryValuation
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Inventory Valuation Master Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Valuasi Aset Inventaris Gudang",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Icon(
                        imageVector = Icons.Default.Inventory,
                        contentDescription = null,
                        tint = SleekIndigoPrimary
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Modal Tertanam",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = Formatters.formatRupiah(valuation.totalCostValuation),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SleekIndigoContainer.copy(alpha = 0.5f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Potensi Omset",
                                style = MaterialTheme.typography.labelSmall,
                                color = SleekIndigoOnContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = Formatters.formatRupiah(valuation.totalPotentialRevenue),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SleekIndigoPrimary
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Potential Margin
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ProfitGreenLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Potensi Laba Kotor di Gudang:",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = ProfitGreen
                        )
                        Text(
                            text = "+${Formatters.formatRupiah(valuation.totalPotentialMargin)}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = ProfitGreen
                            )
                        )
                    }
                }
            }
        }

        // Category Performance List
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Kontribusi Omset per Kategori",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Performa kategori produk berdasarkan penjualan bulan ini",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (categories.isEmpty()) {
                    Text(
                        text = "Belum ada transaksi di bulan ini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    categories.forEach { cat ->
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = cat.category,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "(${cat.totalQtySold} terjual)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${Formatters.formatRupiah(cat.totalRevenue)} (${Formatters.formatPercent(cat.percentageOfTotalRevenue)})",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SleekIndigoPrimary
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            LinearProgressIndicator(
                                progress = { (cat.percentageOfTotalRevenue / 100.0).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = SleekIndigoPrimary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )

                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(
                                    text = "Laba: +${Formatters.formatRupiah(cat.totalMargin)}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = ProfitGreen
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FinancialFlowRow(
    label: String,
    amount: Double,
    color: Color,
    isPositive: Boolean? = null,
    isBold: Boolean = false,
    isLarge: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (isLarge) MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
            else if (isBold) MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            else MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        val prefix = when (isPositive) {
            true -> ""
            false -> "-"
            null -> ""
        }

        Text(
            text = "$prefix${Formatters.formatRupiah(amount)}",
            style = if (isLarge) MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, fontSize = 18.sp)
            else if (isBold) MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            else MaterialTheme.typography.bodySmall,
            color = color
        )
    }
}
