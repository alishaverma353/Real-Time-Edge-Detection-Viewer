/**
 * Edge Detection Web Viewer
 * Displays processed frames from Android app
 */

export interface FrameStats {
    fps: number;
    resolution: {
        width: number;
        height: number;
    };
    processingTime: number;
    timestamp: number;
}

export class EdgeDetectionViewer {
    private canvas: HTMLCanvasElement;
    private ctx: CanvasRenderingContext2D;
    private statsElement: HTMLElement;
    private imageElement: HTMLImageElement;
    
    private currentStats: FrameStats = {
        fps: 0,
        resolution: { width: 0, height: 0 },
        processingTime: 0,
        timestamp: Date.now()
    };
    
    constructor(canvasId: string, statsId: string) {
        const canvas = document.getElementById(canvasId) as HTMLCanvasElement;
        const stats = document.getElementById(statsId);
        
        if (!canvas || !stats) {
            throw new Error("Canvas or stats element not found");
        }
        
        this.canvas = canvas;
        const ctx = canvas.getContext('2d');
        if (!ctx) {
            throw new Error("Failed to get 2D context");
        }
        this.ctx = ctx;
        this.statsElement = stats;
        this.imageElement = new Image();
        
        this.setupImageLoader();
    }
    
    /**
     * Display a processed frame from base64 data
     */
    public displayFrame(base64Data: string, stats?: Partial<FrameStats>): void {
        this.imageElement.onload = () => {
            // Update canvas size to match image
            this.canvas.width = this.imageElement.width;
            this.canvas.height = this.imageElement.height;
            
            // Draw image
            this.ctx.drawImage(this.imageElement, 0, 0);
            
            // Update stats
            if (stats) {
                this.updateStats({
                    ...this.currentStats,
                    ...stats,
                    resolution: {
                        width: this.imageElement.width,
                        height: this.imageElement.height
                    },
                    timestamp: Date.now()
                });
            } else {
                this.updateStats({
                    ...this.currentStats,
                    resolution: {
                        width: this.imageElement.width,
                        height: this.imageElement.height
                    },
                    timestamp: Date.now()
                });
            }
        };
        
        this.imageElement.src = base64Data;
    }
    
    /**
     * Update frame statistics display
     */
    private updateStats(stats: FrameStats): void {
        this.currentStats = stats;
        
        const statsHTML = `
            <div class="stat-item">
                <strong>FPS:</strong> ${stats.fps}
            </div>
            <div class="stat-item">
                <strong>Resolution:</strong> ${stats.resolution.width} × ${stats.resolution.height}
            </div>
            <div class="stat-item">
                <strong>Processing Time:</strong> ${stats.processingTime} ms
            </div>
            <div class="stat-item">
                <strong>Last Update:</strong> ${new Date(stats.timestamp).toLocaleTimeString()}
            </div>
        `;
        
        this.statsElement.innerHTML = statsHTML;
    }
    
    /**
     * Setup image file loader
     */
    private setupImageLoader(): void {
        const fileInput = document.getElementById('fileInput') as HTMLInputElement;
        if (fileInput) {
            fileInput.addEventListener('change', (e) => {
                const file = (e.target as HTMLInputElement).files?.[0];
                if (file) {
                    const reader = new FileReader();
                    reader.onload = (event) => {
                        const result = event.target?.result as string;
                        if (result) {
                            this.displayFrame(result);
                        }
                    };
                    reader.readAsDataURL(file);
                }
            });
        }
    }
    
    /**
     * Get current frame as base64
     */
    public getCurrentFrameAsBase64(): string {
        return this.canvas.toDataURL('image/png');
    }
    
    /**
     * Simulate frame update (for demo purposes)
     */
    public simulateFrameUpdate(): void {
        // Create a sample edge-detected frame
        const width = 640;
        const height = 480;
        this.canvas.width = width;
        this.canvas.height = height;
        
        // Draw a sample pattern (simulating edge detection)
        this.ctx.fillStyle = '#000000';
        this.ctx.fillRect(0, 0, width, height);
        
        this.ctx.strokeStyle = '#FFFFFF';
        this.ctx.lineWidth = 2;
        
        // Draw some lines to simulate edges
        for (let i = 0; i < 20; i++) {
            this.ctx.beginPath();
            this.ctx.moveTo(Math.random() * width, Math.random() * height);
            this.ctx.lineTo(Math.random() * width, Math.random() * height);
            this.ctx.stroke();
        }
        
        // Update stats
        this.updateStats({
            fps: Math.floor(Math.random() * 10) + 10,
            resolution: { width, height },
            processingTime: Math.floor(Math.random() * 20) + 5,
            timestamp: Date.now()
        });
    }
}

