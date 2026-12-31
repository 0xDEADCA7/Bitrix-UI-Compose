package bitrix.showcase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import bitrix.ui.Bitrix
import bitrix.ui.BitrixTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(SystemBarStyle.dark(0), SystemBarStyle.dark(0))
        setContent {
            BitrixTheme {
                Gallery(
                    Modifier
                        .fillMaxSize()
                        .background(Bitrix.tokens.background)
                        .systemBarsPadding()
                        .imePadding()
                        .verticalScroll(rememberScrollState()),
                )
            }
        }
    }
}
