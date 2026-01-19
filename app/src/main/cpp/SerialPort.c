/*
 * Copyright 2009-2011 Cedric Priscal
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

// 包含所需的头文件
#include <termios.h>    // 终端I/O接口定义
#include <unistd.h>     // Unix标准函数定义
#include <sys/types.h>  // 数据类型定义
#include <sys/stat.h>   // 文件状态定义
#include <fcntl.h>      // 文件控制选项
#include <string.h>     // 字符串处理函数
#include <jni.h>        // Java Native Interface头文件

// 包含项目相关的头文件
#include "SerialPort.h" // 串口相关定义

#include "android/log.h" // Android日志系统

// 定义日志标签和宏
static const char *TAG = "serial_port";
// 定义日志标签为"serial_port"
#define LOGI(fmt, args...) __android_log_print(ANDROID_LOG_INFO,  TAG, fmt, ##args)
// 定义信息级别日志宏
#define LOGD(fmt, args...) __android_log_print(ANDROID_LOG_DEBUG, TAG, fmt, ##args)
// 定义调试级别日志宏
#define LOGE(fmt, args...) __android_log_print(ANDROID_LOG_ERROR, TAG, fmt, ##args)
// 定义错误级别日志宏

// 根据波特率值获取对应的speed_t值
static speed_t getBaudrate(jint baudrate) {
    // 使用switch语句匹配不同的波特率值
    switch (baudrate) {
        // 匹配波特率为0的情况
        case 0:
            return B0;
            // 返回B0常量
        // 匹配波特率为50的情况
        case 50:
            return B50;
            // 返回B50常量
        // 匹配波特率为75的情况
        case 75:
            return B75;
            // 返回B75常量
        // 匹配波特率为110的情况
        case 110:
            return B110;
            // 返回B110常量
        // 匹配波特率为134的情况
        case 134:
            return B134;
            // 返回B134常量
        // 匹配波特率为150的情况
        case 150:
            return B150;
            // 返回B150常量
        // 匹配波特率为200的情况
        case 200:
            return B200;
            // 返回B200常量
        // 匹配波特率为300的情况
        case 300:
            return B300;
            // 返回B300常量
        // 匹配波特率为600的情况
        case 600:
            return B600;
            // 返回B600常量
        // 匹配波特率为1200的情况
        case 1200:
            return B1200;
            // 返回B1200常量
        // 匹配波特率为1800的情况
        case 1800:
            return B1800;
            // 返回B1800常量
        // 匹配波特率为2400的情况
        case 2400:
            return B2400;
            // 返回B2400常量
        // 匹配波特率为4800的情况
        case 4800:
            return B4800;
            // 返回B4800常量
        // 匹配波特率为9600的情况
        case 9600:
            return B9600;
            // 返回B9600常量
        // 匹配波特率为19200的情况
        case 19200:
            return B19200;
            // 返回B19200常量
        // 匹配波特率为38400的情况
        case 38400:
            return B38400;
            // 返回B38400常量
        // 匹配波特率为57600的情况
        case 57600:
            return B57600;
            // 返回B57600常量
        // 匹配波特率为115200的情况
        case 115200:
            return B115200;
            // 返回B115200常量
        // 匹配波特率为230400的情况
        case 230400:
            return B230400;
            // 返回B230400常量
        // 匹配波特率为460800的情况
        case 460800:
            return B460800;
            // 返回B460800常量
        // 匹配波特率为500000的情况
        case 500000:
            return B500000;
            // 返回B500000常量
        // 匹配波特率为576000的情况
        case 576000:
            return B576000;
            // 返回B576000常量
        // 匹配波特率为921600的情况
        case 921600:
            return B921600;
            // 返回B921600常量
        // 匹配波特率为1000000的情况
        case 1000000:
            return B1000000;
            // 返回B1000000常量
        // 匹配波特率为1152000的情况
        case 1152000:
            return B1152000;
            // 返回B1152000常量
        // 匹配波特率为1500000的情况
        case 1500000:
            return B1500000;
            // 返回B1500000常量
        // 匹配波特率为2000000的情况
        case 2000000:
            return B2000000;
            // 返回B2000000常量
        // 匹配波特率为2500000的情况
        case 2500000:
            return B2500000;
            // 返回B2500000常量
        // 匹配波特率为3000000的情况
        case 3000000:
            return B3000000;
            // 返回B3000000常量
        // 匹配波特率为3500000的情况
        case 3500000:
            return B3500000;
            // 返回B3500000常量
        // 匹配波特率为4000000的情况
        case 4000000:
            return B4000000;
            // 返回B4000000常量
        // 默认情况
        default:
            return -1;
            // 返回-1表示无效波特率
    }
}

/*
 * Class:     android_serialport_SerialPort
 * Method:    open
 * Signature: (Ljava/lang/String;II)Ljava/io/FileDescriptor;
 */
