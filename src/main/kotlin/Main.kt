package org.example

import java.nio.file.Files
import java.nio.file.Paths
import kotlin.io.path.bufferedReader
import kotlin.io.path.bufferedWriter
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    if (args.size < 2) {
        printUsage()
        exitProcess(1)
    }

    val inputFile = args[0]
    val tolerance = args[1].toDoubleOrNull()

    if (tolerance == null || tolerance < 0) {
        println("Error: tolerance must be non negative number")
        printUsage()
        exitProcess(1)
    }

    println("=".repeat(60))
    println(" Line Simplification Tool")
    println("=".repeat(60))
    println("   Input file: $inputFile")
    println("   Tolerance: $tolerance\n")

    println(":: Reading input data...")
    val points = readPointsFromCsv(inputFile)
    println("   Loaded ${points.size} points")

    println(":: Applying simplification algorithm...")
    val startTime = System.currentTimeMillis()
    val simplified = SimplificationUtil.simplify(points, tolerance)
    val endTime = System.currentTimeMillis()

    val reduction = (1.0 - simplified.size.toDouble() / points.size) * 100
    println("   Simplified to ${simplified.size} points")
    println("   Reduction: ${"%.2f".format(reduction)}%")
    println("   Processing time: ${endTime - startTime}ms")
    println()

    val outputCsv = "output.csv"
    println(":: Writing results to $outputCsv...")
    writePointsToCsv(simplified, outputCsv)
    println("   CSV file created")

    val outputHtml = "visualization.html"
    println(":: Generating HTML visualization...")
    generateHtmlVisualization(points, simplified, tolerance, outputHtml)
    println(":: HTML file created\n")

    // Get absolute path for clickable link
    val absolutePath = Paths.get(outputHtml).toAbsolutePath().toString()
    val fileUrl = "file://$absolutePath"

    println("=".repeat(60))
    println("   Done!")
    println("   Now you can open visualization in your browser:")
    println("   " + makeFormattedLink(fileUrl, absolutePath))
    println("=".repeat(60))
}

fun makeFormattedLink(fileUrl: String, label: String): String {
    // ANSI codes: blue color + underline + hyperlink
    var esc = "\u001b["
    val blue = esc + "34m"
    val underline = esc + "4m"
    val reset = esc + "0m"

    return "$blue$underline\u001b]8;;$fileUrl\u001b\\$label\u001b]8;;\u001b\\$reset"
}

fun printUsage() {
    println("\nUsage: ./gradlew run --args=\"<input-file> <tolerance>\"\n")
    println("Arguments:")
    println("  input-file  - Path to CSV file with points (x, y)")
    println("  tolerance   - Maximum allowed deviation (positive number)\n")
    println("Example:")
    println("  ./gradlew run --args=\"src/test/resources/data.txt 0.001\"\n")
}

fun readPointsFromCsv(filePath: String): List<Point> {
    val points = mutableListOf<Point>()
    val path = Paths.get(filePath)

    if (!Files.exists(path)) {
        println("   Error: File not found: $filePath")
        exitProcess(1)
    }

    path.bufferedReader().use { reader ->
        reader.lineSequence().forEachIndexed { index, line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty()) return@forEachIndexed

            try {
                val parts = trimmed.split(",")
                if (parts.size >= 2) {
                    val x = parts[0].trim().toDouble()
                    val y = parts[1].trim().toDouble()
                    points.add(Point(x, y))
                }
            } catch (e: NumberFormatException) {
                System.err.println("Warning: Failed to parse line ${index + 1}: $line")
            }
        }
    }

    if (points.isEmpty()) {
        println("Error: No valid points found in $filePath")
        exitProcess(1)
    }

    return points
}

fun writePointsToCsv(points: List<Point>, filePath: String) {
    val path = Paths.get(filePath)
    path.bufferedWriter().use { writer ->
        points.forEach { point ->
            writer.write("%.6f, %.6f\n".format(point.x, point.y))
        }
    }
}

fun generateHtmlVisualization(
    original: List<Point>,
    simplified: List<Point>,
    tolerance: Double,
    filePath: String
) {
    val template = object {}.javaClass.getResourceAsStream("/visualization-template.html")
        ?.bufferedReader()
        ?.readText()
        ?: throw IllegalStateException("Template file not found")

    val originalJson = original.joinToString(",\n\t") {
        "{x: ${"%.3f".format(it.x)}, y: ${"%.3f".format(it.y)}}"
    }

    val simplifiedJson = simplified.joinToString(",\n\t") {
        "{x: ${"%.3f".format(it.x)}, y: ${"%.3f".format(it.y)}}"
    }

    val reduction = 100.0 - (simplified.size.toDouble() / original.size) * 100

    // Replace placeholders
    val html = template
        .replace("{{ORIGINAL_COUNT}}", original.size.toString())
        .replace("{{SIMPLIFIED_COUNT}}", simplified.size.toString())
        .replace("{{REDUCTION}}", "%.1f".format(reduction))
        .replace("{{TOLERANCE}}", tolerance.toString())
        .replace("{{ORIGINAL_DATA}}", originalJson)
        .replace("{{SIMPLIFIED_DATA}}", simplifiedJson)

    val path = Paths.get(filePath)
    path.bufferedWriter().use { writer ->
        writer.write(html)
    }
}
