package io.routeready.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.math.BigDecimal

internal data class BoundsDTO(
    val minimum: BigDecimal,
    val maximum: BigDecimal,
)

internal data class CapacityDTO(
    val baseStopsPerHour: BigDecimal,
    val transportMultipliers: Map<String, BigDecimal>,
    val areaMultipliers: Map<String, BigDecimal>,
)

internal data class ConfigDTO(
    val version: Int,
    val weeklyHours: BoundsDTO,
    val equipmentRequirements: Map<String, List<String>>,
    val capacity: CapacityDTO,
)

internal data class StepDTO(
    val id: String,
    val type: String,
    val options: List<String>?,
)

internal data class FlowDTO(
    val version: Int,
    val steps: List<StepDTO>,
)

internal object JsonDocuments {
    fun decodeFlow(text: String): FlowDTO {
        val root = Json.parseToJsonElement(text).jsonObject()
        return FlowDTO(
            version = root.int("version"),
            steps = root.array("steps").map { it.jsonObject().toStep() },
        )
    }

    fun decodeConfig(text: String): ConfigDTO {
        val root = Json.parseToJsonElement(text).jsonObject()
        val hours = root.obj("weeklyHours")
        val capacity = root.obj("capacity")
        return ConfigDTO(
            version = root.int("version"),
            weeklyHours = BoundsDTO(hours.decimal("minimum"), hours.decimal("maximum")),
            equipmentRequirements = root.obj("equipmentRequirements").stringListMap(),
            capacity =
                CapacityDTO(
                    baseStopsPerHour = capacity.decimal("baseStopsPerHour"),
                    transportMultipliers = capacity.obj("transportMultipliers").decimalMap(),
                    areaMultipliers = capacity.obj("areaMultipliers").decimalMap(),
                ),
        )
    }

    private fun JsonObject.toStep(): StepDTO {
        val options = this["options"]
        return StepDTO(
            id = string("id"),
            type = string("type"),
            options = if (options == null || options is JsonNull) null else options.stringArray(),
        )
    }

    private fun JsonElement.jsonObject(): JsonObject = this as? JsonObject ?: throw IllegalArgumentException("Expected a JSON object")

    private fun JsonObject.obj(name: String): JsonObject = (this[name] ?: throw IllegalArgumentException("Missing $name")).jsonObject()

    private fun JsonObject.array(name: String): JsonArray =
        this[name] as? JsonArray ?: throw IllegalArgumentException("Expected an array at $name")

    private fun JsonObject.string(name: String): String {
        val primitive = this[name] as? JsonPrimitive ?: throw IllegalArgumentException("Expected a string at $name")
        if (!primitive.isString) {
            throw IllegalArgumentException("Expected a string at $name")
        }
        return primitive.content
    }

    private fun JsonObject.int(name: String): Int {
        val primitive = this[name] as? JsonPrimitive ?: throw IllegalArgumentException("Expected an integer at $name")
        if (primitive.isString) {
            throw IllegalArgumentException("Expected an integer at $name")
        }
        return primitive.content.toIntOrNull() ?: throw IllegalArgumentException("Expected an integer at $name")
    }

    private fun JsonObject.decimal(name: String): BigDecimal {
        val primitive = this[name] as? JsonPrimitive ?: throw IllegalArgumentException("Expected a number at $name")
        if (primitive.isString) {
            throw IllegalArgumentException("Expected a number at $name")
        }
        return primitive.content.toBigDecimalOrNull()
            ?: throw IllegalArgumentException("Expected a number at $name")
    }

    private fun JsonElement.stringArray(): List<String> =
        (this as? JsonArray ?: throw IllegalArgumentException("Expected an array"))
            .map { entry ->
                val primitive =
                    entry as? JsonPrimitive
                        ?: throw IllegalArgumentException("Expected an array of strings")
                if (!primitive.isString) {
                    throw IllegalArgumentException("Expected an array of strings")
                }
                primitive.content
            }

    private fun JsonObject.stringListMap(): Map<String, List<String>> = entries.associate { (key, value) -> key to value.stringArray() }

    private fun JsonObject.decimalMap(): Map<String, BigDecimal> =
        entries.associate { (key, value) ->
            val primitive =
                value as? JsonPrimitive
                    ?: throw IllegalArgumentException("Expected a map of numbers")
            if (primitive.isString) {
                throw IllegalArgumentException("Expected a map of numbers")
            }
            key to (
                primitive.content.toBigDecimalOrNull()
                    ?: throw IllegalArgumentException("Expected a map of numbers")
            )
        }
}
