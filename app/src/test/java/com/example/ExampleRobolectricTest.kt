package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.KaryaRepository
import com.example.model.KaryaJenis
import kotlinx.coroutines.test.runTest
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
  fun `app name matches Gudang Puisi Islami`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Gudang Puisi Islami", appName)
  }

  @Test
  fun `repository loads 1000 puisi and 1000 pantun`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = KaryaRepository(context)
    val all = repo.loadAllKarya()
    val puisi = all.filter { it.jenis == KaryaJenis.PUISI }
    val pantun = all.filter { it.jenis == KaryaJenis.PANTUN }

    assertEquals(1000, puisi.size)
    assertEquals(1000, pantun.size)
    assertEquals(2000, all.map { it.id }.distinct().size)
    assertEquals((1..1000).toList(), puisi.map { it.nomor })
    assertEquals((1..1000).toList(), pantun.map { it.nomor })

    val puisiCatCounts = puisi.groupingBy { it.kategori }.eachCount()
    val pantunCatCounts = pantun.groupingBy { it.kategori }.eachCount()
    assertEquals(8, puisiCatCounts.size)
    assertEquals(8, pantunCatCounts.size)
    assertTrue(puisiCatCounts.values.all { it == 125 })
    assertTrue(pantunCatCounts.values.all { it == 125 })

    assertTrue(
      all.all {
        it.judul.isNotBlank() &&
          it.isi.isNotBlank() &&
          it.hikmah.isNotBlank() &&
          it.tipsPentas.isNotBlank()
      }
    )
  }
}
