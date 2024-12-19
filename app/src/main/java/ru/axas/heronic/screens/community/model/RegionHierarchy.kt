package ru.axas.heronic.screens.community.model

/**
 * Класс для построения иерархии вложенных регионов
 * ```kotlin
 * val hierarchy = buildRegionHierarchy(regions)
 * hierarchy.forEach { h1 ->
 *     println(h1)
 *     h1.subregions.forEach { h2 ->
 *         println("- $h2")
 *         h2.subregions.forEach { h3 ->
 *             println("- - $h3")
 *             h3.subregions.forEach { h4 ->
 *                 println("- - - $h4")
 *             }
 *         }
 *     }
 * }
 * ```
 *
 * Пример: images/RegionHierarchyExample.png
 */
data class RegionHierarchy(
    val id: String,
    val code: String,
    val name: String,
    val path: String,
    val score: Int,
    val subregions: MutableList<RegionHierarchy> = mutableListOf()
) {
    companion object {
        fun build(flatRegions: List<RegionHierarchy>): List<RegionHierarchy> {
            val regionsGroup = flatRegions.groupBy { it.path.split(":").size }.values.reversed()
            regionsGroup.indices.forEach { groupIndex ->
                if (groupIndex == regionsGroup.lastIndex) return@forEach
                regionsGroup[groupIndex].forEach { region ->
                    val nextIndex = regionsGroup[groupIndex + 1].indexOfFirst {
                        region.path.split(":").first() == it.code
                    }
                    regionsGroup[groupIndex + 1][nextIndex].subregions.add(region)
                }
            }
            return regionsGroup.last()
        }
    }
}