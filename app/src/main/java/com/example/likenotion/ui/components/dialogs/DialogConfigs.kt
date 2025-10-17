package com.example.likenotion.ui.components.dialogs

import com.example.likenotion.ui.model.DialogConfig
import com.example.likenotion.ui.model.DialogType

object DialogConfigs {

    private const val SUCCESS_DIALOG_TITLE = "Éxito"
    private const val ERROR_DIALOG_TITLE = "Error"
    private const val NO_CONNECTION_TITLE = "Sin Conexión"
    private const val CONNECTION_FAILED = "Conexión Fallida"
    private const val WARNING_DIALOG_TITLE = "Advertencia"
    private const val INFO_DIALOG_TITLE = "Información"
    private const val NOT_FOUND = "No encontrado"
    private const val INVALID_CREDENTIALS_TITLE = "Credenciales Incorrectas"
    private const val INTERNAL_ERROR_TITLE = "Error del Sistema"

    // login dialogs
    fun credentialsWrongDialog(onDismiss: () -> Unit = {}) = DialogConfig(
        type = DialogType.ERROR,
        title = INVALID_CREDENTIALS_TITLE,
        message = "El usuario o contraseña ingresados son incorrectos. \nPor favor, verifique sus credenciales e intente nuevamente.",
        confirmText = "Reintentar",
        onConfirm = onDismiss
    )

    fun internalErrorDialog(onDismiss: () -> Unit = {}) = DialogConfig(
        type = DialogType.ERROR,
        title = INTERNAL_ERROR_TITLE,
        message = "Ha ocurrido un error interno en el sistema. \nPor favor, intente nuevamente en unos momentos.",
        confirmText = "Cerrar",
        onConfirm = onDismiss
    )

    fun noConnectionDialog(onDismiss: () -> Unit = {}) = DialogConfig(
        type = DialogType.NO_CONNECTION,
        title = NO_CONNECTION_TITLE,
        message = "No se pudo establecer una conexión a internet. \nPor favor, verifique su conexión e intente nuevamente.",
        confirmText = "Entendido",
        onConfirm = onDismiss
    )

    fun alreadyRegisted(onDismiss: () -> Unit = {}) = DialogConfig(
        type = DialogType.NO_CONNECTION,
        title = NO_CONNECTION_TITLE,
        message = "El correo ya se encuentra registrado. \nPor favor, intente con otro correo",
        confirmText = "Entendido",
        onConfirm = onDismiss
    )

    fun userNoValid(onDismiss: () -> Unit = {}) = DialogConfig(
        type = DialogType.NO_CONNECTION,
        title = NO_CONNECTION_TITLE,
        message = "El correo no es válido. \nPor favor, intente con otro correo",
        confirmText = "Entendido",
        onConfirm = onDismiss
    )

    fun successRegistedDialog(onDismiss: () -> Unit = {}) = DialogConfig(
        type = DialogType.SUCCESS,
        title = "Registro exitoso",
        message = "El usuario se ha registrado exitosamente. \nPuede iniciar sesión con sus credenciales.",
        confirmText = "Entendido",
        onConfirm = onDismiss
    )

    fun timeoutDialog(onDismiss: () -> Unit = {}) = DialogConfig(
        type = DialogType.TIMEOUT,
        title = CONNECTION_FAILED,
        message = "No pudimos establecer una conexión estable. \nPor favor intente de nuevo más tarde.",
        confirmText = "Cerrar",
        onConfirm = onDismiss
    )

    // dialogo generico de error
    fun genericErrorDialog(
        message: String,
        onDismiss: () -> Unit = {}
    ) = DialogConfig(
        type = DialogType.ERROR,
        title = "Error",
        message = message,
        confirmText = "Cerrar",
        onConfirm = onDismiss
    )

    fun reportsNoDataAttendance(onDismiss: () -> Unit = {}) = DialogConfig(
        type = DialogType.INFO,
        title = "No hay datos",
        message = "No se encontraron registros de asistencia para generar el reporte.",
        confirmText = "Entendido",
        onConfirm = onDismiss
    )

    fun reportsNoDataParticipants(onDismiss: () -> Unit = {}) = DialogConfig(
        type = DialogType.INFO,
        title = "No hay datos",
        message = "No se encontraron registros de participantes para generar el reporte.",
        confirmText = "Entendido",
        onConfirm = onDismiss
    )

    fun reportsError(onDismiss: () -> Unit = {}) = DialogConfig(
        type = DialogType.ERROR,
        title = "Error",
        message = "Ocurrió un error al generar el reporte.",
        confirmText = "Entendido",
        onConfirm = onDismiss
    )

    fun reportsSuccess(onDismiss: () -> Unit = {}) = DialogConfig(
        type = DialogType.SUCCESS,
        title = "Éxito",
        message = "Reporte generado exitosamente.",
        confirmText = "Entendido",
        onConfirm = onDismiss
    )

    fun reportsSuccessWithPath(filePath: String, onDismiss: () -> Unit = {}, onOpenFile: () -> Unit = {}) = DialogConfig(
        type = DialogType.SUCCESS,
        title = "Reporte Generado",
        message = "El reporte se ha generado exitosamente.\n\nUbicación: ${getReadablePath(filePath)}",
        confirmText = "Abrir Archivo",
        onConfirm = onOpenFile,
        cancelText = "Cerrar",
        onCancel = onDismiss
    )

    fun reportsSuccessWithShare(fileName: String, onDismiss: () -> Unit = {}, onShareFile: () -> Unit = {}) = DialogConfig(
        type = DialogType.SUCCESS,
        title = "Reporte Generado",
        message = "El reporte '$fileName' se ha generado exitosamente.",
        confirmText = "Compartir",
        onConfirm = onShareFile,
        cancelText = "Cerrar",
        onCancel = onDismiss
    )

    private fun getReadablePath(filePath: String): String {
        return filePath.substringAfterLast("/Android/data/").let {
            if (it != filePath) "Documentos/actividades/${it.substringAfterLast("/")}"
            else filePath.substringAfterLast("/")
        }
    }

    fun privacyPolitics(
        onConfirm: () -> Unit,
        onCancel: () -> Unit = {}
    ) = DialogConfig(
        type = DialogType.INFO,
        title = INFO_DIALOG_TITLE,
        message = "La política de privacidad se abrirá en una nueva ventana de su navegador. ¿Desea continuar?",
        confirmText = "Abrir",
        cancelText = "Cancelar",
        onConfirm = onConfirm,
        onCancel = onCancel
    )
}
