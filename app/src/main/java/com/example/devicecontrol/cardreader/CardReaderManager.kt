package com.example.devicecontrol.cardreader

import android.content.Context
import android.util.Log
import com.example.devicecontrol.serialport.SerialPort
import java.io.File
import java.io.IOException
import java.util.concurrent.Executors

/**
 * 卡片读取管理器类
 * 负责通过串口与卡片读取设备进行通信，读取卡片信息
 */
class CardReaderManager(private val context: Context) {
    // 串口对象，用于与硬件设备通信
    private var serialPort: SerialPort? = null
    // SerialPort对象，用于与卡片读取设备进行串口通信，可为空，默认为null
    
    // 标识是否正在读取卡片数据的状态变量
    private var isReading = false
    // 布尔值，标识是否正在读取卡片数据，初始值为false
    
    // 创建单线程执行器，用于在后台线程处理串口数据读取
    private val executor = Executors.newSingleThreadExecutor()
    // 创建单线程执行器，用于在后台线程中处理串口数据读取，避免阻塞主线程

    // 日志标签
    private val TAG = "CardReaderManager"
    // 字符串常量，用于在Logcat中标识此类的日志

    /**
     * 开始读取卡片数据
     * @param devicePath 串口设备路径，例如"/dev/ttyS1"，表示要连接的串口设备路径
     * @param baudRate 波特率，例如9600，表示串口通信的波特率
     * @param callback 回调函数，当读取到数据时被调用，参数为读取到的数据
     * @return Boolean 返回true表示启动成功，false表示启动失败
     */
    fun startReading(devicePath: String, baudRate: Int, callback: (String) -> Unit): Boolean {
        // 使用try-catch语句捕获可能发生的异常
        return try {
            // 初始化串口连接
            serialPort = SerialPort(File(devicePath), baudRate)
            // 创建SerialPort对象，传入设备路径文件对象和波特率，赋值给serialPort变量
            // 设置读取状态为true
            isReading = true
            // 将isReading标志设置为true，表示开始读取卡片数据

            // 在后台线程读取数据，避免阻塞主线程
            executor.execute {
                // 使用执行器在后台线程执行以下代码
                Log.d(TAG, "开始在后台线程监听读卡数据")
                // 记录开始在后台线程监听读卡数据的调试日志
                // 获取串口输入流
                val inputStream = serialPort?.getInputStream()
                // 获取串口输入流对象，用于从串口读取数据
                // 创建缓冲区用于存储读取到的数据
                val buffer = ByteArray(1024)
                // 创建大小为1024字节的字节数组作为缓冲区，用于存储读取到的数据

                // 循环读取数据直到停止读取
                while (isReading) {
                    // 当isReading为true时继续循环读取数据
                    try {
                        // 从输入流中读取数据
                        val bytesRead = inputStream?.read(buffer) ?: -1
                        // 从输入流中读取数据到缓冲区，返回读取的字节数，如果输入流为空则返回-1
                        if (bytesRead > 0) {
                            // 如果读取到数据(字节数大于0)
                            // 如果读取到数据，则处理数据
                            val data = buffer.copyOf(bytesRead)
                            // 复制缓冲区中实际读取到的数据到新的字节数组
                            // 将字节数组转换为十六进制字符串格式，便于显示和处理
                            val hexString = data.joinToString("") { "%02X".format(it) }
                            // 将字节数组转换为十六进制字符串格式，每个字节用两位十六进制数表示
                            // 通过回调函数返回读取到的数据
                            callback(hexString)
                            // 调用回调函数，将读取到的十六进制字符串数据传递给调用方
                        } else if (bytesRead == -1) {
                            // 如果流结束(返回-1)
                            // 流结束，退出循环
                            break
                            // 跳出while循环，停止读取数据
                        }
                    } catch (e: IOException) {
                        // 捕获IO异常
                        // 发生IO异常时记录日志并退出循环
                        Log.e(TAG, "读取卡片数据时发生IO异常", e)
                        // 记录读取卡片数据时发生IO异常的错误日志，并附带异常堆栈信息
                        break
                        // 跳出while循环，停止读取数据
                    }
                }
            }
            // 返回启动成功
            true
            // 返回true表示启动读卡功能成功
        } catch (e: IOException) {
            // 捕获IO异常
            // 发生IO异常时记录日志并返回启动失败
            Log.e(TAG, "启动读卡功能失败", e)
            // 记录启动读卡功能失败的错误日志，并附带异常堆栈信息
            false
            // 返回false表示启动读卡功能失败
        }
    }

    /**
     * 停止读取卡片数据
     * 关闭串口连接并清理相关资源
     */
    fun stopReading() {
        // 设置读取状态为false，使读取循环退出
        isReading = false
        // 将isReading标志设置为false，使后台读取数据的while循环退出
        // 关闭串口连接
        serialPort?.close()
        // 安全调用serialPort的close方法关闭串口连接
        // 清空串口对象引用
        serialPort = null
        // 将serialPort引用设置为null，释放对象引用
    }
//
//
}