package io.routeready.designsystem.theme

import java.lang.reflect.Modifier

/** The names a token class declares, so a token without a row in the specification fails a test. */
internal fun tokenNames(type: Class<*>): Set<String> =
    type.declaredFields
        .filterNot { it.isSynthetic || it.name.startsWith("$") || it.name == "INSTANCE" }
        .filter { Modifier.isPrivate(it.modifiers) }
        .map { it.name }
        .toSet()
