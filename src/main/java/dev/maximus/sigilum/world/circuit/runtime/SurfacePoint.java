package dev.maximus.sigilum.world.circuit.runtime;

public record SurfacePoint(int x, int y) {
    public SurfacePoint[] neighbors() {
        return new SurfacePoint[]{
                new SurfacePoint(this.x + 1, this.y),
                new SurfacePoint(this.x - 1, this.y),
                new SurfacePoint(this.x, this.y + 1),
                new SurfacePoint(this.x, this.y - 1)
        };
    }
}