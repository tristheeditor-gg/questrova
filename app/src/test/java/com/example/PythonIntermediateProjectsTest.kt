package com.example

import com.example.curriculum.BeginnerProjects
import com.example.curriculum.IntermediateProjects
import org.junit.Assert.*
import org.junit.Test

class PythonIntermediateProjectsTest {
    @Test fun catalogContainsTenNewProjects() {
        assertEquals(10, IntermediateProjects.all.size)
        assertEquals(10, BeginnerProjects.all.size)
        val ids = (BeginnerProjects.all + IntermediateProjects.all).map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }
    @Test fun everyProjectHasMultipleCasesAndHints() {
        for (project in IntermediateProjects.all) {
            assertTrue(project.id, project.cases.size >= 3)
            assertEquals(project.id, 3, project.hints.size)
            assertTrue(project.explanation.isNotBlank())
        }
    }
    @Test fun allIntermediateSolutionsPass() {
        for (project in IntermediateProjects.all) {
            for (result in BeginnerProjects.verify(project, project.solution)) {
                assertTrue("${project.id}: ${result.error}; expected ${result.case.expected}; actual ${result.output}", result.passed)
            }
        }
    }
    @Test fun constantOutputDoesNotPassSalesProject() {
        val project = IntermediateProjects.all.first { it.id == "intermediate-sales" }
        assertFalse(BeginnerProjects.verify(project, "print('Total: 700')").all { it.passed })
    }
    @Test fun beginnerSolutionsStillPass() {
        for (project in BeginnerProjects.all) {
            assertTrue(project.id, BeginnerProjects.verify(project, project.solution).all { it.passed })
        }
    }
    @Test fun unsupportedImportsRemainBlocked() {
        val project = IntermediateProjects.all.first()
        assertTrue(BeginnerProjects.verify(project, "import os").none { it.passed })
    }
}
