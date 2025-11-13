# Edge Detection Web Viewer

TypeScript-based web viewer for displaying processed camera frames from the Android Edge Detection app.

## Features

- Display processed frames (edge-detected or raw)
- Real-time frame statistics (FPS, resolution, processing time)
- File upload support for viewing saved frames
- WebSocket simulation for streaming frames
- Modern, responsive UI

## Setup

1. Install dependencies:
```bash
npm install
```

2. Build TypeScript:
```bash
npm run build
```

3. Serve the application:
```bash
npm run serve
```

Or use any static file server to serve the `web/` directory.

## Usage

1. Open `index.html` in a web browser
2. Click "Generate Demo Frame" to see a sample edge-detected frame
3. Use "Load Image" to upload a processed frame from the Android app
4. Click "Simulate WebSocket Stream" to see animated frame updates

## Architecture

- `viewer.ts`: Core viewer class handling frame display and statistics
- `index.ts`: Main application entry point
- `index.html`: UI structure
- `styles.css`: Styling

## Integration with Android App

The Android app can save processed frames as base64-encoded images and send them to this web viewer via:
- HTTP POST requests
- WebSocket connections
- File sharing

