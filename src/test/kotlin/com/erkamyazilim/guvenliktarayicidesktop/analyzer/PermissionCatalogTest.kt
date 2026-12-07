package com.erkamyazilim.guvenliktarayicidesktop.analyzer

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PermissionCatalogTest {

    @Test
    fun `bilinen tehlikeli izin dogru tanimlanir`() {
        val info = PermissionCatalog.describe("android.permission.CAMERA")
        assertEquals("Kamera", info.displayName)
        assertTrue(info.isDangerous)
    }

    @Test
    fun `bilinmeyen zararsiz izin guvenli sayilir`() {
        val info = PermissionCatalog.describe("android.permission.VIBRATE")
        assertFalse(info.isDangerous)
    }

    @Test
    fun `bilinmeyen ama anahtar kelime iceren izin tehlikeli sayilir`() {
        val info = PermissionCatalog.describe("android.permission.SOME_NEW_CAMERA_PERMISSION")
        assertTrue(info.isDangerous)
    }

    @Test
    fun `sms izinleri tehlikeli sayilir`() {
        assertTrue(PermissionCatalog.describe("android.permission.READ_SMS").isDangerous)
        assertTrue(PermissionCatalog.describe("android.permission.SEND_SMS").isDangerous)
    }

    @Test
    fun `bilinmeyen izin icin okunabilir isim uretilir`() {
        val info = PermissionCatalog.describe("android.permission.FOO_BAR_BAZ")
        assertEquals("Foo bar baz", info.displayName)
    }
}
