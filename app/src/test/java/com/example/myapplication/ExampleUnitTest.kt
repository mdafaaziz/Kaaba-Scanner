package com.example.myapplication

import com.example.myapplication.data.model.KategoriLabel
import com.example.myapplication.util.DeteksiEngine
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun databaseLabel_isNotEmpty() {
        val labels = DeteksiEngine.getAllLabel()
        assertTrue(labels.isNotEmpty())
    }

    @Test
    fun getLabelByKategori_returnsCorrectLabels() {
        val mencuciLabels = DeteksiEngine.getLabelByKategori(KategoriLabel.MENCUCI)
        assertTrue(mencuciLabels.isNotEmpty())
        assertTrue(mencuciLabels.all { it.kategori == KategoriLabel.MENCUCI })
    }

    @Test
    fun getLabelByKode_returnsCorrectLabel() {
        val label = DeteksiEngine.getLabelByKode("W30")
        assertNotNull(label)
        assertEquals("Cuci Mesin 30°C", label?.nama)
    }
}
