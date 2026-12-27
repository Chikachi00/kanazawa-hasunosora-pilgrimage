package com.chikachi.hasunosora.pilgrimage.util

import android.net.Uri
import com.chikachi.hasunosora.pilgrimage.model.Spot
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class PlannedRouteStop(
    val order: Int,
    val spot: Spot,
    val legDistanceMeters: Double,
    val estimatedWalkMinutes: Int,
    val isClosedOnDay: Boolean,
    val isPermanentlyClosed: Boolean
)

data class PlannedRouteResult(
    val stops: List<PlannedRouteStop>,
    val totalDistanceMeters: Double,
    val totalWalkMinutes: Int,
    val algorithmLabel: String
)

/**
 * Local open-TSP pilgrimage route optimizer (fixed start, no forced return):
 * - N <= 12: Exact Held-Karp dynamic programming O(N^2 * 2^N), < 1ms on device.
 * - N > 12: Nearest-Neighbor construction + 2-Opt crossing elimination O(N^2), < 3ms.
 * Permanently closed spots are appended at the bottom so active spots stay optimal.
 */
object RoutePlanner {

    private const val ROAD_DETOUR_FACTOR = 1.32
    private const val WALK_METERS_PER_MIN = 75.0

    fun distanceMeters(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val r = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2).pow(2)
        return 2 * r * atan2(sqrt(a), sqrt(1 - a))
    }

    fun optimizeRoute(
        spots: List<Spot>,
        startLat: Double,
        startLng: Double,
        weekdayCode: String?
    ): PlannedRouteResult {
        if (spots.isEmpty()) {
            return PlannedRouteResult(emptyList(), 0.0, 0, "Empty")
        }

        val active = spots.filter { it.status != "closed_permanently" }
        val permClosed = spots.filter { it.status == "closed_permanently" }

        val (orderedActive, algoLabel) = when {
            active.size <= 1 -> active to "直达"
            active.size <= 12 -> solveHeldKarp(active, startLat, startLng) to "精确最优 (Held-Karp)"
            else -> solveNearestNeighbor2Opt(active, startLat, startLng) to "2-Opt 局部最优"
        }

        val resultStops = mutableListOf<PlannedRouteStop>()
        var prevLat = startLat
        var prevLng = startLng
        var totalDist = 0.0
        var totalWalkMin = 0

        orderedActive.forEachIndexed { idx, spot ->
            val legMeters = distanceMeters(prevLat, prevLng, spot.lat, spot.lng)
            val roadMeters = legMeters * ROAD_DETOUR_FACTOR
            val walkMin = (roadMeters / WALK_METERS_PER_MIN).roundToInt().coerceAtLeast(1)
            totalDist += legMeters
            totalWalkMin += walkMin
            resultStops.add(
                PlannedRouteStop(
                    order = idx + 1,
                    spot = spot,
                    legDistanceMeters = legMeters,
                    estimatedWalkMinutes = walkMin,
                    isClosedOnDay = weekdayCode != null && spot.closedDays.contains(weekdayCode),
                    isPermanentlyClosed = false
                )
            )
            prevLat = spot.lat
            prevLng = spot.lng
        }

        permClosed.forEachIndexed { idx, spot ->
            val legMeters = distanceMeters(prevLat, prevLng, spot.lat, spot.lng)
            resultStops.add(
                PlannedRouteStop(
                    order = orderedActive.size + idx + 1,
                    spot = spot,
                    legDistanceMeters = legMeters,
                    estimatedWalkMinutes = ((legMeters * ROAD_DETOUR_FACTOR) / WALK_METERS_PER_MIN).roundToInt().coerceAtLeast(1),
                    isClosedOnDay = false,
                    isPermanentlyClosed = true
                )
            )
        }

        return PlannedRouteResult(
            stops = resultStops,
            totalDistanceMeters = totalDist,
            totalWalkMinutes = totalWalkMin,
            algorithmLabel = algoLabel
        )
    }

    private fun solveHeldKarp(spots: List<Spot>, startLat: Double, startLng: Double): List<Spot> {
        val n = spots.size
        val startDist = DoubleArray(n) { i -> distanceMeters(startLat, startLng, spots[i].lat, spots[i].lng) }
        val dist = Array(n) { i ->
            DoubleArray(n) { j ->
                if (i == j) 0.0 else distanceMeters(spots[i].lat, spots[i].lng, spots[j].lat, spots[j].lng)
            }
        }

        val fullMask = (1 shl n) - 1
        val dp = Array(1 shl n) { DoubleArray(n) { Double.POSITIVE_INFINITY } }
        val parent = Array(1 shl n) { IntArray(n) { -1 } }

        for (i in 0 until n) {
            dp[1 shl i][i] = startDist[i]
        }

        for (mask in 1..fullMask) {
            for (last in 0 until n) {
                if ((mask and (1 shl last)) == 0) continue
                val curCost = dp[mask][last]
                if (!curCost.isFinite()) continue
                for (next in 0 until n) {
                    if ((mask and (1 shl next)) != 0) continue
                    val nextMask = mask or (1 shl next)
                    val cand = curCost + dist[last][next]
                    if (cand < dp[nextMask][next]) {
                        dp[nextMask][next] = cand
                        parent[nextMask][next] = last
                    }
                }
            }
        }

        var bestLast = 0
        var bestCost = Double.POSITIVE_INFINITY
        for (i in 0 until n) {
            if (dp[fullMask][i] < bestCost) {
                bestCost = dp[fullMask][i]
                bestLast = i
            }
        }

        val order = IntArray(n)
        var curMask = fullMask
        var cur = bestLast
        for (idx in n - 1 downTo 0) {
            order[idx] = cur
            val prev = parent[curMask][cur]
            curMask = curMask xor (1 shl cur)
            cur = prev
        }
        return order.map { spots[it] }
    }

    private fun solveNearestNeighbor2Opt(spots: List<Spot>, startLat: Double, startLng: Double): List<Spot> {
        val n = spots.size
        val visited = BooleanArray(n)
        val path = IntArray(n)
        var curLat = startLat
        var curLng = startLng

        for (step in 0 until n) {
            var bestIdx = -1
            var bestDist = Double.POSITIVE_INFINITY
            for (i in 0 until n) {
                if (visited[i]) continue
                val d = distanceMeters(curLat, curLng, spots[i].lat, spots[i].lng)
                if (d < bestDist) {
                    bestDist = d
                    bestIdx = i
                }
            }
            visited[bestIdx] = true
            path[step] = bestIdx
            curLat = spots[bestIdx].lat
            curLng = spots[bestIdx].lng
        }

        fun pathCost(p: IntArray): Double {
            var sum = distanceMeters(startLat, startLng, spots[p[0]].lat, spots[p[0]].lng)
            for (i in 0 until p.size - 1) {
                sum += distanceMeters(spots[p[i]].lat, spots[p[i]].lng, spots[p[i + 1]].lat, spots[p[i + 1]].lng)
            }
            return sum
        }

        var improved = true
        var iterations = 0
        while (improved && iterations < 40) {
            improved = false
            iterations++
            val baseCost = pathCost(path)
            outer@ for (i in 0 until n - 1) {
                for (j in i + 1 until n) {
                    val cand = path.copyOf()
                    var l = i
                    var r = j
                    while (l < r) {
                        val tmp = cand[l]
                        cand[l] = cand[r]
                        cand[r] = tmp
                        l++
                        r--
                    }
                    if (pathCost(cand) + 1.0 < baseCost) {
                        System.arraycopy(cand, 0, path, 0, n)
                        improved = true
                        break@outer
                    }
                }
            }
        }

        return path.map { spots[it] }
    }

    fun buildGoogleMapsMultiStopUrl(
        startLat: Double,
        startLng: Double,
        orderedSpots: List<Spot>
    ): String? {
        val active = orderedSpots.filter { it.status != "closed_permanently" }.take(9)
        if (active.isEmpty()) return null
        val origin = "$startLat,$startLng"
        val dest = "${active.last().lat},${active.last().lng}"
        val waypoints = if (active.size > 1) {
            active.dropLast(1).joinToString("|") { "${it.lat},${it.lng}" }
        } else null
        val sb = StringBuilder("https://www.google.com/maps/dir/?api=1")
        sb.append("&origin=").append(Uri.encode(origin))
        sb.append("&destination=").append(Uri.encode(dest))
        if (!waypoints.isNullOrBlank()) {
            sb.append("&waypoints=").append(Uri.encode(waypoints))
        }
        sb.append("&travelmode=walking")
        return sb.toString()
    }
}
