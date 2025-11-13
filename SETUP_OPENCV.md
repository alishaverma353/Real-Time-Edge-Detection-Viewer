# OpenCV Setup Guide

This guide explains how to set up OpenCV for the Edge Detection Viewer project.

## Option 1: Using OpenCV Android SDK (Recommended)

1. **Download OpenCV Android SDK**:
   - Visit https://opencv.org/releases/
   - Download the latest Android pack (e.g., `opencv-4.8.0-android-sdk.zip`)

2. **Extract and Import**:
   - Extract the downloaded ZIP file
   - Copy the `sdk` folder to your project root
   - Rename it to `opencv`

3. **Update settings.gradle**:
   ```gradle
   include ':opencv'
   project(':opencv').projectDir = new File(rootDir, 'opencv/native/jni')
   ```

4. **Update app/build.gradle**:
   ```gradle
   dependencies {
       implementation project(':opencv')
   }
   ```

5. **Copy Native Libraries**:
   - Copy all `.so` files from `opencv/native/libs/` to `app/src/main/jniLibs/`
   - Maintain the ABI folder structure (armeabi-v7a, arm64-v8a, x86, x86_64)

6. **Update CMakeLists.txt**:
   ```cmake
   set(OpenCV_DIR ${CMAKE_SOURCE_DIR}/../../../opencv/native/jni)
   find_package(OpenCV REQUIRED)
   include_directories(${OpenCV_INCLUDE_DIRS})
   target_link_libraries(opencv_processor ${OpenCV_LIBS})
   ```

## Option 2: Using Pre-built OpenCV Libraries

1. **Download Pre-built Libraries**:
   - Get OpenCV Android AAR or pre-built `.so` files

2. **Add to jniLibs**:
   - Place `.so` files in `app/src/main/jniLibs/<abi>/`
   - Ensure `libopencv_java4.so` is included

3. **Update CMakeLists.txt**:
   - Manually link against OpenCV libraries:
   ```cmake
   target_link_libraries(opencv_processor
       opencv_java4
       # Add other required OpenCV libraries
   )
   ```

## Option 3: Building from Source

1. **Clone OpenCV Repository**:
   ```bash
   git clone https://github.com/opencv/opencv.git
   cd opencv
   ```

2. **Build for Android**:
   - Use OpenCV's Android build scripts
   - Follow instructions in `platforms/android/README.md`

3. **Use Built Libraries**:
   - Copy built libraries to your project
   - Follow Option 2 steps

## Verification

After setup, verify OpenCV is working:

1. Build the project: `./gradlew assembleDebug`
2. Check for OpenCV library in APK: `unzip -l app/build/outputs/apk/debug/app-debug.apk | grep opencv`
3. Run the app and check logs for OpenCV initialization messages

## Troubleshooting

### Issue: "Cannot find OpenCV"
- **Solution**: Ensure `OpenCV_DIR` is correctly set in CMakeLists.txt
- Check that OpenCV libraries are in `jniLibs` folder

### Issue: "UnsatisfiedLinkError"
- **Solution**: Verify `.so` files match your device's ABI
- Check that library names match in CMakeLists.txt

### Issue: Build Errors
- **Solution**: Ensure NDK version is compatible (r21+)
- Check CMake version (3.22.1+)

## Notes

- The current implementation assumes OpenCV is available
- For production, ensure all OpenCV dependencies are properly linked
- Consider using OpenCV Manager app for dynamic library loading (alternative approach)