// JNI函数实现，用于打开串口设备
JNIEXPORT jobject JNICALL Java_com_example_devicecontrol_serialport_SerialPort_open
        (JNIEnv *env, jobject thiz, jstring path, jint baudrate, jint dataBits, jint parity,
         jint stopBits,
         jint flags) {

    int fd;              // 文件描述符
    speed_t speed;       // 波特率速度值
    jobject mFileDescriptor; // Java文件描述符对象

    /* Check arguments */
    // 检查参数有效性
    {
        speed = getBaudrate(baudrate);
        // 调用getBaudrate函数获取speed_t类型的波特率值
        if (speed == -1) {
            /* TODO: throw an exception */
            // TODO: 抛出异常
            LOGE("Invalid baudrate");
            // 记录无效波特率的错误日志
            return NULL;
            // 返回NULL表示打开失败
        }
    }

    /* Opening device */
    // 打开设备
    {
        jboolean iscopy;              // 字符串复制标志
        const char *path_utf = (*env)->GetStringUTFChars(env, path, &iscopy);
        // 将Java字符串转换为UTF-8编码的C字符串
        LOGD("Opening serial port %s with flags 0x%x", path_utf, O_RDWR | flags);
        // 记录打开串口设备的调试日志
        fd = open(path_utf, O_RDWR | flags);
        // 使用open函数打开串口设备
        LOGD("open() fd = %d", fd);
        // 记录文件描述符的调试日志
        (*env)->ReleaseStringUTFChars(env, path, path_utf);
        // 释放UTF-8字符串资源
        if (fd == -1) {
            /* Throw an exception */
            // 抛出异常
            LOGE("Cannot open port");
            // 记录无法打开端口的错误日志
            /* TODO: throw an exception */
            // TODO: 抛出异常
            return NULL;
            // 返回NULL表示打开失败
        }
    }

    /* Configure device */
    // 配置设备
    {
        struct termios cfg;  // 终端属性结构体
        LOGD("Configuring serial port");
        // 记录配置串口设备的调试日志
        if (tcgetattr(fd, &cfg)) {
            // 获取终端属性失败
            LOGE("tcgetattr() failed");
            // 记录tcgetattr()失败的错误日志
            close(fd);
            // 关闭文件描述符
            /* TODO: throw an exception */
            // TODO: 抛出异常
            return NULL;
            // 返回NULL表示配置失败
        }

        cfmakeraw(&cfg);
        // 设置终端为原始模式
        cfsetispeed(&cfg, speed);
        // 设置输入波特率
        cfsetospeed(&cfg, speed);
        // 设置输出波特率


        cfg.c_cflag &= ~CSIZE;
        // 清除数据位设置
        switch (dataBits) {
            // 根据数据位参数设置相应标志
            case 5:
                cfg.c_cflag |= CS5;    //使用5位数据位
                // 设置5位数据位
                break;
                // 跳出switch语句
            case 6:
                cfg.c_cflag |= CS6;    //使用6位数据位
                // 设置6位数据位
                break;
                // 跳出switch语句
            case 7:
                cfg.c_cflag |= CS7;    //使用7位数据位
                // 设置7位数据位
                break;
                // 跳出switch语句
            case 8:
                cfg.c_cflag |= CS8;    //使用8位数据位
                // 设置8位数据位
                break;
                // 跳出switch语句
            default:
                cfg.c_cflag |= CS8;
                // 默认使用8位数据位
                break;
                // 跳出switch语句
        }

        switch (parity) {
            // 根据奇偶校验参数设置相应标志
            case 0:
                cfg.c_cflag &= ~PARENB;    //无奇偶校验
                // 清除奇偶校验标志
                break;
                // 跳出switch语句
            case 1:
                cfg.c_cflag |= (PARODD | PARENB);   //奇校验
                // 设置奇校验标志
                break;
                // 跳出switch语句
            case 2:
                cfg.c_iflag &= ~(IGNPAR | PARMRK); // 偶校验
                // 清除忽略奇偶校验和奇偶校验错误标记标志
                cfg.c_iflag |= INPCK;
                // 启用输入奇偶校验检查
                cfg.c_cflag |= PARENB;
                // 启用奇偶校验生成和检查
                cfg.c_cflag &= ~PARODD;
                // 设置偶校验
                break;
                // 跳出switch语句
            default:
                cfg.c_cflag &= ~PARENB;
                // 默认清除奇偶校验标志
                break;
                // 跳出switch语句
        }

        switch (stopBits) {
            // 根据停止位参数设置相应标志
            case 1:
                cfg.c_cflag &= ~CSTOPB;    //1位停止位
                // 清除停止位标志，使用1位停止位
                break;
                // 跳出switch语句
            case 2:
                cfg.c_cflag |= CSTOPB;    //2位停止位
                // 设置停止位标志，使用2位停止位
                break;
                // 跳出switch语句
            default:
                cfg.c_cflag &= ~CSTOPB;    //1位停止位
                // 默认清除停止位标志，使用1位停止位
                break;
                // 跳出switch语句
        }

        if (tcsetattr(fd, TCSANOW, &cfg)) {
            // 设置终端属性失败
            LOGE("tcsetattr() failed");
            // 记录tcsetattr()失败的错误日志
            close(fd);
            // 关闭文件描述符
            /* TODO: throw an exception */
            // TODO: 抛出异常
            return NULL;
            // 返回NULL表示配置失败
        }
    }

    /* Create a corresponding file descriptor */
    // 创建对应的文件描述符对象
    {
        jclass cFileDescriptor = (*env)->FindClass(env, "java/io/FileDescriptor");
        // 查找java.io.FileDescriptor类
        jmethodID iFileDescriptor = (*env)->GetMethodID(env, cFileDescriptor, "<init>", "()V");
        // 获取FileDescriptor构造方法ID
        jfieldID descriptorID = (*env)->GetFieldID(env, cFileDescriptor, "descriptor", "I");
        // 获取descriptor字段ID
        mFileDescriptor = (*env)->NewObject(env, cFileDescriptor, iFileDescriptor);
        // 创建FileDescriptor对象实例
        (*env)->SetIntField(env, mFileDescriptor, descriptorID, (jint) fd);
        // 设置descriptor字段的值为文件描述符
    }

    return mFileDescriptor;
    // 返回创建的文件描述符对象
}

/*
 * Class:     cedric_serial_SerialPort
 * Method:    close
 * Signature: ()V
 */
// JNI函数实现，用于关闭串口设备
JNIEXPORT void JNICALL Java_com_example_devicecontrol_serialport_SerialPort_close
        (JNIEnv *env, jobject thiz) {
    jclass SerialPortClass = (*env)->GetObjectClass(env, thiz);
    // 获取SerialPort类
    jclass FileDescriptorClass = (*env)->FindClass(env, "java/io/FileDescriptor");
    // 查找java.io.FileDescriptor类

    jfieldID mFdID = (*env)->GetFieldID(env, SerialPortClass, "mFd", "Ljava/io/FileDescriptor;");
    // 获取mFd字段ID
    jfieldID descriptorID = (*env)->GetFieldID(env, FileDescriptorClass, "descriptor", "I");
    // 获取descriptor字段ID

    jobject mFd = (*env)->GetObjectField(env, thiz, mFdID);
    // 获取mFd字段的值
    jint descriptor = (*env)->GetIntField(env, mFd, descriptorID);
    // 获取descriptor字段的值

    LOGD("close(fd = %d)", descriptor);
    // 记录关闭文件描述符的调试日志
    close(descriptor);
    // 关闭文件描述符
}