cmake_minimum_required(VERSION 3.22.1)
project("opencv_processor")

# Set C++ standard
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# OpenCV Configuration
# Option 1: If OpenCV is in the project (recommended)
# Uncomment and adjust the path to your OpenCV installation
# set(OpenCV_DIR ${CMAKE_SOURCE_DIR}/../../../opencv/native/jni)
# find_package(OpenCV REQUIRED)

# Option 2: If OpenCV is installed system-wide
# find_package(OpenCV REQUIRED)

# Option 3: Manual OpenCV setup
# Set these paths to your OpenCV installation
# set(OpenCV_INCLUDE_DIRS "${CMAKE_SOURCE_DIR}/../../../opencv/native/jni/include")
# set(OpenCV_LIBS_DIR "${CMAKE_SOURCE_DIR}/../../../opencv/native/libs/${ANDROID_ABI}")

# Include directories
include_directories(
    ${CMAKE_CURRENT_SOURCE_DIR}
)

# Add OpenCV includes if available
# if(OpenCV_FOUND)
#     include_directories(${OpenCV_INCLUDE_DIRS})
# endif()

# Source files
add_library(
    opencv_processor
    SHARED
    native_opencv_processor.cpp
    opencv_utils.cpp
)

# Link libraries
target_link_libraries(
    opencv_processor
    android
    log
    jnigraphics
)

# Link OpenCV libraries if available
# if(OpenCV_FOUND)
#     target_link_libraries(opencv_processor ${OpenCV_LIBS})
# else()
#     # Manual linking (adjust paths as needed)
#     target_link_libraries(opencv_processor
#         ${OpenCV_LIBS_DIR}/libopencv_java4.so
#     )
# endif()

# Find system libraries
find_library(log-lib log)
find_library(android-lib android)

