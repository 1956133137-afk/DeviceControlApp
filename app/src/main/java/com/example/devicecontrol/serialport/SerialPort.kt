package com.example.devicecontrol.serialport

import java.io.*

/**
 * 串口通信类
 * 提供Android平台上的串口通信功能，通过JNI调用底层C代码实现
 */
class SerialPort
/**
 * 构造函数
 * @param device 串口设备文件，表示要打开的串口设备文件对象
 * @param baudrate 波特率，表示串口通信的波特率值
 * @param dataBits 数据位 (5, 6, 7, 8)，表示串口通信的数据位数，默认为8
 * @param parity 奇偶校验 (0: 无校验, 1: 奇校验, 2: 偶校验)，表示串口通信的奇偶校验方式，默认为0(无校验)
 * @param stopBits 停止位 (1, 2)，表示串口通信的停止位数，默认为1
 * @param flags 标志位，表示打开串口设备时使用的标志位，默认为0
 */
//定义串口设备文件路径、波特率、数据位(默认8)、校验位(默认0)、停止位(默认1)等通信参数
//伴生对象中通过System.loadLibrary("serial_port")加载名为"serial_port"的本地库，用于实现底层串口通信功能
constructor(
    private val device: File? = null,
    // 串口设备文件对象，可为空，默认为null
    private val baudrate: Int = 9600,
    // 波特率，默认为9600
    private val dataBits: Int = 8,
    // 数据位，默认为8
    private val parity: Int = 0,
    // 奇偶校验位，默认为0(无校验)
    private val stopBits: Int = 1,
    // 停止位，默认为1
    private val flags: Int = 0
    // 标志位，默认为0
) {
    companion object{
        // 加载本地库，实现底层串口通信功能
        init {
            // 在类初始化时加载名为"serial_port"的本地库
            System.loadLibrary("serial_port")
            // 加载本地库，该库包含了串口通信的底层实现
        }
    }

    // 文件描述符，用于标识打开的串口设备
    private var mFd: FileDescriptor? = null
    // 文件描述符对象，用于表示打开的串口设备，可为空，默认为null
    
    // 文件输入流，用于从串口读取数据
    private var mFileInputStream: FileInputStream? = null
    // 文件输入流对象，用于从串口读取数据，可为空，默认为null
    
    // 文件输出流，用于向串口写入数据
    private var mFileOutputStream: FileOutputStream? = null
    // 文件输出流对象，用于向串口写入数据，可为空，默认为null

    // 初始化块，在对象创建时执行
    init {
        // 检查设备文件是否存在
        if (device == null || !device.exists()) {
            // 如果设备文件为空或者设备文件不存在
            throw IOException("Serial port ${device?.absolutePath} does not exist")
            // 抛出IOException异常，提示串口设备不存在
        }

        // 打开串口设备
        mFd = open(device.absolutePath, baudrate, dataBits, parity, stopBits, flags)
            // 调用open方法打开串口设备，传入设备绝对路径、波特率、数据位、奇偶校验位、停止位和标志位
            ?: throw IOException("Failed to open serial port ${device.absolutePath}")
            // 如果打开失败(返回null)，抛出IOException异常，提示打开串口设备失败

        // 创建输入输出流
        mFileInputStream = FileInputStream(mFd)
        // 使用文件描述符创建文件输入流，用于从串口读取数据
        mFileOutputStream = FileOutputStream(mFd)
        // 使用文件描述符创建文件输出流，用于向串口写入数据
    }
    
    /**
     * 获取输入流
     * @return InputStream? 返回用于从串口读取数据的输入流，如果未初始化则返回null
     */
    fun getInputStream(): InputStream? = mFileInputStream
    // 返回文件输入流对象，用于从串口读取数据

    /**
     * 获取输出流
     * @return OutputStream? 返回用于向串口写入数据的输出流，如果未初始化则返回null
     */
    fun getOutputStream(): OutputStream? = mFileOutputStream
    // 返回文件输出流对象，用于向串口写入数据

    /**
     * 打开串口设备的本地方法
     * @param absolutePath 串口设备文件绝对路径，表示要打开的串口设备文件的绝对路径
     * @param baudrate 波特率，表示串口通信的波特率值
     * @param dataBits 数据位，表示串口通信的数据位数
     * @param parity 奇偶校验，表示串口通信的奇偶校验方式
     * @param stopBits 停止位，表示串口通信的停止位数
     * @param flags 标志位，表示打开串口设备时使用的标志位
     * @return FileDescriptor? 返回文件描述符，如果打开失败则返回null
     */
    private external fun open(
        absolutePath: String,
        // 串口设备文件的绝对路径字符串
        baudrate: Int,
        // 波特率整数值
        dataBits: Int,
        // 数据位整数值
        parity: Int,
        // 奇偶校验位整数值
        stopBits: Int,
        // 停止位整数值
        flags: Int
        // 标志位整数值
    ): FileDescriptor?
    // 声明一个native方法，用于调用底层C代码打开串口设备

    /**
     * 关闭串口设备的本地方法
     */
    external fun close()
    // 声明一个native方法，用于调用底层C代码关闭串口设备
}