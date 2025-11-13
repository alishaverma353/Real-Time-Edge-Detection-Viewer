import { EdgeDetectionViewer, FrameStats } from './viewer';

/**
 * Main entry point for the web viewer
 */
class App {
    private viewer: EdgeDetectionViewer;
    
    constructor() {
        // Initialize viewer
        this.viewer = new EdgeDetectionViewer('frameCanvas', 'statsContainer');
        
        // Load sample frame if available
        this.loadSampleFrame();
        
        // Setup demo button
        this.setupDemoButton();
        
        // Setup WebSocket simulation (mock)
        this.setupWebSocketSimulation();
    }
    
    /**
     * Load a sample processed frame
     */
    private loadSampleFrame(): void {
        // Try to load sample frame from assets
        const sampleFramePath = 'assets/sample_edge_frame.png';
        const img = new Image();
        
        img.onload = () => {
            // Convert to base64 and display
            const canvas = document.createElement('canvas');
            canvas.width = img.width;
            canvas.height = img.height;
            const ctx = canvas.getContext('2d');
            if (ctx) {
                ctx.drawImage(img, 0, 0);
                const base64 = canvas.toDataURL('image/png');
                this.viewer.displayFrame(base64, {
                    fps: 15,
                    resolution: { width: img.width, height: img.height },
                    processingTime: 12
                });
            }
        };
        
        img.onerror = () => {
            // If sample image not found, show demo frame
            console.log('Sample frame not found, showing demo frame');
            this.viewer.simulateFrameUpdate();
        };
        
        img.src = sampleFramePath;
    }
    
    /**
     * Setup demo button to generate sample frames
     */
    private setupDemoButton(): void {
        const demoButton = document.getElementById('demoButton');
        if (demoButton) {
            demoButton.addEventListener('click', () => {
                this.viewer.simulateFrameUpdate();
            });
        }
    }
    
    /**
     * Setup WebSocket simulation (mock endpoint)
     */
    private setupWebSocketSimulation(): void {
        const wsButton = document.getElementById('wsButton');
        if (wsButton) {
            wsButton.addEventListener('click', () => {
                // Simulate receiving frames via WebSocket
                console.log('Simulating WebSocket connection...');
                
                let frameCount = 0;
                const interval = setInterval(() => {
                    this.viewer.simulateFrameUpdate();
                    frameCount++;
                    
                    if (frameCount >= 10) {
                        clearInterval(interval);
                        console.log('WebSocket simulation completed');
                    }
                }, 100); // 10 FPS simulation
            });
        }
    }
}

// Initialize app when DOM is ready
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', () => {
        new App();
    });
} else {
    new App();
}

