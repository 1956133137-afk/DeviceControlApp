package com.example.devicecontrol

import android.Manifest
import android.content.pm.PackageManager
import android.hardware.usb.UsbDevice
import android.os.Bundle
import android.util.Log
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.devicecontrol.camera.DualCameraManager
import com.example.devicecontrol.cardreader.CardReaderManager
import com.example.devicecontrol.scanner.ScannerManager
import com.yannuo.library.interfaces.QrCodeListener

/**
 * 主活动类
 * 应用程序的入口点，负责初始化UI组件、管理各个功能模块并处理用户交互
 */
class MainActivity : AppCompatActivity() {
    companion object {
        // 相机权限请求码，用于标识相机权限请求的结果
        private const val CAMERA_PERMISSION_REQUEST_CODE = 100
        // USB权限请求码，用于标识USB权限请求的结果
        private const val USB_PERMISSION_REQUEST_CODE = 101
        // 日志标签，用于在Logcat中标识此Activity的日志
        private const val TAG = "MainActivity"
    }

    // 扫码功能相关UI组件
    private lateinit var btnStartScan: Button          // 开始扫码按钮，用于启动扫码功能
    private lateinit var btnStopScan: Button           // 停止扫码按钮，用于停止扫码功能
    private lateinit var tvScanResult: TextView        // 扫码结果显示文本框，用于显示扫码结果

    // 读卡功能相关UI组件
    private lateinit var btnStartReadCard: Button      // 开始读卡按钮，用于启动读卡功能
    private lateinit var btnStopReadCard: Button       // 停止读卡按钮，用于停止读卡功能
    private lateinit var tvCardResult: TextView        // 读卡结果显示文本框，用于显示读卡结果

    // 摄像头功能相关UI组件
    private lateinit var surfaceViewRGB: SurfaceView   // RGB摄像头预览视图，用于显示RGB摄像头画面
    private lateinit var surfaceViewIR: SurfaceView    // 红外摄像头预览视图，用于显示红外摄像头画面
    private lateinit var btnStartCamera: Button        // 开启摄像头按钮，用于启动摄像头预览
    private lateinit var btnStopCamera: Button         // 关闭摄像头按钮，用于停止摄像头预览

    // 功能管理器实例
    private lateinit var scannerManager: ScannerManager        // 扫码管理器，负责管理扫码设备
    private lateinit var cardReaderManager: CardReaderManager  // 读卡管理器，负责管理读卡设备
    private lateinit var dualCameraManager: DualCameraManager  // 双摄像头管理器，负责管理双摄像头设备

    // SurfaceHolder用于管理SurfaceView的生命周期
    private var rgbSurfaceHolder: SurfaceHolder? = null  // RGB摄像头SurfaceHolder，用于控制RGB摄像头预览
    private var irSurfaceHolder: SurfaceHolder? = null   // 红外摄像头SurfaceHolder，用于控制红外摄像头预览

    /**
     * Activity创建时调用的方法
     * 负责设置布局、初始化组件、检查权限等
     * @param savedInstanceState 保存的实例状态，用于恢复之前保存的Activity状态
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 调用父类的onCreate方法，确保Activity正确初始化
        setContentView(R.layout.activity_main)
        // 设置Activity的布局文件，将XML布局渲染到屏幕上

        // 初始化UI视图组件
        initViews()
        // 初始化功能管理器
        initManagers()
        // 检查并请求必要权限
        checkPermissions()
        // 设置按钮点击监听器
        setupListeners()
    }

    /**
     * 初始化UI视图组件
     * 通过findViewById获取布局中的所有控件引用
     */
    private fun initViews() {
        // 初始化扫码相关按钮和文本框
        btnStartScan = findViewById(R.id.btn_open)
        // 通过ID查找开始扫码按钮控件并赋值给btnStartScan变量
        btnStopScan = findViewById(R.id.btn_close)
        // 通过ID查找停止扫码按钮控件并赋值给btnStopScan变量
        tvScanResult = findViewById(R.id.tvScanResult)
        // 通过ID查找扫码结果显示文本框控件并赋值给tvScanResult变量
        
        // 初始化读卡相关按钮和文本框
        btnStartReadCard = findViewById(R.id.btnStartReadCard)
        // 通过ID查找开始读卡按钮控件并赋值给btnStartReadCard变量
        btnStopReadCard = findViewById(R.id.btnStopReadCard)
        // 通过ID查找停止读卡按钮控件并赋值给btnStopReadCard变量
        tvCardResult = findViewById(R.id.tvCardResult)
        // 通过ID查找读卡结果显示文本框控件并赋值给tvCardResult变量
        
        // 初始化摄像头相关SurfaceView和按钮
        surfaceViewRGB = findViewById(R.id.surfaceViewRGB)
        // 通过ID查找RGB摄像头预览视图控件并赋值给surfaceViewRGB变量
        surfaceViewIR = findViewById(R.id.surfaceViewIR)
        // 通过ID查找红外摄像头预览视图控件并赋值给surfaceViewIR变量
        btnStartCamera = findViewById(R.id.btnStartCamera)
        // 通过ID查找开启摄像头按钮控件并赋值给btnStartCamera变量
        btnStopCamera = findViewById(R.id.btnStopCamera)
        // 通过ID查找关闭摄像头按钮控件并赋值给btnStopCamera变量

        // 获取SurfaceView的SurfaceHolder用于后续摄像头预览
        rgbSurfaceHolder = surfaceViewRGB.holder
        // 获取RGB摄像头SurfaceView的SurfaceHolder对象
        irSurfaceHolder = surfaceViewIR.holder
        // 获取红外摄像头SurfaceView的SurfaceHolder对象
    }

