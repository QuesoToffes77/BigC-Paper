package dev.linqfy.bigCasares.modules.wheelchair;

import com.google.common.collect.MapMaker;

import java.util.Map;

/**
 * Recuerda qué objetos ya pasaron, sin retenerlos en memoria. Los distingue por identidad: los trackers de BetterModel
 * son iguales entre sí si llevan el mismo modelo, así que todas las sillas contarían como una sola.
 */
final class FirstTime<T> {

    private final Map<T, Boolean> seen = new MapMaker().weakKeys().makeMap();

    /** @return si es la primera vez que se pregunta por este objeto */
    boolean of(T object) {
        return seen.putIfAbsent(object, Boolean.TRUE) == null;
    }
}
