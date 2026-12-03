package com.example

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Verifies core HTML/CSS/JS web assets and monochrome theme defaults.
 */
class ExampleUnitTest {
  @Test
  fun webAssetsExistWithExpectedFeatures() {
    val assetDirs = listOf(
      File("src/main/assets"),
      File("app/src/main/assets")
    )
    val assetsDir = assetDirs.firstOrNull { it.isDirectory }
      ?: error("Could not locate assets directory from ${File(".").absolutePath}")

    val html = File(assetsDir, "index.html")
    val css = File(assetsDir, "styles.css")
    val js = File(assetsDir, "app.js")

    assertTrue("index.html missing", html.exists())
    assertTrue("styles.css missing", css.exists())
    assertTrue("app.js missing", js.exists())

    val htmlText = html.readText()
    val cssText = css.readText()
    val jsText = js.readText()

    assertTrue(htmlText.contains("""data-theme="dark-gray""""))
    assertTrue(htmlText.contains("""id="bgSwitchBtn""""))
    assertTrue(htmlText.contains("""id="voiceReplyToggle""""))
    assertTrue(cssText.contains("scale(1.2)"))
    assertTrue(cssText.contains("""html[data-theme="dark-gray"]"""))
    assertTrue(jsText.contains("voiceOutputEnabled: false"))
    assertTrue(jsText.contains("ka-GE") && jsText.contains("en-US") && jsText.contains("ru-RU"))
  }
}