    /**
     * 初始化功能管理器
     * 创建各个功能模块的管理器实例并进行初始化
     */
    private fun initManagers() {
        // 创建扫码管理器实例
        scannerManager = ScannerManager(this)
        // 创建ScannerManager对象，传入当前Activity上下文
        // 创建读卡管理器实例
        cardReaderManager = CardReaderManager(this)
        // 创建CardReaderManager对象，传入当前Activity上下文
        // 创建双摄像头管理器实例
        dualCameraManager = DualCameraManager(this)
        // 创建DualCameraManager对象，传入当前Activity上下文
        // 初始化摄像头设备
        dualCameraManager.initializeCameras()
        // 调用initializeCameras方法初始化摄像头设备
    }

    /**
     * 检查并请求必要权限
     * 在使用相机和存储功能前需要获取相应权限
     */
    private fun checkPermissions() {
        // 定义需要请求的权限列表
        val permissions = arrayOf(
            Manifest.permission.CAMERA,               // 相机权限，允许应用使用相机硬件
            Manifest.permission.WRITE_EXTERNAL_STORAGE // 存储写入权限，允许应用写入外部存储
        )

        // 存储未授权的权限列表
        val permissionsToRequest = mutableListOf<String>()
        // 创建一个可变字符串列表用于存储需要请求的权限
        for (permission in permissions) {
            // 遍历所有需要检查的权限
            // 检查每个权限是否已被授权
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                // 如果当前权限未被授权，则添加到请求列表中
                permissionsToRequest.add(permission)
                // 将未授权的权限添加到permissionsToRequest列表中
            }
        }

