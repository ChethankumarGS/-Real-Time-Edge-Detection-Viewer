/**
 * Edge Detection Viewer
 * TypeScript web viewer for displaying processed edge detection frames
 */

interface ViewerStats {
    fps: number;
    resolution: string;
    status: string;
}

class EdgeDetectionViewer {
    private canvas: HTMLCanvasElement;
    private ctx: CanvasRenderingContext2D | null;
    private stats: ViewerStats;
    
    // Sample Base64 encoded image (1x1 transparent pixel as placeholder)
    // In production, this would be replaced with actual processed frames from Android
    private sampleImageBase64: string = 
        'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==';
    
    constructor() {
        this.canvas = document.getElementById('imageCanvas') as HTMLCanvasElement;
        if (!this.canvas) {
            throw new Error('Canvas element not found');
        }
        
        this.ctx = this.canvas.getContext('2d');
        if (!this.ctx) {
            throw new Error('Could not get 2D rendering context');
        }
        
        this.stats = {
            fps: 12,
            resolution: '640x480',
            status: 'Ready'
        };
        
        this.initialize();
    }
    
    private initialize(): void {
        console.log('Initializing Edge Detection Viewer');
        
        // Load and display sample image
        this.loadSampleImage();
        
        // Update stats display
        this.updateStats();
        
        // Simulate FPS updates (in production, this would come from actual frame data)
        this.simulateFPSUpdates();
        
        this.stats.status = 'Initialized';
        this.updateStats();
    }
    
    private loadSampleImage(): void {
        const img = new Image();
        
        img.onload = () => {
            if (this.ctx && this.canvas) {
                // Clear canvas
                this.ctx.fillStyle = '#000000';
                this.ctx.fillRect(0, 0, this.canvas.width, this.canvas.height);
                
                // Draw sample image (centered)
                const x = (this.canvas.width - img.width) / 2;
                const y = (this.canvas.height - img.height) / 2;
                this.ctx.drawImage(img, x, y);
                
                // Draw placeholder text
                this.ctx.fillStyle = '#ffffff';
                this.ctx.font = '20px Arial';
                this.ctx.textAlign = 'center';
                this.ctx.fillText(
                    'Edge Detection Sample Frame',
                    this.canvas.width / 2,
                    this.canvas.height / 2
                );
                
                console.log('Sample image loaded and displayed');
            }
        };
        
        img.onerror = (error) => {
            console.error('Failed to load sample image:', error);
            this.drawPlaceholder();
        };
        
        img.src = this.sampleImageBase64;
    }
    
    private drawPlaceholder(): void {
        if (!this.ctx || !this.canvas) return;
        
        // Draw a simple placeholder pattern
        this.ctx.fillStyle = '#1a1a1a';
        this.ctx.fillRect(0, 0, this.canvas.width, this.canvas.height);
        
        // Draw grid pattern to simulate edge detection
        this.ctx.strokeStyle = '#00ff00';
        this.ctx.lineWidth = 1;
        
        for (let x = 0; x < this.canvas.width; x += 20) {
            this.ctx.beginPath();
            this.ctx.moveTo(x, 0);
            this.ctx.lineTo(x, this.canvas.height);
            this.ctx.stroke();
        }
        
        for (let y = 0; y < this.canvas.height; y += 20) {
            this.ctx.beginPath();
            this.ctx.moveTo(0, y);
            this.ctx.lineTo(this.canvas.width, y);
            this.ctx.stroke();
        }
        
        // Draw text
        this.ctx.fillStyle = '#ffffff';
        this.ctx.font = '24px Arial';
        this.ctx.textAlign = 'center';
        this.ctx.fillText(
            'Edge Detection Viewer',
            this.canvas.width / 2,
            this.canvas.height / 2 - 20
        );
        this.ctx.font = '16px Arial';
        this.ctx.fillText(
            'Waiting for frame data...',
            this.canvas.width / 2,
            this.canvas.height / 2 + 20
        );
    }
    
    private updateStats(): void {
        const fpsElement = document.getElementById('fpsValue');
        const resolutionElement = document.getElementById('resolutionValue');
        const statusElement = document.getElementById('statusValue');
        
        if (fpsElement) {
            fpsElement.textContent = this.stats.fps.toString();
        }
        
        if (resolutionElement) {
            resolutionElement.textContent = this.stats.resolution;
        }
        
        if (statusElement) {
            statusElement.textContent = this.stats.status;
        }
    }
    
    private simulateFPSUpdates(): void {
        // Simulate FPS fluctuations (12-15 FPS range)
        setInterval(() => {
            const baseFPS = 12;
            const variation = Math.floor(Math.random() * 4); // 0-3
            this.stats.fps = baseFPS + variation;
            this.updateStats();
        }, 1000);
    }
    
    /**
     * Update frame data (to be called when receiving new frames from Android)
     * @param imageData Base64 encoded image data or ImageData object
     */
    public updateFrame(imageData: string | ImageData): void {
        if (!this.ctx || !this.canvas) return;
        
        if (typeof imageData === 'string') {
            // Base64 string
            const img = new Image();
            img.onload = () => {
                if (this.ctx && this.canvas) {
                    this.ctx.clearRect(0, 0, this.canvas.width, this.canvas.height);
                    this.ctx.drawImage(img, 0, 0, this.canvas.width, this.canvas.height);
                    
                    // Update resolution
                    this.stats.resolution = `${img.width}x${img.height}`;
                    this.updateStats();
                }
            };
            img.src = imageData;
        } else {
            // ImageData object
            this.ctx.putImageData(imageData, 0, 0);
        }
    }
    
    /**
     * Update resolution stats
     */
    public setResolution(width: number, height: number): void {
        this.stats.resolution = `${width}x${height}`;
        this.updateStats();
    }
    
    /**
     * Update FPS stats
     */
    public setFPS(fps: number): void {
        this.stats.fps = fps;
        this.updateStats();
    }
}

// Initialize viewer when DOM is ready
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', () => {
        new EdgeDetectionViewer();
    });
} else {
    new EdgeDetectionViewer();
}

// Export for module usage
export default EdgeDetectionViewer;

