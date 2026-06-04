package rs.edu.raf.kotlin.flow

import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.shareIn
import kotlin.time.Duration.Companion.milliseconds

suspend fun main() = coroutineScope {
    val coldFlow = flowOf(1, 2, 3, 4, 5)

//    coldFlow.onEach { println("Cold1 flow = $it") }.launchIn(this)
//    coldFlow.onEach { println("Cold2 flow = $it") }.launchIn(this)
//    coldFlow.onEach { println("Cold3 flow = $it") }.launchIn(this)

    val hotFlow = coldFlow.shareIn(
        scope = this,
        started = SharingStarted.Lazily,
        replay = 1,
    )

    hotFlow.onEach { println("Hot1 flow = $it") }.launchIn(this)
    delay(1.milliseconds)
    hotFlow.onEach { println("Hot2 flow = $it") }.launchIn(this)
    hotFlow.onEach { println("Hot3 flow = $it") }.launchIn(this)

    Unit
}