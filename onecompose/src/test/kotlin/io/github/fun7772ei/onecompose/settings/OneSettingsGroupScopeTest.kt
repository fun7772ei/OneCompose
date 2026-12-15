package io.github.fun7772ei.onecompose.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class OneSettingsGroupScopeTest {

    @Test
    fun scopeCollectsOnlyVisibleEntriesInOrder() {
        val showOptional = false
        val scope = OneSettingsGroupScope().apply {
            item("first") {}
            if (showOptional) {
                item("hidden") {}
            }
            item("second") {}
        }
        assertEquals(listOf("first", "second"), scope.entries.map { it.key })
    }
}
