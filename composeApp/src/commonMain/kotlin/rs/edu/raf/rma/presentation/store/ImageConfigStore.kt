package rs.edu.raf.rma.presentation.store

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import rs.edu.raf.rma.data.model.ImageConfig

class ImageConfigStore {
    private val _config = MutableStateFlow<ImageConfig?>(null)
    val config: StateFlow<ImageConfig?> = _config.asStateFlow()

    fun set(config: ImageConfig) {
        _config.value = config
    }
}
