package com.anditakaesar.pamankasir

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.anditakaesar.pamankasir.ui.state.AppLanguage
import com.anditakaesar.pamankasir.ui.state.withAppLocale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocaleResolutionInstrumentedTest {
    @Test
    fun indonesianAndEnglishResourcesResolveCorrectly() {
        val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
        val idContext = targetContext.withAppLocale(AppLanguage.INDONESIAN)
        val enContext = targetContext.withAppLocale(AppLanguage.ENGLISH)

        assertEquals("Penjualan", idContext.getString(R.string.nav_sales))
        assertEquals("Sales", enContext.getString(R.string.nav_sales))
    }
}
