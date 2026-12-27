package dev.linqfy.bigCasares.modules.wheelchair;

/**
 * Cuánto giraron las ruedas de una silla. Lo escribe el hilo del servidor y lo lee BetterModel desde los suyos.
 */
final class WheelRoll {

    /** Radios en el modelo, en bloques. */
    static final double WHEEL_RADIUS = 7.5 / 16.0;
    static final double CASTER_RADIUS = 2.0 / 16.0;
    /** Más rápido que esto por tick, los rayos parecen quietos o que giran al revés. */
    static final double MAX_WHEEL_STEP = Math.toRadians(40.0);
    static final double MAX_CASTER_STEP = Math.toRadians(60.0);
    private static final double FULL_TURN = 2.0 * Math.PI;

    private volatile float wheels;
    private volatile float casters;

    /** @param blocks lo que avanzó en este tick; negativo, marcha atrás */
    void advance(double blocks) {
        wheels = turn(wheels, blocks / WHEEL_RADIUS, MAX_WHEEL_STEP);
        casters = turn(casters, blocks / CASTER_RADIUS, MAX_CASTER_STEP);
    }

    private static float turn(float angle, double step, double limit) {
        return (float) ((angle + Math.clamp(step, -limit, limit)) % FULL_TURN);
    }

    /** Ángulo de las ruedas grandes, en radianes: crece hacia adelante. */
    float wheels() {
        return wheels;
    }

    /** Ángulo de las ruedas chicas de adelante. */
    float casters() {
        return casters;
    }
}
