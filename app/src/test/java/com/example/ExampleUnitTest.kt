package com.example

import com.example.i18n.copyFor
import com.example.model.AppLanguage
import com.example.model.DeviceFormFactor
import com.example.model.UiLayoutPreference
import com.example.navigation.AppRoutes
import com.example.network.LanClipboardBridge
import com.example.system.resolveEffectiveFormFactor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun autoUiLayoutSwitchesBetweenTvAndMobileAutomatically() {
    // TV hardware always resolves to TV UI in AUTO mode
    assertEquals(
      DeviceFormFactor.TV,
      resolveEffectiveFormFactor(DeviceFormFactor.TV, UiLayoutPreference.AUTO, 412f),
    )
    // Wide screen / TV box resolves to TV UI in AUTO mode
    assertEquals(
      DeviceFormFactor.TV,
      resolveEffectiveFormFactor(DeviceFormFactor.MOBILE, UiLayoutPreference.AUTO, 960f),
    )
    // Compact phone resolves to MOBILE UI in AUTO mode
    assertEquals(
      DeviceFormFactor.MOBILE,
      resolveEffectiveFormFactor(DeviceFormFactor.MOBILE, UiLayoutPreference.AUTO, 412f),
    )
    // Explicit override works
    assertEquals(
      DeviceFormFactor.MOBILE,
      resolveEffectiveFormFactor(DeviceFormFactor.TV, UiLayoutPreference.MOBILE, 1080f),
    )
  }

  @Test
  fun discoveryResponseParserHandlesValidAndInvalidPayloads() {
    val bridge = LanClipboardBridge()
    val parsed = bridge.parseDiscoveryResponse("BOXCONTROL_HERE_V1|LivingRoom TV|TV|8765", "192.168.1.20")
    assertNotNull(parsed)
    assertEquals("LivingRoom TV", parsed?.name)
    assertEquals("192.168.1.20", parsed?.host)
    assertEquals(8765, parsed?.port)
    assertEquals(DeviceFormFactor.TV, parsed?.formFactor)

    assertNull(bridge.parseDiscoveryResponse("UNKNOWN_PAYLOAD", "192.168.1.21"))
  }

  @Test
  fun routesAndBilingualCopyAreDefined() {
    val ml = copyFor(AppLanguage.MALAYALAM)
    val en = copyFor(AppLanguage.ENGLISH)

    assertEquals("connect", AppRoutes.CONNECT)
    assertEquals("transfer", AppRoutes.TRANSFER)
    assertEquals("history", AppRoutes.HISTORY)
    assertEquals("settings", AppRoutes.SETTINGS)
    assertTrue(ml.routeConnect.isNotBlank())
    assertTrue(en.routeTransfer.isNotBlank())
    assertTrue(ml.appSubtitle != en.appSubtitle)
  }
}
