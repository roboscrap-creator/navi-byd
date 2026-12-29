package com.navi.byd.byd

import android.content.Context
import android.util.Log
import java.lang.reflect.Method

class BydReflectionController(private val context: Context) {
    companion object {
        private const val TAG = "NaviBYD_Reflection"
        private const val CLS_AC = "android.hardware.bydauto.ac.BYDAutoAcDevice"
        private const val CLS_BODYWORK = "android.hardware.bydauto.bodywork.BYDAutoBodyworkDevice"
        private const val CLS_SETTING = "android.hardware.bydauto.setting.BYDAutoSettingDevice"
        private const val CLS_AUDIO = "android.hardware.bydauto.audio.BYDAutoAudioDevice"
        private const val CLS_LIGHT = "android.hardware.bydauto.light.BYDAutoLightDevice"
        private const val CLS_TYRE = "android.hardware.bydauto.tyre.BYDAutoTyreDevice"
        private const val CLS_ENERGY = "android.hardware.bydauto.energy.BYDAutoEnergyDevice"
        private const val CLS_RADIO = "android.hardware.bydauto.radio.BYDAutoRadioDevice"
        private const val CLS_PM25 = "android.hardware.bydauto.pm2p5.BYDAutoPM2p5Device"
    }

    private fun getInstance(className: String): Any? = try {
        val clazz = Class.forName(className)
        val m: Method = clazz.getMethod("getInstance", Context::class.java)
        m.invoke(null, context.applicationContext)
    } catch (e: Exception) {
        Log.w(TAG, "Classe $className indisponível: ${e.message}")
        null
    }

    private fun invoke(className: String, methodName: String, types: Array<Class<*>>, args: Array<Any>): Any? = try {
        val inst = getInstance(className) ?: return null
        val m = inst.javaClass.getMethod(methodName, *types)
        m.invoke(inst, *args)
    } catch (e: Exception) {
        Log.w(TAG, "Falha em $className.$methodName: ${e.message}")
        null
    }

    fun setAcPower(on: Boolean): Boolean =
        invoke(CLS_AC, "setAcStartState", arrayOf(Int::class.javaPrimitiveType!!), arrayOf(if (on) 1 else 0)) != null

    fun setAcTemp(tempCelsius: Int): Boolean =
        invoke(CLS_AC, "setAcTemperature", arrayOf(Int::class.javaPrimitiveType!!, Int::class.javaPrimitiveType!!), arrayOf(0, tempCelsius)) != null

    fun togglePadRotation(): Boolean =
        invoke(CLS_SETTING, "setPadRotation", arrayOf(Int::class.javaPrimitiveType!!), arrayOf(1)) != null ||
            AdbShellHelper.exec("service call byd_setting 1 i32 1").first

    fun openTrunk(): Boolean =
        invoke(CLS_SETTING, "setTrunkState", arrayOf(Int::class.javaPrimitiveType!!), arrayOf(1)) != null

    fun setSunroof(open: Boolean): Boolean =
        invoke(CLS_BODYWORK, "setSunroofState", arrayOf(Int::class.javaPrimitiveType!!), arrayOf(if (open) 1 else 2)) != null

    fun setAmbientLightColor(colorIndex: Int): Boolean =
        invoke(CLS_LIGHT, "setIALColor", arrayOf(Int::class.javaPrimitiveType!!), arrayOf(colorIndex)) != null

    fun getTyreInfo(): String {
        val res = invoke(CLS_TYRE, "getTyrePressureValue", arrayOf(Int::class.javaPrimitiveType!!), arrayOf(1))
        return if (res != null) "Pressão do pneu dianteiro esquerdo: $res" else "Sensor de pneus indisponível."
    }

    fun getEnergyInfo(): String {
        val res = invoke(CLS_ENERGY, "getPowerBatteryPercent", emptyArray(), emptyArray())
        return if (res != null) "Nível da bateria: $res%" else "Leitura de bateria indisponível."
    }

    fun getPm25Info(): String {
        val res = invoke(CLS_PM25, "getPM2p5Value", arrayOf(Int::class.javaPrimitiveType!!), arrayOf(0))
        return if (res != null) "Qualidade do ar (PM2.5): $res" else "Sensor PM2.5 indisponível."
    }

    fun openAutoVision(): Boolean =
        AdbShellHelper.exec("am start -n com.byd.autovision/.MainActivity").first ||
            AdbShellHelper.exec("input keyevent 264").first

    fun closeAutoVision(): Boolean = AdbShellHelper.exec("input keyevent 4").first

    fun openOnCluster(packageName: String): Boolean =
        AdbShellHelper.exec("am start --display 1 -a android.intent.action.MAIN -c android.intent.category.LAUNCHER $packageName").first

    fun openOnPassengerScreen(packageName: String): Boolean =
        AdbShellHelper.exec("am start --display 2 -a android.intent.action.MAIN -c android.intent.category.LAUNCHER $packageName").first
}
