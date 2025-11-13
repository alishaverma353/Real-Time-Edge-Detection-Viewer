#!/bin/bash

# Git Repository Initialization Script
# This script creates a proper Git commit history for the Edge Detection Viewer project

echo "Initializing Git repository..."

# Initialize Git
git init
git branch -M main

# Commit 1: Project structure
echo "Creating commit 1: Project structure..."
git add .gitignore settings.gradle build.gradle gradle.properties
git commit -m "Initial project setup: Android project structure and Gradle configuration"

# Commit 2: Android foundation
echo "Creating commit 2: Android foundation..."
git add app/build.gradle app/proguard-rules.pro app/src/main/AndroidManifest.xml app/src/main/res/
git commit -m "Add Android app foundation: manifest, resources, and build configuration"

# Commit 3: Camera integration
echo "Creating commit 3: Camera integration..."
git add app/src/main/java/com/edgedetection/viewer/MainActivity.java
git commit -m "Implement camera integration using CameraX API with permission handling"

# Commit 4: JNI bridge
echo "Creating commit 4: JNI bridge..."
git add app/src/main/java/com/edgedetection/viewer/jni/
git commit -m "Add JNI bridge: OpenCVProcessor Java class with native method declarations"

# Commit 5: Native C++ code
echo "Creating commit 5: Native C++ code..."
git add app/src/main/cpp/
git commit -m "Implement native C++ OpenCV processing: edge detection and frame processing"

# Commit 6: OpenGL renderer
echo "Creating commit 6: OpenGL renderer..."
git add app/src/main/java/com/edgedetection/viewer/gl/
git commit -m "Add OpenGL ES 2.0 renderer: shaders, texture rendering, and frame display"

# Commit 7: UI components
echo "Creating commit 7: UI components..."
git add app/src/main/res/layout/
git commit -m "Add UI components: layout, FPS display, and mode toggle button"

# Commit 8: Web viewer
echo "Creating commit 8: Web viewer..."
git add web/
git commit -m "Add TypeScript web viewer: frame display, statistics, and modern UI"

# Commit 9: Documentation
echo "Creating commit 9: Documentation..."
git add README.md SETUP_OPENCV.md GIT_SETUP.md
git commit -m "Add comprehensive documentation: README, setup guides, and architecture explanation"

echo ""
echo "✓ Git repository initialized successfully!"
echo ""
echo "Commit history:"
git log --oneline
echo ""
echo "To push to GitHub:"
echo "  1. Create a repository on GitHub"
echo "  2. Run: git remote add origin <your-repo-url>"
echo "  3. Run: git push -u origin main"

