package com.filmcamera.domain

import java.util.Locale

/**
 * Pure-Kotlin helpers for the Spektrafilm develop-parity parameter set.
 *
 * Defaults come from the pinned reference GUI state (bake/spektra_export.py ->
 * per-pack defaults.kv). User edits are stored as a diff of "path=value" lines
 * against those defaults, exactly like the native ParamSet parser consumes.
 */
object SpektraDevelop {

    /** Parse "path=value" lines (defaults.kv / overrides), skipping comments. */
    fun parseKv(text: String): LinkedHashMap<String, String> {
        val out = LinkedHashMap<String, String>()
        for (raw in text.lineSequence()) {
            val line = raw.trim()
            if (line.isEmpty() || line.startsWith("#")) continue
            val eq = line.indexOf('=')
            if (eq <= 0) continue
            out[line.substring(0, eq)] = line.substring(eq + 1)
        }
        return out
    }

    /** Merge diff overrides onto defaults (override wins; unknown keys kept). */
    fun merge(defaults: Map<String, String>, overridesText: String): LinkedHashMap<String, String> {
        val out = LinkedHashMap(defaults)
        out.putAll(parseKv(overridesText))
        return out
    }

    /** Diff lines for values that differ from defaults, in defaults order. */
    fun formatOverrides(values: Map<String, String>, defaults: Map<String, String>): String {
        val lines = mutableListOf<String>()
        for ((key, def) in defaults) {
            val v = values[key]
            if (v != null && v != def) lines += "$key=$v"
        }
        for ((key, v) in values) {
            if (key !in defaults) lines += "$key=$v"
        }
        return lines.joinToString("\n")
    }

    fun splitComponents(value: String): List<String> =
        if (value.isEmpty()) emptyList() else value.split(",")

    fun joinComponents(parts: List<String>): String = parts.joinToString(",")

    fun formatNumber(v: Double): String {
        if (!v.isFinite()) return "0"
        if (v == Math.rint(v) && Math.abs(v) < 1e15) return v.toLong().toString()
        return String.format(Locale.US, "%.10g", v)
    }

    fun parseDouble(value: String, fallback: Double): Double =
        value.trim().toDoubleOrNull()?.takeIf { it.isFinite() } ?: fallback

    fun isBoolTrue(value: String): Boolean = value.trim() == "1" || value.trim() == "true"
}
