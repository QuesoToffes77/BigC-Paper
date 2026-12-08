package dev.linqfy.bigCasares.modules.alexscaves.core.block;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NoteBlockPistonRuleTest {

    @Test
    void vanillaNoteBlocksMoveWhenPaperKeepsTheirInstrument() {
        assertFalse(NoteBlockListener.holdsNoteBlock(Material.NOTE_BLOCK, true));
    }

    @Test
    void vanillaNoteBlocksStayWhenALandingWouldRewriteThem() {
        assertTrue(NoteBlockListener.holdsNoteBlock(Material.NOTE_BLOCK, false));
        assertFalse(NoteBlockListener.holdsNoteBlock(Material.STONE, false));
    }
}
