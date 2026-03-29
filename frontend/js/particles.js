// Particle Background Animation
class Particle {
    constructor(canvas) {
        this.canvas = canvas;
        this.x = Math.random() * canvas.width;
        this.y = Math.random() * canvas.height;
        this.size = Math.random() * 2 + 0.5;
        this.speedX = Math.random() * 2 - 1;
        this.speedY = Math.random() * 2 - 1;
        this.opacity = Math.random() * 0.5 + 0.3;
    }

    update() {
        this.x += this.speedX;
        this.y += this.speedY;

        // Bounce off walls
        if (this.x < 0 || this.x > this.canvas.width) {
            this.speedX = -this.speedX;
        }
        if (this.y < 0 || this.y > this.canvas.height) {
            this.speedY = -this.speedY;
        }

        // Keep particles in bounds
        this.x = Math.max(0, Math.min(this.x, this.canvas.width));
        this.y = Math.max(0, Math.min(this.y, this.canvas.height));

        // Optional: Slight dampening for smoother motion
        this.speedX *= 0.999;
        this.speedY *= 0.999;
    }

    draw(ctx) {
        ctx.globalAlpha = this.opacity;
        ctx.fillStyle = '#45B7D1';
        ctx.beginPath();
        ctx.arc(this.x, this.y, this.size, 0, Math.PI * 2);
        ctx.fill();
        ctx.globalAlpha = 1;
    }
}

class ParticleSystem {
    constructor() {
        // Support both particle and particleCanvas IDs
        this.canvas = document.getElementById('particles') || document.getElementById('particleCanvas');
        if (!this.canvas) {
            console.warn('Particle canvas not found');
            return;
        }

        // Set canvas styling
        this.canvas.style.position = 'fixed';
        this.canvas.style.top = '0';
        this.canvas.style.left = '0';
        this.canvas.style.zIndex = '1';
        this.canvas.style.pointerEvents = 'none';

        this.ctx = this.canvas.getContext('2d');
        this.particles = [];
        this.particleCount = window.innerWidth > 768 ? 80 : 40; // More particles on larger screens
        this.mouseX = window.innerWidth / 2;
        this.mouseY = window.innerHeight / 2;
        this.isRunning = true;
        
        this.resizeCanvas();
        this.initParticles();
        this.animate();

        // Resize handler
        window.addEventListener('resize', () => {
            this.resizeCanvas();
        });

        // Mouse tracking for interactive particles (optional)
        document.addEventListener('mousemove', (e) => {
            this.mouseX = e.clientX;
            this.mouseY = e.clientY;
        });
    }

    resizeCanvas() {
        this.canvas.width = window.innerWidth;
        this.canvas.height = Math.max(window.innerHeight, document.documentElement.scrollHeight);
    }

    initParticles() {
        this.particles = [];
        for (let i = 0; i < this.particleCount; i++) {
            this.particles.push(new Particle(this.canvas));
        }
        console.log(`Initialized ${this.particleCount} particles`);
    }

    animate() {
        // Clear canvas with slight trail effect
        this.ctx.fillStyle = 'rgba(15, 15, 30, 0.15)';
        this.ctx.fillRect(0, 0, this.canvas.width, this.canvas.height);

        // Update and draw particles
        this.particles.forEach(particle => {
            particle.update();
            particle.draw(this.ctx);
        });

        // Draw connections between nearby particles
        this.drawConnections();

        if (this.isRunning) {
            requestAnimationFrame(() => this.animate());
        }
    }

    drawConnections() {
        const connectionDistance = 120;
        
        for (let i = 0; i < this.particles.length; i++) {
            for (let j = i + 1; j < this.particles.length; j++) {
                const dx = this.particles[i].x - this.particles[j].x;
                const dy = this.particles[i].y - this.particles[j].y;
                const distance = Math.sqrt(dx * dx + dy * dy);

                if (distance < connectionDistance) {
                    const opacity = 0.25 * (1 - distance / connectionDistance);
                    this.ctx.strokeStyle = `rgba(69, 183, 209, ${opacity})`;
                    this.ctx.lineWidth = 0.8;
                    this.ctx.beginPath();
                    this.ctx.moveTo(this.particles[i].x, this.particles[i].y);
                    this.ctx.lineTo(this.particles[j].x, this.particles[j].y);
                    this.ctx.stroke();
                }
            }
        }
    }
}

// Initialize particle system when DOM is loaded
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', () => {
        new ParticleSystem();
    });
} else {
    new ParticleSystem();
}
