package bitrix.showcase

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import bitrix.ui.Bitrix
import bitrix.ui.BitrixTheme
import bitrix.ui.Motion
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Рисует картинки на компьютере, без телефона. Они лежат в `showcase/build`, для README их копируют в `docs`. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w1200dp-h2200dp-xhdpi")
class SnapshotTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun gallery() = draw("gallery") { Gallery(it.width(440.dp).background(Bitrix.tokens.background)) }

    @Test
    fun cover() = draw("cover") { Cover(it.width(1160.dp)) }

    private fun draw(name: String, content: @Composable (Modifier) -> Unit) {
        compose.setContent { BitrixTheme(motion = Motion.Off) { content(Modifier.testTag(name)) } }
        val image = compose.onNodeWithTag(name).captureToImage().asAndroidBitmap()
        File("build/$name.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
