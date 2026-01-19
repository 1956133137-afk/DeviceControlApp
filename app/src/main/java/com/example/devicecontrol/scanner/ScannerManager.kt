package com.example.devicecontrol.scanner

import android.content.Context
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.util.Log
import com.yannuo.library.interfaces.QrCodeListener
import com.yannuo.library.qrCodeHelper.QrCodeHelper

/**
 * 扫码管理器类
 * 负责通过USB与扫码设备进行通信，读取条码或二维码信息
 */
class ScannerManager(private val context: Context) {
    // 日志标签
    private val TAG = "ScannerManager"
    // 字符串常量，用于在Logcat中标识此类的日志
    
    // USB管理器对象，用于与USB扫码设备通信
    private var usbManager: UsbManager? = null
    // UsbManager对象，用于管理USB设备，可为空，默认为null
    
    // USB设备对象
    private var usbDevice: UsbDevice? = null
    // UsbDevice对象，表示连接的USB扫码设备，可为空，默认为null
    
    // 标识是否正在进行扫描的状态变量
    private var isScanning = false
    // 布尔值，标识是否正在进行扫描，初始值为false
    
    // 二维码扫描监听器
    private var qrCodeListener: QrCodeListener? = null
    // QrCodeListener对象，用于监听二维码扫描结果，可为空，默认为null

    /**
     * 开始扫描功能
     * @param context 上下文，表示当前应用程序上下文
     * @param listener 二维码扫描结果回调监听器，用于接收扫描结果
     * @return Boolean 返回true表示启动成功，false表示启动失败
     */
    fun open(context: Context, listener: QrCodeListener): Boolean {
        Log.d(TAG, "尝试启动扫码功能")
        // 记录尝试启动扫码功能的调试日志
        // 使用try-catch语句捕获可能发生的异常
        return try {
            // 初始化二维码扫描监听器
            this.qrCodeListener = listener
            // 将传入的监听器赋值给qrCodeListener变量
            
            // 使用Yannuo库打开二维码扫描设备
            QrCodeHelper.getInstance().open(context, listener)
            // 获取QrCodeHelper单例实例并调用open方法打开二维码扫描设备
            
            // 设置扫描状态为true
            isScanning = true
            // 将isScanning标志设置为true，表示开始扫描
            Log.i(TAG, "USB扫码设备准备就绪")
            // 记录USB扫码设备准备就绪的信息日志
            
            true
            // 返回true表示启动扫描功能成功
        } catch (e: Exception) {
            // 捕获所有异常
            // 发生异常时记录错误日志并返回启动失败
            Log.e(TAG, "启动扫描功能失败", e)
            // 记录启动扫描功能失败的错误日志，并附带异常堆栈信息
            qrCodeListener?.onQrCodeFailure("启动扫描功能失败: ${e.message}")
            // 安全调用qrCodeListener的onQrCodeFailure方法，通知调用方启动扫描功能失败
            false
            // 返回false表示启动扫描功能失败
        }
    }

    /**
     * 停止扫描功能
     * 关闭USB连接并清理相关资源
     */
    fun close() {
        Log.d(TAG, "停止扫描功能")
        // 记录停止扫描功能的调试日志
        // 设置扫描状态为false
        isScanning = false
        // 将isScanning标志设置为false，表示停止扫描
        
        try {
            // 使用try-catch语句捕获可能发生的异常
            // 关闭二维码扫描设备
            QrCodeHelper.getInstance().close()
            // 获取QrCodeHelper单例实例并调用close方法关闭二维码扫描设备
        } catch (e: Exception) {
            // 捕获所有异常
            Log.e(TAG, "关闭扫描设备时出错", e)
            // 记录关闭扫描设备时出错的错误日志，并附带异常堆栈信息
        }
        
        // 清空引用
        qrCodeListener = null
        // 将qrCodeListener引用设置为null，释放对象引用
        usbDevice = null
        // 将usbDevice引用设置为null，释放对象引用
        usbManager = null
        // 将usbManager引用设置为null，释放对象引用
        Log.d(TAG, "扫描功能已停止")
        // 记录扫描功能已停止的调试日志
    }
    
    /**
     * 检查是否正在扫描
     * @return Boolean 是否正在扫描，true表示正在扫描，false表示未在扫描
     */
    fun isScanning(): Boolean {
        // 返回isScanning标志的值
        return isScanning
        // 返回是否正在扫描的状态
    }
    
    /**
     * 获取系统中连接的USB设备列表
     * @return Map<String, UsbDevice> 设备名到设备对象的映射，包含所有连接的USB设备
     */
    fun getConnectedUsbDevices(): Map<String, UsbDevice> {
        // 获取系统USB服务并转换为UsbManager类型
        val manager = context.getSystemService(Context.USB_SERVICE) as UsbManager
        // 通过上下文获取USB服务并强制转换为UsbManager类型
        // 返回USB设备列表
        return manager.deviceList
        // 返回UsbManager中的设备列表映射
    }
}