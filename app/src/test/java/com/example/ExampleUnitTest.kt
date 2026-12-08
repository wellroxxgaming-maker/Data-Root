package com.example

import com.example.i18n.copyFor
import com.example.i18n.networkLabel
import com.example.model.AppLanguage
import com.example.model.FocusRingStyle
import com.example.model.NetworkKind
import com.example.model.TargetDensity
import com.example.ui.components.focusRingColor
import com.example.ui.components.targetMinHeight
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.TextPrimary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import androidx.compose.ui.unit.dp

class ExampleUnitTest {
  @Test
  fun bilingualCopyProvidesDistinctMalayalamAndEnglishStrings() {
    val ml = copyFor(AppLanguage.MALAYALAM)
    val en = copyFor(AppLanguage.ENGLISH)

    assertEquals("BoxControl", ml.appTitle)
    assertEquals("BoxControl", en.appTitle)
    assertTrue(ml.benefitTouchTitle.isNotBlank())
    assertTrue(ml.benefitRemoteTitle.isNotBlank())
    assertTrue(ml.heroSubtitle != en.heroSubtitle)
    assertEquals(ml.networkWifi, ml.networkLabel(NetworkKind.WIFI))
    assertEquals(en.networkOffline, en.networkLabel(NetworkKind.OFFLINE))
  }

  @Test
  fun focusRingAndTargetDensityMappingsMatchAccessibilityMinimums() {
    assertEquals(ElectricCyan, focusRingColor(FocusRingStyle.CYAN))
    assertEquals(AmberGold, focusRingColor(FocusRingStyle.AMBER))
    assertEquals(TextPrimary, focusRingColor(FocusRingStyle.WHITE))

    assertTrue(targetMinHeight(TargetDensity.STANDARD) >= 48.dp)
    assertTrue(targetMinHeight(TargetDensity.LARGE_TV_BOX) > targetMinHeight(TargetDensity.STANDARD))
  }
}