        // 如果有未授权的权限，则请求用户授权
        if (permissionsToRequest.isNotEmpty()) {
            // 检查是否有需要请求的权限
            ActivityCompat.requestPermissions(
                this,
                // 当前Activity上下文
                permissionsToRequest.toTypedArray(),
                // 需要请求的权限数组
                CAMERA_PERMISSION_REQUEST_CODE
                // 权限请求码，用于在回调中识别此次权限请求
            )
        }
    }

    /**
     * 设置按钮点击监听器
     * 为所有功能按钮设置相应的点击事件处理逻辑
     */
    private fun setupListeners() {
        // 开始扫码按钮点击事件
        btnStartScan.setOnClickListener {
            // 为开始扫码按钮设置点击监听器
            // 创建二维码扫描监听器
            val qrCodeListener = object : QrCodeListener {
                // 创建匿名内部类实现QrCodeListener接口
                override fun onQrCodeSuccess() {
                    // 当扫码设备连接成功时调用此方法
                    runOnUiThread {
                        // 在主线程中执行UI更新操作
                        Toast.makeText(this@MainActivity, "扫码设备连接成功", Toast.LENGTH_SHORT).show()
                        // 显示扫码设备连接成功的Toast提示
                        Log.d(TAG, "扫码设备连接成功")
                        // 记录扫码设备连接成功的调试日志
                    }
                }

                override fun onQrCodeFailure(errMsg: String) {
                    // 当扫码设备连接失败时调用此方法
                    runOnUiThread {
                        // 在主线程中执行UI更新操作
                        Toast.makeText(this@MainActivity, "扫码设备连接失败: $errMsg", Toast.LENGTH_SHORT).show()
                        // 显示扫码设备连接失败的Toast提示，并附带错误信息
                        Log.e(TAG, "扫码设备连接失败: $errMsg")
                        // 记录扫码设备连接失败的错误日志，并附带错误信息
                    }
                }

                override fun onQrCodeReceived(scanResult: String) {
                    // 当接收到扫码结果时调用此方法
                    runOnUiThread {
                        // 在主线程中执行UI更新操作
                        Log.d(TAG, "收到扫码结果回调: $scanResult")
                        // 记录收到扫码结果的调试日志
                        Log.i(TAG, "更新UI显示扫码结果: $scanResult")
                        // 记录更新UI显示扫码结果的信息日志
                        // 更新扫码结果显示文本框
                        tvScanResult.text = "扫码结果: $scanResult"
                        // 设置扫码结果显示文本框的内容为扫码结果
                    }
                }

                override fun onQrCodeException(excMsg: String) {
                    // 当扫码过程中出现异常时调用此方法
                    runOnUiThread {
                        // 在主线程中执行UI更新操作
                        Toast.makeText(this@MainActivity, "扫码异常: $excMsg", Toast.LENGTH_SHORT).show()
                        // 显示扫码异常的Toast提示，并附带异常信息
                        Log.e(TAG, "扫码异常: $excMsg")
                        // 记录扫码异常的错误日志，并附带异常信息
                    }
                }
            }
            
            // 启动扫码功能
            val success = scannerManager.open(this, qrCodeListener)
            // 调用scannerManager的open方法启动扫码功能，并传入当前Activity上下文和二维码监听器
            
            // 根据启动结果给出相应提示
            if (success) {
                // 如果启动成功
                Toast.makeText(this, "开始扫码", Toast.LENGTH_SHORT).show()
                // 显示开始扫码的Toast提示
                Log.d(TAG, "扫码功能启动成功")
                // 记录扫码功能启动成功的调试日志
                
                // 显示已连接的USB设备信息供调试使用
                val devices = scannerManager.getConnectedUsbDevices()
                // 获取已连接的USB设备列表
                Log.d(TAG, "发现 ${devices.size} 个USB设备:")
                // 记录发现的USB设备数量的调试日志
                devices.forEach { (name, device) ->
                    // 遍历所有已连接的USB设备
                    Log.d(TAG, "  设备名: $name, VID: ${device.vendorId}, PID: ${device.productId}")
                    // 记录每个USB设备的名称、厂商ID(VID)和产品ID(PID)的调试日志
                }
            } else {
                // 如果启动失败
                Toast.makeText(this, "启动扫码失败，请检查设备连接", Toast.LENGTH_SHORT).show()
                // 显示启动扫码失败的Toast提示
                Log.e(TAG, "扫码功能启动失败")
                // 记录扫码功能启动失败的错误日志
            }
        }

        // 停止扫码按钮点击事件
        btnStopScan.setOnClickListener {
            // 为停止扫码按钮设置点击监听器
            // 停止扫码功能
            scannerManager.close()
            // 调用scannerManager的close方法停止扫码功能
            // 显示提示信息
            Toast.makeText(this, "停止扫码", Toast.LENGTH_SHORT).show()
            // 显示停止扫码的Toast提示
            // 记录日志
            Log.d(TAG, "扫码功能已停止")
            // 记录扫码功能已停止的调试日志
        }

        // 开始读卡按钮点击事件
        btnStartReadCard.setOnClickListener {
            // 为开始读卡按钮设置点击监听器
            // 注意：这里需要根据实际设备修改串口路径和波特率
            val success = cardReaderManager.startReading("/dev/ttyS2", 9600) { result ->
                // 调用cardReaderManager的startReading方法启动读卡功能，指定串口路径和波特率，并设置结果回调
                // 读卡结果回调
                runOnUiThread {
                    // 在主线程中执行UI更新操作
                    // 更新读卡结果显示文本框
                    tvCardResult.text = "刷卡结果: $result"
                    // 设置读卡结果显示文本框的内容为读卡结果
                }
            }
            // 根据启动结果给出相应提示
            if (success) {
                // 如果启动成功
                Toast.makeText(this, "开始读卡", Toast.LENGTH_SHORT).show()
                // 显示开始读卡的Toast提示
            } else {
                // 如果启动失败
                Toast.makeText(this, "启动读卡失败，请检查设备连接", Toast.LENGTH_SHORT).show()
                // 显示启动读卡失败的Toast提示
            }
        }

        // 停止读卡按钮点击事件
        btnStopReadCard.setOnClickListener {
            // 为停止读卡按钮设置点击监听器
            // 停止读卡功能
            cardReaderManager.stopReading()
            // 调用cardReaderManager的stopReading方法停止读卡功能
            // 显示提示信息
            Toast.makeText(this, "停止读卡", Toast.LENGTH_SHORT).show()
            // 显示停止读卡的Toast提示
        }

        // 开启摄像头按钮点击事件
        btnStartCamera.setOnClickListener {
            // 为开启摄像头按钮设置点击监听器
            // 检查是否有双摄像头设备
            if (dualCameraManager.hasDualCameras()) {
                // 检查是否存在双摄像头设备
                // 确保SurfaceHolder不为空
                rgbSurfaceHolder?.let { rgbSurface ->
                    // 安全调用rgbSurfaceHolder，如果不为空则继续执行
                    irSurfaceHolder?.let { irSurface ->
                        // 安全调用irSurfaceHolder，如果不为空则继续执行
                        // 开始双摄像头预览
                        dualCameraManager.startPreview(rgbSurface.surface, irSurface.surface)
                        // 调用dualCameraManager的startPreview方法开始双摄像头预览，传入RGB和红外摄像头的Surface
                        // 显示提示信息
                        Toast.makeText(this, "开启双目摄像头", Toast.LENGTH_SHORT).show()
                        // 显示开启双目摄像头的Toast提示
                    }
                }
            } else {
                // 如果没有检测到双摄像头
                // 如果没有检测到双摄像头，显示提示信息
                Toast.makeText(this, "未检测到双目摄像头", Toast.LENGTH_SHORT).show()
                // 显示未检测到双目摄像头的Toast提示
            }
        }

        // 关闭摄像头按钮点击事件
        btnStopCamera.setOnClickListener {
            // 为关闭摄像头按钮设置点击监听器
            // 停止摄像头预览
            dualCameraManager.stopPreview()
            // 调用dualCameraManager的stopPreview方法停止摄像头预览
            // 显示提示信息
            Toast.makeText(this, "关闭摄像头", Toast.LENGTH_SHORT).show()
            // 显示关闭摄像头的Toast提示
        }
    }

    /**
     * Activity销毁时调用的方法
     * 负责释放各种资源，避免内存泄漏
     */
    override fun onDestroy() {
        super.onDestroy()
        // 调用父类的onDestroy方法
        // 停止扫码功能
        scannerManager.close()
        // 调用scannerManager的close方法停止扫码功能
        // 停止读卡功能
        cardReaderManager.stopReading()
        // 调用cardReaderManager的stopReading方法停止读卡功能
        // 释放摄像头资源
        dualCameraManager.release()
        // 调用dualCameraManager的release方法释放摄像头资源
        // 记录日志
        Log.d(TAG, "Activity销毁，释放资源")
        // 记录Activity销毁并释放资源的调试日志
    }

    /**
     * 权限请求结果回调方法
     * 处理用户对权限请求的响应
     * @param requestCode 权限请求码，用于标识是哪一次权限请求
     * @param permissions 请求的权限数组，包含所请求的所有权限
     * @param grantResults 权限授予结果数组，对应每个权限的授予结果
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        // 调用父类的onRequestPermissionsResult方法处理权限请求结果
        // 根据请求码处理不同的权限请求结果
        when (requestCode) {
            // 当请求码为相机权限请求码时
            CAMERA_PERMISSION_REQUEST_CODE -> {
                // 处理相机权限请求结果
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // 检查权限授予结果数组不为空且第一个权限被授予
                    // 权限获取成功
                    Toast.makeText(this, "权限获取成功", Toast.LENGTH_SHORT).show()
                    // 显示权限获取成功的Toast提示
                    Log.d(TAG, "相机权限获取成功")
                    // 记录相机权限获取成功的调试日志
                } else {
                    // 如果权限未被授予
                    // 权限获取失败
                    Toast.makeText(this, "权限获取失败，部分功能可能无法使用", Toast.LENGTH_SHORT).show()
                    // 显示权限获取失败的Toast提示
                    Log.w(TAG, "相机权限获取失败")
                    // 记录相机权限获取失败的警告日志
                }
            }
        }
    }
}