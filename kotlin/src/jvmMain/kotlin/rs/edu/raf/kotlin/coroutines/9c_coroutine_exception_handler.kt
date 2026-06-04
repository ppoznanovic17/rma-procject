package rs.edu.raf.kotlin.coroutines

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {

    val errorHandler = CoroutineExceptionHandler { context, exception ->
        println("Caught exception $exception")
    }

    // Nacin 1
//    supervisorScope {
//        launch(errorHandler) {
//            println("Coroutine start")
//            throw RuntimeException("Something unexpected happened.")
//        }
//    }

    // Nacin 2 -> neispravno
//    val job2 = launch(errorHandler) {
//        println("Coroutine start")
//        throw RuntimeException("Something unexpected happened.")
//    }
//    job2.join()


    // Nacin 2 - ispravno
    val supervisorJob = SupervisorJob()
    val job3 = launch(supervisorJob + errorHandler) {
        println("Coroutine start")
        throw RuntimeException("Something unexpected happened.")
    }
    job3.join()

    println("Done")
}
