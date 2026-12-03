package com.example.finalproject_pemrogramanmobile

import com.example.finalproject_pemrogramanmobile.data.local.GuideRepository
import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.data.model.GuideCategory
import com.example.finalproject_pemrogramanmobile.data.model.SensorToolType
import com.example.finalproject_pemrogramanmobile.data.model.StepVisualId
import com.example.finalproject_pemrogramanmobile.data.model.StepVisualRegistry
import com.example.finalproject_pemrogramanmobile.ui.guides.StepIllustrationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GuideRepositoryTest {

    @Test
    fun allTwelveGuidesExistWithBilingualContent() {
        val all = GuideRepository.getAllGuides()
        assertEquals(12, all.size)

        for (cat in GuideCategory.entries) {
            assertTrue(
                "Category $cat should not be empty",
                GuideRepository.getByCategory(cat).isNotEmpty()
            )
        }

        all.forEach { guide ->
            assertTrue(guide.title(AppLanguage.ENGLISH).isNotBlank())
            assertTrue(guide.title(AppLanguage.INDONESIAN).isNotBlank())
            assertTrue(guide.summary(AppLanguage.ENGLISH).isNotBlank())
            assertTrue(guide.summary(AppLanguage.INDONESIAN).isNotBlank())
            assertTrue(guide.toolsNeeded(AppLanguage.ENGLISH).isNotEmpty())
            assertTrue(guide.toolsNeeded(AppLanguage.INDONESIAN).isNotEmpty())
            assertTrue(guide.safetyNote(AppLanguage.ENGLISH).isNotBlank())
            assertTrue(guide.safetyNote(AppLanguage.INDONESIAN).isNotBlank())
            assertTrue(guide.steps.size >= 3)
            guide.steps.forEach { step ->
                assertTrue(step.title(AppLanguage.ENGLISH).isNotBlank())
                assertTrue(step.title(AppLanguage.INDONESIAN).isNotBlank())
                assertTrue(step.instruction(AppLanguage.ENGLISH).isNotBlank())
                assertTrue(step.instruction(AppLanguage.INDONESIAN).isNotBlank())
                assertTrue(step.tip(AppLanguage.ENGLISH).isNotBlank())
                assertTrue(step.tip(AppLanguage.INDONESIAN).isNotBlank())
            }
        }
    }

    @Test
    fun keyGuidesLinkToExpectedContextualSensors() {
        val flatTire = GuideRepository.getById("flat_tire")
        assertNotNull(flatTire)
        assertTrue(flatTire!!.steps.any { it.toolType == SensorToolType.SLOPE_LEVEL })

        val hangShelf = GuideRepository.getById("hang_shelf")
        assertNotNull(hangShelf)
        assertTrue(hangShelf!!.steps.any { it.toolType == SensorToolType.WALL_SCANNER })
        assertTrue(hangShelf.steps.any { it.toolType == SensorToolType.SLOPE_LEVEL })
    }

    @Test
    fun everyGuideStepMapsToUniqueVisualDiagram() {
        val allGuides = GuideRepository.getAllGuides()
        val resolved = mutableSetOf<StepVisualId>()
        var totalSteps = 0

        allGuides.forEach { guide ->
            guide.steps.forEach { step ->
                totalSteps++
                val visual = StepVisualRegistry.resolveOrNull(guide.id, step.stepNumber)
                assertNotNull("Missing visual for ${guide.id} step ${step.stepNumber}", visual)
                assertTrue("Duplicate visual $visual for ${guide.id} step ${step.stepNumber}", resolved.add(visual!!))
            }
        }

        assertEquals(47, totalSteps)
        assertEquals(StepVisualId.entries.size, resolved.size)
    }

    @Test
    fun searchMatchesBilingualTitlesToolsAndCategoryFilter() {
        val tieHits = GuideRepository.search("dasi")
        assertTrue(tieHits.any { it.id == "tie_necktie" })

        val tireEnHits = GuideRepository.search("flat tire")
        assertTrue(tireEnHits.any { it.id == "flat_tire" })

        val multiWordHits = GuideRepository.search("ganti ban")
        assertTrue(multiWordHits.any { it.id == "flat_tire" })

        val toolHits = GuideRepository.search("dongkrak", GuideCategory.ROAD)
        assertTrue(toolHits.any { it.id == "flat_tire" })

        val mcbHits = GuideRepository.search("MCB")
        assertTrue(mcbHits.any { it.id == "power_trips" })

        val mismatchedCategory = GuideRepository.search("dasi", GuideCategory.HOME)
        assertTrue(mismatchedCategory.isEmpty())

        assertEquals(GuideRepository.getByCategory(GuideCategory.HOME), GuideRepository.search("   ", GuideCategory.HOME))
    }

    @Test
    fun editorialIllustrationRegistryResolvesVerifiedAssetsCleanly() {
        val mapped = StepVisualId.entries.mapNotNull { StepIllustrationRegistry.drawableResForOrNull(it) }
        assertEquals(StepVisualId.entries.size, mapped.size)
        assertEquals(47, mapped.size)
        assertEquals(47, mapped.toSet().size)
        assertTrue(mapped.all { it != 0 })
    }
}
