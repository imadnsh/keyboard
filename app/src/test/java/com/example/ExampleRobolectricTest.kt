package com.example

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.example.firebase.applyCustomDebugToken
import com.example.firebase.configureAppCheck
import com.example.firebase.getAppCheckBridgeStatus
import com.example.firebase.resetAppCheckBridge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `launch MainActivity without crash`() {
    org.robolectric.Robolectric.buildActivity(MainActivity::class.java).setup()
  }

  @Test
  fun `configureAppCheck captures intent debug token synchronously`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    resetAppCheckBridge(context)
    val intent = Intent().putExtra("FIREBASE_APPCHECK_DEBUG_TOKEN", "test-debug-token-1234")
    configureAppCheck(context, intent)
    val status = getAppCheckBridgeStatus(context)
    assertEquals("test-debug-token-1234", status.activeToken)
  }

  @Test
  fun `applyCustomDebugToken and resetAppCheckBridge update status`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    applyCustomDebugToken(context, "custom-bridge-token-999")
    val customStatus = getAppCheckBridgeStatus(context)
    assertEquals("custom-bridge-token-999", customStatus.customToken)
    assertEquals("custom-bridge-token-999", customStatus.activeToken)

    resetAppCheckBridge(context)
    val resetStatus = getAppCheckBridgeStatus(context)
    assertEquals(null, resetStatus.customToken)
  }
}
