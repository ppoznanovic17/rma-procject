package rs.edu.raf.rma.core.auth

import java.io.File

private const val AUTH_DATA_FILE_NAME = "auth_data.json"

actual fun createAuthDataStorePath(): String {
    val appDir = File(System.getProperty("user.home"), ".rma/datastore")
    appDir.mkdirs()
    return File(appDir, AUTH_DATA_FILE_NAME).absolutePath
}
