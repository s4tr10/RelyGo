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

    @Test
    fun allFiveSensorToolsAreContextuallyLinkedInGuides() {
        val allGuides = GuideRepository.getAllGuides()
        val linkedTools = allGuides
            .flatMap { it.steps }
            .mapNotNull { it.toolType }
            .toSet()

        assertEquals(SensorToolType.entries.toSet(), linkedTools)

        allGuides.forEach { guide ->
            guide.steps.filter { it.toolType != null }.forEach { step ->
                assertTrue(
                    "Missing EN tool label on ${guide.id} step ${step.stepNumber}",
                    !step.toolActionLabel(AppLanguage.ENGLISH).isNullOrBlank()
                )
                assertTrue(
                    "Missing ID tool label on ${guide.id} step ${step.stepNumber}",
                    !step.toolActionLabel(AppLanguage.INDONESIAN).isNullOrBlank()
                )
            }
        }

        assertTrue(GuideRepository.getById("dripping_faucet")!!.steps.any { it.toolType == SensorToolType.WAVE_CONTROL })
        assertTrue(GuideRepository.getById("flat_tire")!!.steps.any { it.toolType == SensorToolType.WAVE_CONTROL })
        assertTrue(GuideRepository.getById("minor_first_aid")!!.steps.any { it.toolType == SensorToolType.WAVE_CONTROL })
        assertTrue(GuideRepository.getById("sew_button")!!.steps.any { it.toolType == SensorToolType.WORK_LIGHT })
        assertTrue(GuideRepository.getById("check_oil_tires")!!.steps.any { it.toolType == SensorToolType.WORK_LIGHT })
    }

    @Test
    fun criticalSafetyGuidanceAndBilingualParityChecks() {
        val jumpStart = GuideRepository.getById("jump_start")!!
        val jumpStep4Id = jumpStart.steps.first { it.stepNumber == 4 }.instruction(AppLanguage.INDONESIAN)
        assertTrue(jumpStep4Id.contains("1.") && jumpStep4Id.contains("2.") && jumpStep4Id.contains("3.") && jumpStep4Id.contains("4."))
        assertTrue(jumpStep4Id.contains("15"))
        jumpStart.steps.forEach { step ->
            assertTrue(!step.tip(AppLanguage.INDONESIAN).contains("tanda tanda"))
            assertTrue(!step.instruction(AppLanguage.INDONESIAN).contains("tanda tanda"))
        }

        val flatTire = GuideRepository.getById("flat_tire")!!
        assertTrue(!flatTire.defaultReminderTitle(AppLanguage.ENGLISH).orEmpty().contains("patched tire"))
        assertTrue(flatTire.steps.first { it.stepNumber == 1 }.instruction(AppLanguage.ENGLISH).contains("Park"))
        assertTrue(flatTire.steps.first { it.stepNumber == 1 }.instruction(AppLanguage.INDONESIAN).contains("segitiga pengaman"))
        assertTrue(flatTire.steps.first { it.stepNumber == 3 }.instruction(AppLanguage.ENGLISH).contains("10 to 15 cm"))
        assertTrue(flatTire.steps.first { it.stepNumber == 3 }.instruction(AppLanguage.INDONESIAN).contains("10 sampai 15 cm"))

        val hangShelf = GuideRepository.getById("hang_shelf")!!
        assertTrue(hangShelf.safetyNote(AppLanguage.ENGLISH).contains("PVC"))
        assertTrue(hangShelf.safetyNote(AppLanguage.INDONESIAN).contains("PVC"))

        val firstAid = GuideRepository.getById("minor_first_aid")!!
        assertTrue(firstAid.safetyNote(AppLanguage.ENGLISH).contains("112"))
        assertTrue(firstAid.safetyNote(AppLanguage.ENGLISH).contains("119"))
        assertTrue(firstAid.safetyNote(AppLanguage.INDONESIAN).contains("112"))
        assertTrue(firstAid.safetyNote(AppLanguage.INDONESIAN).contains("119"))
        assertTrue(firstAid.steps.first { it.stepNumber == 3 }.instruction(AppLanguage.ENGLISH).contains("stuck"))
        assertTrue(firstAid.steps.first { it.stepNumber == 3 }.instruction(AppLanguage.INDONESIAN).contains("menempel"))

        val knots = GuideRepository.getById("everyday_knots")!!
        assertTrue(knots.steps.first { it.stepNumber == 3 }.title(AppLanguage.INDONESIAN).contains("Simpul Tiang"))
        assertTrue(knots.steps.first { it.stepNumber == 3 }.instruction(AppLanguage.ENGLISH).contains("6"))
        assertTrue(knots.steps.first { it.stepNumber == 3 }.instruction(AppLanguage.INDONESIAN).contains("6"))

        val forbiddenChars = listOf('\u2014', '\u2013')
        GuideRepository.getAllGuides().forEach { guide ->
            val texts = buildList {
                add(guide.title(AppLanguage.ENGLISH))
                add(guide.title(AppLanguage.INDONESIAN))
                add(guide.summary(AppLanguage.ENGLISH))
                add(guide.summary(AppLanguage.INDONESIAN))
                addAll(guide.toolsNeeded(AppLanguage.ENGLISH))
                addAll(guide.toolsNeeded(AppLanguage.INDONESIAN))
                add(guide.safetyNote(AppLanguage.ENGLISH))
                add(guide.safetyNote(AppLanguage.INDONESIAN))
                guide.steps.forEach { step ->
                    add(step.title(AppLanguage.ENGLISH))
                    add(step.title(AppLanguage.INDONESIAN))
                    add(step.instruction(AppLanguage.ENGLISH))
                    add(step.instruction(AppLanguage.INDONESIAN))
                    add(step.tip(AppLanguage.ENGLISH))
                    add(step.tip(AppLanguage.INDONESIAN))
                    step.toolActionLabel(AppLanguage.ENGLISH)?.let(::add)
                    step.toolActionLabel(AppLanguage.INDONESIAN)?.let(::add)
                }
            }
            texts.forEach { value ->
                forbiddenChars.forEach { ch ->
                    assertTrue("Forbidden dash character in: $value", !value.contains(ch))
                }
            }
        }
    }
}
