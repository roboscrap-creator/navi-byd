package com.navi.byd.byd

class BydVehicleController {
    fun handleAcCommand(cmd: String): String = when {
        cmd.contains("ligar") -> "Ar-condicionado BYD: comando LIGAR enfileirado."
        cmd.contains("desligar") -> "Ar-condicionado BYD: comando DESLIGAR enfileirado."
        else -> "Ar-condicionado BYD: ajuste de temperatura solicitado."
    }

    fun handleWindowCommand(cmd: String): String =
        if (cmd.contains("fechar")) "Vidros BYD: fechar acionado." else "Vidros BYD: abrir acionado."

    fun handleRadioCommand(cmd: String): String =
        "Rádio BYD: comando '$cmd' enviado."
}
