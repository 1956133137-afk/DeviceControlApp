package com.example.devicecontrol.camera

import android.content.Context
import android.hardware.camera2.*
import android.os.Handler
import android.os.HandlerThread
import android.view.Surface

/**
 * 双摄像头管理器类
 * 负责管理RGB摄像头和红外(IR)摄像头，实现双目摄像头预览功能
 */
@Suppress("DEPRECATION")
// 抑制弃用警告，因为使用了HandlerThread类
class DualCameraManager(private val context: Context) {
    // 摄像头管理器，用于访问设备上的摄像头
    private var cameraManager: CameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    // CameraManager对象，用于管理摄像头设备，通过系统服务获取CameraManager实例
    
    // RGB摄像头ID
    private var rgbCameraId: String? = null
    // 字符串，表示RGB摄像头的ID，可为空，默认为null
    
    // 红外摄像头ID
    private var irCameraId: String? = null
    // 字符串，表示红外摄像头的ID，可为空，默认为null
    
    // RGB摄像头设备对象
    private var rgbCameraDevice: CameraDevice? = null
    // CameraDevice对象，表示RGB摄像头设备，可为空，默认为null
    
    // 红外摄像头设备对象
    private var irCameraDevice: CameraDevice? = null
    // CameraDevice对象，表示红外摄像头设备，可为空，默认为null
    
    // RGB摄像头捕获会话
    private var rgbCaptureSession: CameraCaptureSession? = null
    // CameraCaptureSession对象，表示RGB摄像头捕获会话，可为空，默认为null
    
    // 红外摄像头捕获会话
    private var irCaptureSession: CameraCaptureSession? = null
    // CameraCaptureSession对象，表示红外摄像头捕获会话，可为空，默认为null

    // 后台处理线程和处理器，用于处理摄像头相关的耗时操作
    private var backgroundHandler: Handler
    // Handler对象，用于处理后台线程中的消息
    private var backgroundThread: HandlerThread = HandlerThread("CameraBackground")
    // HandlerThread对象，用于创建后台线程处理摄像头相关的耗时操作

    // 初始化块，在对象创建时执行
    init {
        // 启动后台线程
        backgroundThread.start()
        // 启动HandlerThread后台线程
        // 创建后台线程的消息处理器
        backgroundHandler = Handler(backgroundThread.looper)
        // 使用后台线程的Looper创建Handler对象，用于处理发送到后台线程的消息
    }

    /**
     * 初始化摄像头
     * 查找并识别设备上的RGB摄像头和红外摄像头
     */
    fun initializeCameras() {
        // 使用try-catch语句捕获可能发生的CameraAccessException异常
        try {
            // 获取设备上所有摄像头的ID列表
            val cameraIds = cameraManager.cameraIdList
            // 通过CameraManager获取设备上所有可用摄像头的ID列表
            // 确保至少有两个摄像头
            if (cameraIds.size >= 2) {
                // 如果摄像头数量大于等于2
                // 查找RGB和IR摄像头
                for (cameraId in cameraIds) {
                    // 遍历所有摄像头ID
                    // 获取摄像头特征信息
                    val characteristics = cameraManager.getCameraCharacteristics(cameraId)
                    // 通过CameraManager获取指定摄像头ID的特征信息
                    // 获取摄像头朝向
                    val facing = characteristics.get(CameraCharacteristics.LENS_FACING)
                    // 从摄像头特征信息中获取镜头朝向

                    // 通常后置摄像头是RGB摄像头，其他可能是红外摄像头
                    if (rgbCameraId == null && facing == CameraCharacteristics.LENS_FACING_BACK) {
                        // 如果RGB摄像头ID为空且当前摄像头是后置摄像头
                        rgbCameraId = cameraId
                        // 将当前摄像头ID赋值给RGB摄像头ID
                    } else if (irCameraId == null) {
                        // 如果红外摄像头ID为空
                        irCameraId = cameraId
                        // 将当前摄像头ID赋值给红外摄像头ID
                    }
                }

                // 如果没有找到明确的后置摄像头，则使用前两个摄像头
                if (rgbCameraId == null || irCameraId == null) {
                    // 如果RGB摄像头ID为空或者红外摄像头ID为空
                    rgbCameraId = cameraIds[0]
                    // 将第一个摄像头ID赋值给RGB摄像头ID
                    if (cameraIds.size > 1) {
                        // 如果摄像头数量大于1
                        irCameraId = cameraIds[1]
                        // 将第二个摄像头ID赋值给红外摄像头ID
                    }
                }
            }
        } catch (e: CameraAccessException) {
            // 捕获摄像头访问异常
            // 捕获摄像头访问异常并打印错误信息
            e.printStackTrace()
            // 打印异常堆栈信息
        }
    }

