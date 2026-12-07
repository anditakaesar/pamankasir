package com.anditakaesar.pamankasir.ui.more

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.ui.components.PamanKasirBackTopBar
import com.anditakaesar.pamankasir.ui.theme.OutlineBorder
import com.anditakaesar.pamankasir.ui.theme.SurfaceBackground
import com.anditakaesar.pamankasir.ui.theme.SurfaceWhite
import com.anditakaesar.pamankasir.ui.theme.TextPrimary

@Composable
fun LegalDocumentScreen(
    title: String,
    assetName: String,
    onBackClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val content = remember(assetName) {
        runCatching {
            context.assets.open(assetName).bufferedReader().use { it.readText() }
        }.getOrElse { context.getString(R.string.legal_load_error, assetName) }
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            PamanKasirBackTopBar(
                title = title,
                onBackClick = onBackClick,
            )
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Surface(
                color = SurfaceWhite,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, OutlineBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = content,
                    color = TextPrimary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}
