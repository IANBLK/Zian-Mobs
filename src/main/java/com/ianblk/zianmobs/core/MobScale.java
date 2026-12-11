package com.ianblk.zianmobs.core;

import java.util.logging.Logger;

/** Tamaño de un mob (atributo SCALE): rango válido, aviso y lectura tolerante de archivos editados a mano. Sin Minecraft para poder probarlo. */
public final class MobScale {
    public static final double MIN = 0.5, MAX = 8, RECOMMENDED = 3;
    private static final Logger LOG = Logger.getLogger("zianmobs");
    private MobScale() {}

    public static boolean valid(double scale) { return Double.isFinite(scale) && scale >= MIN && scale <= MAX; }
    public static boolean aboveRecommended(double scale) { return valid(scale) && scale > RECOMMENDED; }

    /** Guardado del editor y comandos: rechaza con un mensaje que dice cómo arreglarlo. */
    public static double require(double scale) {
        if (!valid(scale)) throw new IllegalArgumentException("Tamaño fuera de rango: escribe un valor entre 0,5 y 8 (1 = normal, 2 = doble).");
        return scale;
    }

    /** Lectura: 0 = campo ausente (config antigua) -> 1; fuera de rango o ilegible -> se ajusta y se avisa en el log, sin romper el arranque. */
    public static double normalize(double scale, String mob) {
        if (scale == 0) return 1.0;
        if (valid(scale)) return scale;
        double fixed = Double.isFinite(scale) ? Math.max(MIN, Math.min(MAX, scale)) : 1.0;
        LOG.warning("Zian Mobs: scale " + scale + " of mob '" + mob + "' is outside 0.5-8; using " + fixed);
        return fixed;
    }
}