    /**
     * 开始摄像头预览
     * @param rgbSurface RGB摄像头预览显示表面，用于显示RGB摄像头画面的Surface
     * @param irSurface 红外摄像头预览显示表面，用于显示红外摄像头画面的Surface
     */
    fun startPreview(rgbSurface: Surface, irSurface: Surface) {
        // 打开RGB摄像头
        rgbCameraId?.let { rgbId ->
            // 安全调用rgbCameraId，如果不为空则继续执行
            try {
                cameraManager.openCamera(rgbId, object : CameraDevice.StateCallback() {
                    // 通过CameraManager打开指定ID的摄像头，并传入状态回调
                    // 摄像头打开成功回调
                    override fun onOpened(camera: CameraDevice) {
                        // 当摄像头成功打开时调用此方法
                        rgbCameraDevice = camera
                        // 将打开的摄像头设备赋值给rgbCameraDevice变量
                        // 创建RGB摄像头捕获会话
                        createCaptureSession(camera, rgbSurface, true)
                        // 调用createCaptureSession方法创建RGB摄像头捕获会话
                    }

                    // 摄像头断开连接回调
                    override fun onDisconnected(camera: CameraDevice) {
                        // 当摄像头断开连接时调用此方法
                        camera.close()
                        // 关闭摄像头设备
                        rgbCameraDevice = null
                        // 将rgbCameraDevice引用设置为null
                    }

                    // 摄像头发生错误回调
                    override fun onError(camera: CameraDevice, error: Int) {
                        // 当摄像头发生错误时调用此方法
                        camera.close()
                        // 关闭摄像头设备
                        rgbCameraDevice = null
                        // 将rgbCameraDevice引用设置为null
                    }
                }, backgroundHandler)
                // 传入后台Handler处理回调
            } catch (e: SecurityException) {
                // 捕获安全异常
                // 捕获安全异常并打印错误信息
                e.printStackTrace()
                // 打印异常堆栈信息
            }
        }

        // 打开红外摄像头
        irCameraId?.let { irId ->
            // 安全调用irCameraId，如果不为空则继续执行
            try {
                cameraManager.openCamera(irId, object : CameraDevice.StateCallback() {
                    // 通过CameraManager打开指定ID的摄像头，并传入状态回调
                    // 摄像头打开成功回调
                    override fun onOpened(camera: CameraDevice) {
                        // 当摄像头成功打开时调用此方法
                        irCameraDevice = camera
                        // 将打开的摄像头设备赋值给irCameraDevice变量
                        // 创建红外摄像头捕获会话
                        createCaptureSession(camera, irSurface, false)
                        // 调用createCaptureSession方法创建红外摄像头捕获会话
                    }

                    // 摄像头断开连接回调
                    override fun onDisconnected(camera: CameraDevice) {
                        // 当摄像头断开连接时调用此方法
                        camera.close()
                        // 关闭摄像头设备
                        irCameraDevice = null
                        // 将irCameraDevice引用设置为null
                    }

                    // 摄像头发生错误回调
                    override fun onError(camera: CameraDevice, error: Int) {
                        // 当摄像头发生错误时调用此方法
                        camera.close()
                        // 关闭摄像头设备
                        irCameraDevice = null
                        // 将irCameraDevice引用设置为null
                    }
                }, backgroundHandler)
                // 传入后台Handler处理回调
            } catch (e: SecurityException) {
                // 捕获安全异常
                // 捕获安全异常并打印错误信息
                e.printStackTrace()
                // 打印异常堆栈信息
            }
        }
    }

