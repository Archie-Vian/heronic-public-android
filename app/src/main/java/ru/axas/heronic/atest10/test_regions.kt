package ru.axas.heronic.atest10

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
                if (groupIndex == regionsGroup.size - 1) return@forEach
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

fun main() {
    val regions = listOf(
        RegionHierarchy(
            "6b4c6824-efc2-4c03-a6dd-b939b9a03521",
            "RUSSIA",
            "Российская федерация",
            "",
            51
        ),
        RegionHierarchy(
            "84c655ff-48b4-4621-9083-9209ca9a67bc",
            "SRZPD",
            "Северо-Западный федеральный округ",
            "RUSSIA:",
            51
        ),
        RegionHierarchy(
            "c57b6ea3-469f-4e4a-86ba-7437d07128e6",
            "LENOBL",
            "Ленинградская область",
            "SRZPD:RUSSIA:",
            0
        ),
        RegionHierarchy(
            "c57b6ea3-469f-4a-86ba-7437d07128e6",
            "LON",
            "Ленин",
            "SRZPD:RUSSIA:",
            0
        ),
        RegionHierarchy(
            "c27b6ea3-469f-4e4a-86ba-7437d07128e6",
            "NOVODEV",
            "Новое Девяткино",
            "LENOBL:SRZPD:RUSSIA:",
            0
        ),
        RegionHierarchy(
            "c27ba3-469f-4e4a-86ba-7437d07128e6",
            "101DEV",
            "Новое Девяткино",
            "LON:SRZPD:RUSSIA:",
            0
        )
    )

    val hierarchy = RegionHierarchy.build(regions)
    hierarchy.forEach { h1 ->
        println(h1)
        h1.subregions.forEach { h2 ->
            println("- $h2")
            h2.subregions.forEach { h3 ->
                println("- - $h3")
                h3.subregions.forEach { h4 ->
                    println("- - - $h4")
                }
            }
        }
    }
}
