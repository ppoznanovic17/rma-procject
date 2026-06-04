package rs.edu.raf.rma

import androidx.compose.ui.window.ComposeUIViewController
import rs.edu.raf.rma.di.initKoin

@Suppress("unused")
fun MainViewController(): androidx.compose.ui.window.UIViewController {
    initKoin()
    return ComposeUIViewController { App() }
}
