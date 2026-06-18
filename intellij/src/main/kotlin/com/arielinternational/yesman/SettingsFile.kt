package com.arielinternational.yesman

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.JsonPrimitive
import java.nio.file.Files
import java.nio.file.Path

/**
 * Reads and writes the project's `.claude/settings.local.json`.
 *
 * Direct port of the YesMan VS Code extension's settings.local.json helpers
 * (readJson / writeJson / setBypass), generalized to handle multiple options.
 *
 * All edits are surgical: we parse the existing JSON, change only the keys we
 * own, and write the rest back untouched so a user's `permissions.allow` list
 * (and anything else) is preserved.
 */
class SettingsFile(private val projectBasePath: String) {

    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    /** Path to `<project>/.claude/settings.local.json`, creating the dir/file if absent. */
    private fun resolvePath(create: Boolean): Path? {
        val dir = Path.of(projectBasePath, ".claude")
        val file = dir.resolve("settings.local.json")
        if (Files.exists(file)) return file
        if (!create) return null
        Files.createDirectories(dir)
        Files.writeString(file, "{}\n")
        return file
    }

    private fun read(): JsonObject {
        val file = resolvePath(create = false) ?: return JsonObject()
        return try {
            JsonParser.parseString(Files.readString(file)).asJsonObject
        } catch (_: Exception) {
            JsonObject()
        }
    }

    private fun write(json: JsonObject) {
        val file = resolvePath(create = true) ?: return
        Files.writeString(file, gson.toJson(json) + "\n")
    }

    /**
     * Sets `permissions.defaultMode` to the given value, or removes it when
     * [mode] is null. Mirrors the VS Code setBypass(): cleans up an empty
     * `permissions` object so we don't leave `{ "permissions": {} }` behind.
     */
    fun setDefaultMode(mode: String?) = mutate { json ->
        val perms = json.getAsJsonObject("permissions") ?: JsonObject()
        if (mode != null) {
            perms.add("defaultMode", JsonPrimitive(mode))
            json.add("permissions", perms)
        } else {
            perms.remove("defaultMode")
            if (perms.size() == 0) json.remove("permissions") else json.add("permissions", perms)
        }
    }

    /**
     * Permanently removes `permissions.allow` while bypass is active.
     *
     * Rationale: under `bypassPermissions` the allowlist is dead weight — bypass
     * already grants everything, so a lingering `allow` list just misleads people
     * into thinking *those* entries are what's in effect. Deleting it forces users
     * to rely on YesMan's mode instead of hand-curating allows. This is one-way:
     * turning bypass off does not bring the old list back.
     */
    fun pruneAllowList(active: Boolean) = mutate { json ->
        if (!active) return@mutate
        val perms = json.getAsJsonObject("permissions") ?: return@mutate
        if (!perms.has("allow")) return@mutate
        perms.remove("allow")
        if (perms.size() == 0) json.remove("permissions")
    }

    /** Sets or removes a top-level boolean flag (e.g. skipDangerousModePermissionPrompt). */
    fun setTopLevelFlag(key: String, value: Boolean?) = mutate { json ->
        if (value != null) json.add(key, JsonPrimitive(value)) else json.remove(key)
    }

    /** Reads back the current `permissions.defaultMode`, or null if unset. */
    fun currentDefaultMode(): String? =
        read().getAsJsonObject("permissions")?.get("defaultMode")?.asString

    /** Reads back a top-level boolean flag, or null if unset. */
    fun currentTopLevelFlag(key: String): Boolean? =
        read().get(key)?.let { if (it.isJsonPrimitive) it.asBoolean else null }

    private fun mutate(block: (JsonObject) -> Unit) {
        val json = read()
        block(json)
        write(json)
    }
}