    /**
     * 创建摄像头捕获会话
     * @param cameraDevice 摄像头设备对象，表示要创建捕获会话的摄像头设备
     * @param surface 显示表面，用于显示摄像头画面的Surface
     * @param isRgb 标识是否为RGB摄像头，true表示RGB摄像头，false表示红外摄像头
     */
    private fun createCaptureSession(
        cameraDevice: CameraDevice,
        // CameraDevice对象，表示要创建捕获会话的摄像头设备
        surface: Surface,
        // Surface对象，用于显示摄像头画面
        isRgb: Boolean
        // 布尔值，标识是否为RGB摄像头
    ) {
        // 使用try-catch语句捕获可能发生的CameraAccessException异常
        try {
            // 创建显示表面列表
            val surfaces = listOf(surface)
            // 创建包含指定Surface的列表
            // 创建捕获会话
            cameraDevice.createCaptureSession(surfaces, object : CameraCaptureSession.StateCallback() {
                // 调用CameraDevice的createCaptureSession方法创建捕获会话，并传入状态回调
                // 会话配置完成回调
                override fun onConfigured(session: CameraCaptureSession) {
                    // 当会话配置完成时调用此方法
                    // 根据摄像头类型保存捕获会话
                    if (isRgb) {
                        // 如果是RGB摄像头
                        rgbCaptureSession = session
                        // 将捕获会话赋值给rgbCaptureSession变量
                    } else {
                        // 如果是红外摄像头
                        irCaptureSession = session
                        // 将捕获会话赋值给irCaptureSession变量
                    }

                    try {
                        // 使用try-catch语句捕获可能发生的CameraAccessException异常
                        // 创建预览请求
                        val captureBuilder = cameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW)
                        // 创建预览请求构建器
                        // 设置目标显示表面
                        captureBuilder.addTarget(surface)
                        // 为预览请求添加目标Surface
                        // 设置重复捕获请求，实现连续预览
                        session.setRepeatingRequest(captureBuilder.build(), null, backgroundHandler)
                        // 设置重复捕获请求，实现连续预览
                    } catch (e: CameraAccessException) {
                        // 捕获摄像头访问异常
                        // 捕获摄像头访问异常并打印错误信息
                        e.printStackTrace()
                        // 打印异常堆栈信息
                    }
                }

                // 会话配置失败回调
                override fun onConfigureFailed(session: CameraCaptureSession) {
                    // 当会话配置失败时调用此方法
                    // 配置失败处理
                }
                // 空实现，配置失败时不做处理
            }, backgroundHandler)
            // 传入后台Handler处理回调
        } catch (e: CameraAccessException) {
            // 捕获摄像头访问异常
            // 捕获摄像头访问异常并打印错误信息
            e.printStackTrace()
            // 打印异常堆栈信息
        }
    }

    /**
     * 停止摄像头预览
     * 关闭所有摄像头捕获会话和设备连接
     */
    fun stopPreview() {
        // 关闭RGB摄像头捕获会话
        rgbCaptureSession?.close()
        // 安全调用rgbCaptureSession的close方法关闭RGB摄像头捕获会话
        rgbCaptureSession = null
        // 将rgbCaptureSession引用设置为null
        
        // 关闭红外摄像头捕获会话
        irCaptureSession?.close()
        // 安全调用irCaptureSession的close方法关闭红外摄像头捕获会话
        irCaptureSession = null
        // 将irCaptureSession引用设置为null

        // 关闭RGB摄像头设备
        rgbCameraDevice?.close()
        // 安全调用rgbCameraDevice的close方法关闭RGB摄像头设备
        rgbCameraDevice = null
        // 将rgbCameraDevice引用设置为null
        
        // 关闭红外摄像头设备
        irCameraDevice?.close()
        // 安全调用irCameraDevice的close方法关闭红外摄像头设备
        irCameraDevice = null
        // 将irCameraDevice引用设置为null
    }

    /**
     * 释放资源
     * 停止预览并释放后台线程资源
     */
    fun release() {
        // 停止预览
        stopPreview()
        // 调用stopPreview方法停止摄像头预览
        // 优雅地退出后台线程
        backgroundThread.quitSafely()
        // 安全地退出后台线程
        try {
            // 使用try-catch语句捕获可能发生的InterruptedException异常
            // 等待线程完全终止
            backgroundThread.join()
            // 等待后台线程完全终止
        } catch (e: InterruptedException) {
            // 捕获中断异常
            // 捕获中断异常并打印错误信息
            e.printStackTrace()
            // 打印异常堆栈信息
        }
    }

    /**
     * 检查是否有双摄像头
     * @return Boolean 如果同时存在RGB和红外摄像头则返回true，否则返回false
     */
    fun hasDualCameras(): Boolean {
        // 返回RGB和红外摄像头ID都不为空的结果
        return rgbCameraId != null && irCameraId != null
        // 检查RGB摄像头ID和红外摄像头ID是否都不为空
    }
}