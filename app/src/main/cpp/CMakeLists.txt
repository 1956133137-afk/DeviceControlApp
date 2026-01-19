# 指定所需的最低CMake版本
cmake_minimum_required(VERSION 3.22.1)

# 定义项目名称
project("devicecontrol")

# 添加一个共享库（动态库）
add_library(
        # 指定库的名称
        serial_port

        # 设置库的类型为SHARED，表示动态库
        SHARED

        # 指定源文件列表
        SerialPort.c)

# 查找预构建库
find_library(
        # 设置存储库路径的变量名称
        log-lib

        # 指定要查找的NDK库名称
        log)

# 指定链接到目标库的库
target_link_libraries(
        # 指定目标库
        serial_port

        # 链接日志库
        ${log-lib})

# 这个文件是 CMake 构建系统的配置文件，
# 用于编译 C/C++ 代码。