package dev.maximus.sigilum.api.sigil;

import dev.maximus.sigilum.world.circuit.sigil.SigilPattern;

public interface PatternedSigilBehaviour extends SigilBehaviour {
    SigilPattern pattern();

    default boolean isManaInput() {
        return false;
    }
}