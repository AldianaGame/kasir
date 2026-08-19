package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.data.db.AppDatabase
import com.example.data.model.StoreProfile
import com.example.data.repository.PosRepository
import com.example.data.repository.StorePreferences
import com.example.data.seed.SampleDataSeeder
import com.example.ui.components.StoreSettingsDialog
import com.example.ui.expense.ExpenseScreen
import com.example.ui.expense.ExpenseViewModel
import com.example.ui.pos.PosScreen
import com.example.ui.pos.PosViewModel
import com.example.ui.product.ProductListScreen
import com.example.ui.product.ProductViewModel
import com.example.ui.report.ReportScreen
import com.example.ui.report.ReportViewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SleekIndigoContainer
import com.example.ui.theme.SleekIndigoOnContainer
import com.example.ui.theme.SleekIndigoPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

enum class MainNavigationTab(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val testTag: String
) {
    POS("Kasir", "Transaksi Penjualan", Icons.Default.PointOfSale, "tab_pos"),
    PRODUCTS("Produk", "Katalog & Stok", Icons.Default.Inventory2, "tab_products"),
    EXPENSES("Pengeluaran", "Biaya Operasional", Icons.Default.Payments, "tab_expenses"),
    REPORTS("Dashboard", "Margin & Performa", Icons.Default.GridView, "tab_reports")
}

class MainActivity : ComponentActivity() {

    private val database by lazy { AppDatabase.getInstance(applicationContext) }
    private val storePreferences by lazy { StorePreferences.getInstance(applicationContext) }
    private val repository by lazy {
        PosRepository(
            productDao = database.productDao(),
            saleDao = database.saleDao(),
            expenseDao = database.expenseDao()
        )
    }

    private val posViewModel: PosViewModel by viewModels { PosViewModel.Factory(repository) }
    private val productViewModel: ProductViewModel by viewModels { ProductViewModel.Factory(repository) }
    private val expenseViewModel: ExpenseViewModel by viewModels { ExpenseViewModel.Factory(repository) }
    private val reportViewModel: ReportViewModel by viewModels { ReportViewModel.Factory(repository) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Seed initial products, sales, and expenses if database is fresh
        lifecycleScope.launch(Dispatchers.IO) {
            SampleDataSeeder.seedIfNeeded(
                productDao = database.productDao(),
                saleDao = database.saleDao(),
                expenseDao = database.expenseDao()
            )
        }

        setContent {
            MyApplicationTheme {
                MainAppScreen(
                    posViewModel = posViewModel,
                    productViewModel = productViewModel,
                    expenseViewModel = expenseViewModel,
                    reportViewModel = reportViewModel,
                    storePreferences = storePreferences
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    posViewModel: PosViewModel,
    productViewModel: ProductViewModel,
    expenseViewModel: ExpenseViewModel,
    reportViewModel: ReportViewModel,
    storePreferences: StorePreferences
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = MainNavigationTab.values()

    val storeProfile by storePreferences.storeProfile.collectAsStateWithLifecycle()
    var isStoreSettingsOpen by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { isStoreSettingsOpen = true }
                            .padding(vertical = 4.dp, horizontal = 2.dp)
                            .testTag("store_header_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SleekIndigoContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Storefront,
                                contentDescription = "Toko",
                                tint = SleekIndigoOnContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = storeProfile.name,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Ubah Nama Toko",
                                    tint = SleekIndigoPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = if (storeProfile.tagline.isNotBlank()) storeProfile.tagline else tabs[selectedTab].subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { isStoreSettingsOpen = true },
                        modifier = Modifier.testTag("store_settings_action_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Pengaturan Toko",
                            tint = SleekIndigoPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    tonalElevation = 0.dp,
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .testTag("main_navigation_bar")
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val isSelected = selectedTab == index
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { selectedTab = index },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.title
                                )
                            },
                            label = {
                                Text(
                                    text = tab.title,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SleekIndigoPrimary,
                                selectedTextColor = SleekIndigoPrimary,
                                indicatorColor = SleekIndigoContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> PosScreen(viewModel = posViewModel, storeProfile = storeProfile)
                1 -> ProductListScreen(viewModel = productViewModel)
                2 -> ExpenseScreen(viewModel = expenseViewModel)
                3 -> ReportScreen(viewModel = reportViewModel, storeProfile = storeProfile)
            }
        }
    }

    // Custom Store Name & Profile Settings Dialog
    if (isStoreSettingsOpen) {
        StoreSettingsDialog(
            currentProfile = storeProfile,
            onDismiss = { isStoreSettingsOpen = false },
            onSave = { updatedProfile ->
                storePreferences.updateProfile(updatedProfile)
                isStoreSettingsOpen = false
            }
        )
    }
}
