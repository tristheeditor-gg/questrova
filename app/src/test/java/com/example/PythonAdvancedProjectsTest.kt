package com.example

import com.example.curriculum.AdvancedProjects
import com.example.curriculum.BeginnerProjects
import com.example.curriculum.IntermediateProjects
import org.junit.Assert.*
import org.junit.Test

class PythonAdvancedProjectsTest {
    @Test fun thirtyUniqueProjects() {
        val all = BeginnerProjects.all + IntermediateProjects.all + AdvancedProjects.all
        assertEquals(10, AdvancedProjects.all.size)
        assertEquals(30, all.size)
        assertEquals(30, all.map { it.id }.toSet().size)
    }
    @Test fun allAdvancedSolutionsPass() {
        for (p in AdvancedProjects.all) {
            for (r in BeginnerProjects.verify(p, p.solution)) {
                assertTrue("${p.id}: ${r.error}; expected ${r.case.expected}; actual ${r.output}", r.passed)
            }
        }
    }
    @Test fun everyProjectHasHintsAndCases() {
        for (p in AdvancedProjects.all) {
            assertEquals(p.id, 3, p.hints.size)
            assertTrue(p.id, p.cases.size >= 3)
            assertTrue(p.id, p.explanation.isNotBlank())
        }
    }
    @Test fun matchingConsoleWithoutRequiredFileFails() {
        val p = AdvancedProjects.all.first { it.id == "advanced-students" }
        val r = BeginnerProjects.verify(p, "print('Ben\\n95')").first()
        assertEquals("Ben\n95", r.output)
        assertFalse(r.passed)
    }
    @Test fun invalidConfigurationMustNotCreateFile() {
        val p = AdvancedProjects.all.first { it.id == "advanced-config" }
        val r = BeginnerProjects.verify(p, "f = open('config.json', 'w')\nf.write('bad')\nf.close()\nprint('Invalid')")[2]
        assertFalse(r.passed)
    }
    @Test fun olderProjectSolutionsRemainCompatible() {
        for (p in BeginnerProjects.all + IntermediateProjects.all) {
            assertTrue(p.id, BeginnerProjects.verify(p, p.solution).all { it.passed })
        }
    }
}
