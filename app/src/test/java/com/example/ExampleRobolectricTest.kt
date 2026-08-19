package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.ProductEntity
import com.example.data.model.SaleTransactionEntity
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Kasir Pintar", appName)
    }

    @Test
    fun `test product margin calculation`() {
        val product = ProductEntity(
            name = "Kopi Susu",
            category = "Minuman",
            costPrice = 8000.0,
            sellPrice = 16000.0,
            stock = 20
        )
        assertEquals(8000.0, product.unitMargin, 0.001)
        assertEquals(50.0, product.marginPercentage, 0.001)
        assertEquals(160000.0, product.totalStockCostValue, 0.001)
        assertEquals(320000.0, product.totalStockRevenueValue, 0.001)
    }

    @Test
    fun `test transaction omset and margin`() {
        val tx = SaleTransactionEntity(
            invoiceNumber = "TRX-001",
            totalGrossRevenue = 100000.0,
            totalCostPrice = 60000.0,
            totalMargin = 40000.0,
            paymentMethod = "Tunai"
        )
        assertEquals(100000.0, tx.totalGrossRevenue, 0.001)
        assertEquals(40000.0, tx.totalMargin, 0.001)
        assertEquals(40.0, tx.marginPercentage, 0.001)
    }

    @Test
    fun `test product barcode format and lookup`() {
        val productWithBarcode = ProductEntity(
            barcode = "8992753123456",
            name = "Indomie Goreng Spesial",
            category = "Makanan",
            costPrice = 2600.0,
            sellPrice = 3500.0,
            stock = 50
        )
        assertEquals("8992753123456", productWithBarcode.barcode)
        assertEquals(900.0, productWithBarcode.unitMargin, 0.001)
    }
}
