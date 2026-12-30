package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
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
    assertEquals("নূর-এ মদিনা মাদ্রাসা", appName)
  }

  @Test
  fun `verify bangla number conversion`() {
    val englishNum = "1234567890"
    val banglaNum = com.example.util.BanglaNumberUtils.toBangla(englishNum)
    assertEquals("১২৩৪৫৬৭৮৯০", banglaNum)
  }
}

